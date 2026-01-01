package com.czx.work.gui;

import com.czx.work.entity.Item;
import com.czx.work.entity.User;
import com.czx.work.module.*;
import com.czx.work.util.DateUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.List;

public class MatchItemsPanel extends JPanel {
    private User loginUser;
    private JComboBox<String> myItemComboBox;
    private JTable matchTable;
    private DefaultTableModel tableModel;
    private JScrollPane tableScrollPane;

    public MatchItemsPanel(User loginUser) {
        this.loginUser = loginUser;
        setLayout(null);
        setBackground(Color.WHITE);

        // 标题
        JLabel titleLabel = new JLabel("智能匹配");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        titleLabel.setBounds(500, 30, 200, 30);
        add(titleLabel);

        // 选择我的物品
        JLabel selectItemLabel = new JLabel("选择我的物品：");
        selectItemLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        selectItemLabel.setBounds(100, 80, 120, 25);
        add(selectItemLabel);

        myItemComboBox = new JComboBox<>();
        myItemComboBox.setBounds(220, 80, 300, 25);
        add(myItemComboBox);

        // 匹配按钮
        JButton matchBtn = new JButton("开始匹配");
        matchBtn.setBounds(550, 80, 100, 25);
        matchBtn.addActionListener(e -> doMatch());
        add(matchBtn);

        // 匹配结果表格
        initMatchTable();
        tableScrollPane = new JScrollPane(matchTable);
        tableScrollPane.setBounds(50, 130, 1100, 600);
        add(tableScrollPane);
    }

    // 初始化匹配结果表格
    private void initMatchTable() {
        String[] columnNames = {"物品ID", "标题", "类型", "价格", "发布者", "发布时间", "操作"};
        tableModel = new DefaultTableModel(null, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6;
            }
        };

        matchTable = new JTable(tableModel);
        matchTable.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        matchTable.setRowHeight(30);
        matchTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 14));

        // 列宽调整+居中对齐
        matchTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        matchTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        matchTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        matchTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        matchTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        matchTable.getColumnModel().getColumn(5).setPreferredWidth(150);
        matchTable.getColumnModel().getColumn(6).setPreferredWidth(100);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < columnNames.length; i++) {
            matchTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        // 操作列按钮
        matchTable.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        matchTable.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JCheckBox()));
    }

    // 刷新我的物品下拉框
    public void refreshData() {
        myItemComboBox.removeAllItems();
        try {
            ItemModule itemModule = new ItemModule();
            List<Item> myItems = itemModule.getUserItems(loginUser.getUserId());
            for (Item item : myItems) {
                // 仅显示有期望置换类型的物品
                if (item.getExpectType() != null) {
                    myItemComboBox.addItem(item.getItemId() + " - " + item.getTitle() + "（期望：" + item.getExpectType() + "）");
                }
            }
            if (myItemComboBox.getItemCount() == 0) {
                myItemComboBox.addItem("暂无可匹配的物品（请先发布带期望置换类型的物品）");
                myItemComboBox.setEnabled(false);
            } else {
                myItemComboBox.setEnabled(true);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "加载我的物品失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 执行智能匹配
    private void doMatch() {
        tableModel.setRowCount(0); // 清空表格
        if (myItemComboBox.getSelectedItem() == null || !myItemComboBox.isEnabled()) {
            JOptionPane.showMessageDialog(this, "暂无可匹配的物品！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 提取选中物品的ID
        String selectedText = (String) myItemComboBox.getSelectedItem();
        String itemId = selectedText.split(" - ")[0];

        try {
            MatchModule matchModule = new MatchModule();
            List<Item> matchItems = matchModule.matchItems(itemId);
            AuthModule authModule = new AuthModule();

            if (matchItems == null || matchItems.isEmpty()) {
                JOptionPane.showMessageDialog(this, "未匹配到相关物品！", "提示", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // 添加匹配结果到表格
            for (Item item : matchItems) {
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
            JOptionPane.showMessageDialog(this, "匹配失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 按钮渲染器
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