package com.czx.work.gui;

import com.czx.work.entity.Item;
import com.czx.work.entity.User;
import com.czx.work.module.ItemModule;
import com.czx.work.util.DateUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.List;

public class MyItemsPanel extends JPanel {
    private User loginUser;
    private JTable itemTable;
    private DefaultTableModel tableModel;
    private JScrollPane tableScrollPane;

    // 表格列名
    private String[] columnNames = {"物品ID", "标题", "类型", "价格", "状态", "发布时间", "操作"};

    public MyItemsPanel(User loginUser) {
        this.loginUser = loginUser;
        setLayout(null);
        setBackground(Color.WHITE);

        // 标题
        JLabel titleLabel = new JLabel("我的物品");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        titleLabel.setBounds(500, 30, 200, 30);
        add(titleLabel);

        // 初始化表格
        initTable();
        tableScrollPane = new JScrollPane(itemTable);
        tableScrollPane.setBounds(50, 80, 1100, 600);
        add(tableScrollPane);
    }

    // 初始化表格
    private void initTable() {
        tableModel = new DefaultTableModel(null, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // 仅操作列可点击
            }
        };

        itemTable = new JTable(tableModel);
        itemTable.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        itemTable.setRowHeight(30);
        itemTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 14));

        // 表格列宽调整
        itemTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        itemTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        itemTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        itemTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        itemTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        itemTable.getColumnModel().getColumn(5).setPreferredWidth(150);
        itemTable.getColumnModel().getColumn(6).setPreferredWidth(120);

        // 单元格居中对齐
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < columnNames.length; i++) {
            itemTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        // 操作列按钮渲染（编辑/删除）
        itemTable.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        itemTable.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JCheckBox()));
    }

    // 刷新表格数据
    public void refreshData() {
        // 清空表格
        tableModel.setRowCount(0);

        try {
            ItemModule itemModule = new ItemModule();
            List<Item> myItems = itemModule.getUserItems(loginUser.getUserId());

            // 添加数据到表格
            for (Item item : myItems) {
                String priceStr = item.getPrice() == 0 ? "置换" : "¥" + item.getPrice();
                String publishTime = DateUtil.format(item.getPublishTime());
                Object[] rowData = {
                        item.getItemId(),
                        item.getTitle(),
                        item.getType(),
                        priceStr,
                        item.getStatus(),
                        publishTime,
                        "编辑 | 删除"
                };
                tableModel.addRow(rowData);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "加载失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 操作列按钮渲染器（显示按钮）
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

    // 操作列按钮编辑器（响应点击事件）
    class ButtonEditor extends DefaultCellEditor {
        private String label;
        private boolean isPushed;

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
                // 获取当前行的物品ID
                String itemId = (String) tableModel.getValueAt(row, 0);
                // 弹出菜单选择编辑或删除
                showOptionMenu(button, itemId);
            });
            isPushed = true;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            isPushed = false;
            return label;
        }

        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }

        // 显示操作菜单（编辑/删除）
        private void showOptionMenu(Component parent, String itemId) {
            JPopupMenu menu = new JPopupMenu();
            JMenuItem editItem = new JMenuItem("编辑");
            JMenuItem deleteItem = new JMenuItem("删除");

            // 编辑操作
            editItem.addActionListener(e -> editItem(itemId));
            // 删除操作
            deleteItem.addActionListener(e -> deleteItem(itemId));

            menu.add(editItem);
            menu.add(deleteItem);
            menu.show(parent, 0, parent.getHeight());
        }
    }

    // 编辑物品（弹出编辑窗口）
    private void editItem(String itemId) {
        try {
            ItemModule itemModule = new ItemModule();
            Item item = itemModule.getItemById(itemId);
            if (item == null) {
                JOptionPane.showMessageDialog(this, "物品不存在！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 弹出编辑窗口
            JDialog editDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "编辑物品", true);
            editDialog.setSize(500, 400);
            editDialog.setLocationRelativeTo(this);
            editDialog.setLayout(null);

            // 标题输入框
            JLabel titleLabel = new JLabel("物品标题：");
            titleLabel.setBounds(50, 50, 80, 25);
            editDialog.add(titleLabel);
            JTextField titleField = new JTextField(item.getTitle());
            titleField.setBounds(130, 50, 300, 25);
            editDialog.add(titleField);

            // 类型下拉框
            JLabel typeLabel = new JLabel("物品类型：");
            typeLabel.setBounds(50, 100, 80, 25);
            editDialog.add(typeLabel);
            String[] types = {"数码", "书籍", "生活用品", "运动器材"};
            JComboBox<String> typeComboBox = new JComboBox<>(types);
            typeComboBox.setSelectedItem(item.getType());
            typeComboBox.setBounds(130, 100, 150, 25);
            editDialog.add(typeComboBox);

            // 价格输入框
            JLabel priceLabel = new JLabel("价格：");
            priceLabel.setBounds(50, 150, 80, 25);
            editDialog.add(priceLabel);
            JTextField priceField = new JTextField(String.valueOf(item.getPrice()));
            priceField.setBounds(130, 150, 100, 25);
            editDialog.add(priceField);

            // 描述文本域
            JLabel descLabel = new JLabel("物品描述：");
            descLabel.setBounds(50, 200, 80, 25);
            editDialog.add(descLabel);
            JTextArea descTextArea = new JTextArea(item.getDescription());
            descTextArea.setLineWrap(true);
            JScrollPane descScrollPane = new JScrollPane(descTextArea);
            descScrollPane.setBounds(130, 200, 300, 80);
            editDialog.add(descScrollPane);

            // 保存按钮
            JButton saveBtn = new JButton("保存");
            saveBtn.setBounds(200, 300, 100, 30);
            saveBtn.addActionListener(e -> {
                try {
                    String newTitle = titleField.getText().trim();
                    String newType = (String) typeComboBox.getSelectedItem();
                    String newDesc = descTextArea.getText().trim();
                    double newPrice = Double.parseDouble(priceField.getText().trim());

                    itemModule.editItem(loginUser.getUserId(), itemId, newTitle, newType, newDesc, newPrice);
                    JOptionPane.showMessageDialog(editDialog, "编辑成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                    editDialog.dispose();
                    refreshData(); // 刷新表格
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(editDialog, "编辑失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                }
            });
            editDialog.add(saveBtn);

            editDialog.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "编辑失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 删除物品
    private void deleteItem(String itemId) {
        int confirm = JOptionPane.showConfirmDialog(this, "确定要删除该物品吗？", "确认", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                ItemModule itemModule = new ItemModule();
                boolean success = itemModule.deleteItem(loginUser.getUserId(), itemId);
                if (success) {
                    JOptionPane.showMessageDialog(this, "删除成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                    refreshData(); // 刷新表格
                } else {
                    JOptionPane.showMessageDialog(this, "删除失败（物品已匹配或不存在）！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "删除失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}