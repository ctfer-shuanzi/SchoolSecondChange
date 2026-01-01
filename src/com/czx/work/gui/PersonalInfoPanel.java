package com.czx.work.gui;

import com.czx.work.entity.User;
import com.czx.work.util.FileUtil;
import java.util.List;
import javax.swing.*;
import java.awt.*;

public class PersonalInfoPanel extends JPanel {
    private User loginUser;
    private JTextField usernameField;
    private JPasswordField oldPwdField;
    private JPasswordField newPwdField;
    private JTextField phoneField;

    public PersonalInfoPanel(User loginUser) {
        this.loginUser = loginUser;
        setLayout(null);
        setBackground(Color.WHITE);

        // 标题
        JLabel titleLabel = new JLabel("个人信息");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        titleLabel.setBounds(500, 30, 200, 30);
        add(titleLabel);

        // 基本信息区域
        JPanel baseInfoPanel = new JPanel();
        baseInfoPanel.setLayout(null);
        baseInfoPanel.setBorder(BorderFactory.createTitledBorder("基本信息"));
        baseInfoPanel.setBounds(100, 80, 400, 200);
        add(baseInfoPanel);

        // 用户ID（不可修改）
        JLabel userIdLabel = new JLabel("用户ID：");
        userIdLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        userIdLabel.setBounds(50, 30, 80, 25);
        baseInfoPanel.add(userIdLabel);

        JLabel userIdValue = new JLabel(loginUser.getUserId());
        userIdValue.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        userIdValue.setBounds(130, 30, 200, 25);
        baseInfoPanel.add(userIdValue);

        // 用户名（不可修改）
        JLabel usernameLabel = new JLabel("用户名：");
        usernameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        usernameLabel.setBounds(50, 80, 80, 25);
        baseInfoPanel.add(usernameLabel);

        usernameField = new JTextField(loginUser.getUsername());
        usernameField.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        usernameField.setBounds(130, 80, 200, 25);
        usernameField.setEditable(false);
        baseInfoPanel.add(usernameField);

        // 联系电话
        JLabel phoneLabel = new JLabel("联系电话：");
        phoneLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        phoneLabel.setBounds(50, 130, 80, 25);
        baseInfoPanel.add(phoneLabel);

        phoneField = new JTextField(loginUser.getPhone() == null ? "" : loginUser.getPhone());
        phoneField.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        phoneField.setBounds(130, 130, 200, 25);
        baseInfoPanel.add(phoneField);

        // 修改密码区域
        JPanel pwdPanel = new JPanel();
        pwdPanel.setLayout(null);
        pwdPanel.setBorder(BorderFactory.createTitledBorder("修改密码"));
        pwdPanel.setBounds(100, 300, 400, 200);
        add(pwdPanel);

        // 原密码
        JLabel oldPwdLabel = new JLabel("原密码：");
        oldPwdLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        oldPwdLabel.setBounds(50, 30, 80, 25);
        pwdPanel.add(oldPwdLabel);

        oldPwdField = new JPasswordField();
        oldPwdField.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        oldPwdField.setBounds(130, 30, 200, 25);
        pwdPanel.add(oldPwdField);

        // 新密码
        JLabel newPwdLabel = new JLabel("新密码：");
        newPwdLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        newPwdLabel.setBounds(50, 80, 80, 25);
        pwdPanel.add(newPwdLabel);

        newPwdField = new JPasswordField();
        newPwdField.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        newPwdField.setBounds(130, 80, 200, 25);
        pwdPanel.add(newPwdField);

        // 保存按钮
        JButton saveBtn = new JButton("保存信息");
        saveBtn.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        saveBtn.setBounds(150, 520, 120, 40);
        saveBtn.setBackground(new Color(46, 204, 113));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.addActionListener(e -> savePersonalInfo());
        add(saveBtn);

        // 修改密码按钮
        JButton changePwdBtn = new JButton("修改密码");
        changePwdBtn.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        changePwdBtn.setBounds(300, 520, 120, 40);
        changePwdBtn.setBackground(new Color(52, 152, 219));
        changePwdBtn.setForeground(Color.WHITE);
        changePwdBtn.addActionListener(e -> changePassword());
        add(changePwdBtn);
    }

    // 保存个人信息（仅修改手机号）
    private void savePersonalInfo() {
        String newPhone = phoneField.getText().trim();
        try {
            List<User> users = FileUtil.readUsers();
            for (User user : users) {
                if (user.getUserId().equals(loginUser.getUserId())) {
                    user.setPhone(newPhone);
                    loginUser.setPhone(newPhone); // 更新当前登录用户对象
                    break;
                }
            }
            FileUtil.writeUsers(users);
            JOptionPane.showMessageDialog(this, "个人信息保存成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "保存失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 修改密码
    private void changePassword() {
        String oldPwd = new String(oldPwdField.getPassword()).trim();
        String newPwd = new String(newPwdField.getPassword()).trim();

        // 验证原密码
        if (!oldPwd.equals(loginUser.getPassword())) {
            JOptionPane.showMessageDialog(this, "原密码错误！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (newPwd.isEmpty()) {
            JOptionPane.showMessageDialog(this, "新密码不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            List<User> users = FileUtil.readUsers();
            for (User user : users) {
                if (user.getUserId().equals(loginUser.getUserId())) {
                    user.setPassword(newPwd);
                    loginUser.setPassword(newPwd); // 更新当前登录用户对象
                    break;
                }
            }
            FileUtil.writeUsers(users);
            JOptionPane.showMessageDialog(this, "密码修改成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            // 清空密码输入框
            oldPwdField.setText("");
            newPwdField.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "修改密码失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
}