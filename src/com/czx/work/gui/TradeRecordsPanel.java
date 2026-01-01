package com.czx.work.gui;

import com.czx.work.entity.Item;
import com.czx.work.entity.Trade;
import com.czx.work.entity.User;
import com.czx.work.module.ItemModule;
import com.czx.work.module.TradeModule;
import com.czx.work.util.DateUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.List;

public class TradeRecordsPanel extends JPanel {
    private User loginUser;
    private JTable tradeTable;
    private DefaultTableModel tableModel;
    private JScrollPane tableScrollPane;

    public TradeRecordsPanel(User loginUser) {
        this.loginUser = loginUser;
        setLayout(null);
        setBackground(Color.WHITE);

        // 标题
        JLabel titleLabel = new JLabel("交易记录");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        titleLabel.setBounds(500, 30, 200, 30);
        add(titleLabel);

        // 交易记录表格
        initTradeTable();
        tableScrollPane = new JScrollPane(tradeTable);
        tableScrollPane.setBounds(50, 80, 1100, 600);
        add(tableScrollPane);
    }

    // 初始化交易记录表格
    private void initTradeTable() {
        String[] columnNames = {"交易ID", "物品ID", "物品标题", "交易角色", "交易状态", "成交时间", "操作"};
        tableModel = new DefaultTableModel(null, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // 仅操作列可编辑
            }
        };

        tradeTable = new JTable(tableModel);
        tradeTable.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        tradeTable.setRowHeight(30);
        tradeTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 14));

        // 列宽调整+居中对齐
        tradeTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        tradeTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        tradeTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        tradeTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        tradeTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        tradeTable.getColumnModel().getColumn(5).setPreferredWidth(150);
        tradeTable.getColumnModel().getColumn(6).setPreferredWidth(120);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < columnNames.length; i++) {
            tradeTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        // 操作列按钮
        tradeTable.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        tradeTable.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JCheckBox()));
    }

    // 刷新交易记录
    public void refreshData() {
        tableModel.setRowCount(0); // 清空表格
        try {
            TradeModule tradeModule = new TradeModule();
            ItemModule itemModule = new ItemModule();
            List<Trade> trades = tradeModule.getUserTrades(loginUser.getUserId());

            if (trades.isEmpty()) {
                JOptionPane.showMessageDialog(this, "暂无交易记录！", "提示", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // 添加交易记录到表格
            for (Trade trade : trades) {
                Item item = itemModule.getItemById(trade.getItemId());
                if (item == null) continue;

                // 判断交易角色（卖家/买家）
                String role = trade.getSellerId().equals(loginUser.getUserId()) ? "卖家" : "买家";
                // 成交时间
                String tradeTime = trade.getTradeTime() == null ? "未成交" : DateUtil.format(trade.getTradeTime());
                // 操作按钮文字
                String operation = getOperationText(trade.getStatus());

                Object[] rowData = {
                        trade.getTradeId(),
                        trade.getItemId(),
                        item.getTitle(),
                        role,
                        trade.getStatus(),
                        tradeTime,
                        operation
                };
                tableModel.addRow(rowData);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "加载交易记录失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 根据交易状态获取操作按钮文字
    private String getOperationText(String status) {
        switch (status) {
            case "沟通中":
                return "标记成交";
            case "已成交":
                return "标记完成";
            case "已完成":
                return "交易完成";
            default:
                return "无操作";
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
            // 禁用已完成的按钮
            setEnabled(!"交易完成".equals(value));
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
            // 禁用已完成的按钮
            button.setEnabled(!"交易完成".equals(label));
            button.addActionListener(e -> {
                fireEditingStopped();
                String tradeId = (String) tableModel.getValueAt(row, 0);
                String currentStatus = (String) tableModel.getValueAt(row, 4);
                updateTradeStatus(tradeId, currentStatus);
            });
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            return label;
        }
    }

    // 更新交易状态
    private void updateTradeStatus(String tradeId, String currentStatus) {
        String newStatus = "";
        if ("沟通中".equals(currentStatus)) {
            newStatus = "已成交";
        } else if ("已成交".equals(currentStatus)) {
            newStatus = "已完成";
        } else {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "确定要将交易状态改为「" + newStatus + "」吗？", "确认", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            TradeModule tradeModule = new TradeModule();
            boolean success = tradeModule.updateTradeStatus(tradeId, newStatus);
            if (success) {
                JOptionPane.showMessageDialog(this, "交易状态已更新为「" + newStatus + "」！", "成功", JOptionPane.INFORMATION_MESSAGE);
                refreshData(); // 刷新表格
            } else {
                JOptionPane.showMessageDialog(this, "更新交易状态失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "更新失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
}