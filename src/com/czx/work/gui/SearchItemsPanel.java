package com.czx.work.gui;

import com.czx.work.entity.Item;
import com.czx.work.entity.User;
import com.czx.work.module.AuthModule;
import com.czx.work.module.ItemModule;
import com.czx.work.module.MessageModule;
import com.czx.work.module.TradeModule;
import com.czx.work.util.DateUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.List;

public class SearchItemsPanel extends JPanel {
    private User loginUser;
    private JTextField keywordField;
    private JComboBox<String> typeComboBox;
    private JTable resultTable;
    private DefaultTableModel tableModel;
    private JScrollPane tableScrollPane;

    public SearchItemsPanel(User loginUser) {
        this.loginUser = loginUser;
        setLayout(null);
        setBackground(Color.WHITE);

        // 标题
        JLabel titleLabel = new JLabel("查询物品");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        titleLabel.setBounds(500, 30, 200, 30);
        add(titleLabel);

        // 查询条件
        JLabel keywordLabel = new JLabel("查询关键词：");
        keywordLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        keywordLabel.setBounds(100, 80, 100, 25);
        add(keywordLabel);
        keywordField = new JTextField();
        keywordField.setBounds(200, 80, 200, 25);
        add(keywordField);

        JLabel typeLabel = new JLabel("物品类型：");
        typeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        typeLabel.setBounds(450, 80, 100, 25);
        add(typeLabel);
        String[] types = {"全部", "数码", "书籍", "生活用品", "运动器材"};
        typeComboBox = new JComboBox<>(types);
        typeComboBox.setBounds(550, 80, 150, 25);
        add(typeComboBox);

        // 查询按钮
        JButton searchBtn = new JButton("查询");
        searchBtn.setBounds(750, 80, 80, 25);
        searchBtn.addActionListener(e -> doSearch());
        add(searchBtn);

        // 结果表格
        initResultTable();
        tableScrollPane = new JScrollPane(resultTable);
        tableScrollPane.setBounds(50, 130, 1100, 600);
        add(tableScrollPane);
    }

    // 初始化结果表格
    private void initResultTable() {
        String[] columnNames = {"物品ID", "标题", "类型", "价格", "发布者", "发布时间", "操作"};
        tableModel = new DefaultTableModel(null, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6;
            }
        };

        resultTable = new JTable(tableModel);
        resultTable.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        resultTable.setRowHeight(30);
        resultTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 14));

        // 列宽调整+居中对齐
        resultTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        resultTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        resultTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        resultTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        resultTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        resultTable.getColumnModel().getColumn(5).setPreferredWidth(150);
        resultTable.getColumnModel().getColumn(6).setPreferredWidth(100);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < columnNames.length; i++) {
            resultTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        // 操作列按钮
        resultTable.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        resultTable.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JCheckBox()));
    }

    // 刷新数据（空实现，保持接口一致）
    public void refreshData() {}

    // 执行查询
    private void doSearch() {
        tableModel.setRowCount(0); // 清空表格
        String keyword = keywordField.getText().trim();
        String type = (String) typeComboBox.getSelectedItem();
        type = "全部".equals(type) ? null : type;

        try {
            ItemModule itemModule = new ItemModule();
            List<Item> items = itemModule.searchItems(keyword.isEmpty() ? null : keyword, type);
            AuthModule authModule = new AuthModule();

            if (items.isEmpty()) {
                JOptionPane.showMessageDialog(this, "未查询到相关物品！", "提示", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // 添加数据到表格
            for (Item item : items) {
                User publisher = authModule.getUserById(item.getUserId());
                String priceStr = item.getPrice() == 0 ? "置换" : "¥" + item.getPrice();
                String publishTime = DateUtil.format(item.getPublishTime());
                Object[] rowData = {
                        item.getItemId(),
                        item.getTitle(),
                        item.getType(),
                        priceStr,
                        publisher.getUsername(),
                        publishTime,
                        "发起沟通"
                };
                tableModel.addRow(rowData);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "查询失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 按钮渲染器（复用我的物品面板的实现）
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            return this;
        }
    }

    // 按钮编辑器
    class ButtonEditor extends DefaultCellEditor {
        private String label;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            JButton button = new JButton(label);
            button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            button.addActionListener(e -> {
                fireEditingStopped();
                String itemId = (String) tableModel.getValueAt(row, 0);
                sendMessage(itemId); // 发起沟通
            });
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            return label;
        }

        // 发起沟通（发送消息）
        private void sendMessage(String itemId) {
            try {
                ItemModule itemModule = new ItemModule();
                Item item = itemModule.getItemById(itemId);
                if (item == null) {
                    JOptionPane.showMessageDialog(null, "物品不存在！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (item.getUserId().equals(loginUser.getUserId())) {
                    JOptionPane.showMessageDialog(null, "不能对自己发布的物品发起沟通！", "提示", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }

                // 弹出消息输入框
                String content = JOptionPane.showInputDialog(null, "请输入沟通消息：", "发起沟通", JOptionPane.PLAIN_MESSAGE);
                if (content == null || content.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(null, "消息内容不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 创建交易+发送消息
                TradeModule tradeModule = new TradeModule();
                tradeModule.createTrade(itemId, item.getUserId(), loginUser.getUserId());
                MessageModule messageModule = new MessageModule();
                messageModule.sendMessage(loginUser.getUserId(), item.getUserId(), itemId, content);

                JOptionPane.showMessageDialog(null, "沟通消息发送成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "发送失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}