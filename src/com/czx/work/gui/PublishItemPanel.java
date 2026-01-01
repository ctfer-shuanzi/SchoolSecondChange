package com.czx.work.gui;

import com.czx.work.entity.User;
import com.czx.work.module.ItemModule;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

public class PublishItemPanel extends JPanel {
    private User loginUser;
    private JTextField titleField;
    private JComboBox<String> typeComboBox;
    private JTextArea descTextArea;
    private JTextField priceField;
    private JComboBox<String> expectTypeComboBox;
    private JLabel imgPreviewLabel;
    private File selectedImgFile; // 选中的图片文件

    public PublishItemPanel(User loginUser) {
        this.loginUser = loginUser;
        setLayout(null);
        setBackground(Color.WHITE);

        // 标题
        JLabel titleLabel = new JLabel("发布二手物品");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        titleLabel.setBounds(500, 30, 200, 30);
        add(titleLabel);

        // 物品标题
        JLabel itemTitleLabel = new JLabel("物品标题：");
        itemTitleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        itemTitleLabel.setBounds(100, 100, 100, 25);
        add(itemTitleLabel);
        titleField = new JTextField();
        titleField.setBounds(200, 100, 300, 25);
        add(titleField);

        // 物品类型（下拉框）
        JLabel typeLabel = new JLabel("物品类型：");
        typeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        typeLabel.setBounds(100, 150, 100, 25);
        add(typeLabel);
        String[] types = {"数码", "书籍", "生活用品", "运动器材"};
        typeComboBox = new JComboBox<>(types);
        typeComboBox.setBounds(200, 150, 150, 25);
        add(typeComboBox);

        // 物品描述（文本域）
        JLabel descLabel = new JLabel("物品描述：");
        descLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        descLabel.setBounds(100, 200, 100, 25);
        add(descLabel);
        descTextArea = new JTextArea();
        descTextArea.setLineWrap(true); // 自动换行
        JScrollPane descScrollPane = new JScrollPane(descTextArea);
        descScrollPane.setBounds(200, 200, 300, 100);
        add(descScrollPane);

        // 价格
        JLabel priceLabel = new JLabel("价格（0=置换）：");
        priceLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        priceLabel.setBounds(100, 320, 120, 25);
        add(priceLabel);
        priceField = new JTextField();
        priceField.setBounds(220, 320, 100, 25);
        add(priceField);

        // 期望置换类型
        JLabel expectTypeLabel = new JLabel("期望置换类型：");
        expectTypeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        expectTypeLabel.setBounds(100, 370, 120, 25);
        add(expectTypeLabel);
        String[] expectTypes = {"无", "数码", "书籍", "生活用品", "运动器材"};
        expectTypeComboBox = new JComboBox<>(expectTypes);
        expectTypeComboBox.setBounds(220, 370, 150, 25);
        add(expectTypeComboBox);

        // 图片上传预览区域
        JPanel imgPanel = new JPanel();
        imgPanel.setBorder(new TitledBorder("物品图片预览（可选）"));
        imgPanel.setBounds(600, 100, 200, 200);
        imgPanel.setLayout(new BorderLayout());
        add(imgPanel);

        imgPreviewLabel = new JLabel("点击上传图片", SwingConstants.CENTER);
        imgPreviewLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        imgPanel.add(imgPreviewLabel);

        // 上传图片按钮
        JButton uploadImgBtn = new JButton("上传图片");
        uploadImgBtn.setBounds(650, 320, 100, 30);
        uploadImgBtn.addActionListener(e -> uploadImage());
        add(uploadImgBtn);

        // 发布按钮
        JButton publishBtn = new JButton("发布物品");
        publishBtn.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        publishBtn.setBounds(450, 450, 120, 40);
        publishBtn.setBackground(new Color(46, 204, 113));
        publishBtn.setForeground(Color.WHITE);
        publishBtn.addActionListener(e -> doPublish());
        add(publishBtn);
    }

    // 上传图片（选择本地文件并预览）
    private void uploadImage() {
        JFileChooser fileChooser = new JFileChooser();
        // 过滤图片文件
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "图片文件（JPG/PNG）", "jpg", "png"));
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedImgFile = fileChooser.getSelectedFile();
            // 压缩图片并显示预览
            ImageIcon imgIcon = new ImageIcon(selectedImgFile.getPath());
            Image img = imgIcon.getImage().getScaledInstance(200, 200, Image.SCALE_SMOOTH);
            imgPreviewLabel.setIcon(new ImageIcon(img));
            imgPreviewLabel.setText(""); // 清空文字
        }
    }

    // 发布物品逻辑（调用原ItemModule）
    private void doPublish() {
        String title = titleField.getText().trim();
        String type = (String) typeComboBox.getSelectedItem();
        String description = descTextArea.getText().trim();
        String priceStr = priceField.getText().trim();
        String expectType = (String) expectTypeComboBox.getSelectedItem();
        expectType = "无".equals(expectType) ? null : expectType;

        // 表单验证
        if (title.isEmpty() || description.isEmpty() || priceStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "标题、描述、价格不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "价格必须是数字！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 调用物品模块发布物品
        try {
            ItemModule itemModule = new ItemModule();
            itemModule.publishItem(loginUser.getUserId(), title, type, description, price, expectType);

            // 保存图片到img文件夹
            if (selectedImgFile != null) {
                File imgDir = new File("img");
                if (!imgDir.exists()) imgDir.mkdirs();
                // 图片文件名：物品ID.jpg（简化：用当前时间戳命名）
                String imgName = System.currentTimeMillis() + (selectedImgFile.getName().endsWith("png") ? ".png" : ".jpg");
                File targetImg = new File("img/" + imgName);
                // 复制文件
                copyFile(selectedImgFile, targetImg);
            }

            JOptionPane.showMessageDialog(this, "发布成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            // 清空表单
            clearForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "发布失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 复制文件（图片保存）
    private void copyFile(File source, File target) throws Exception {
        try (FileInputStream fis = new FileInputStream(source);
             FileOutputStream fos = new FileOutputStream(target)) {
            byte[] buffer = new byte[1024];
            int len;
            while ((len = fis.read(buffer)) != -1) {
                fos.write(buffer, 0, len);
            }
        }
    }

    // 清空表单
    private void clearForm() {
        titleField.setText("");
        descTextArea.setText("");
        priceField.setText("");
        typeComboBox.setSelectedIndex(0);
        expectTypeComboBox.setSelectedIndex(0);
        imgPreviewLabel.setIcon(null);
        imgPreviewLabel.setText("点击上传图片");
        selectedImgFile = null;
    }
}