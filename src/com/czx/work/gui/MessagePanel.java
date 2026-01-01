package com.czx.work.gui;

import com.czx.work.entity.Message;
import com.czx.work.entity.User;
import com.czx.work.module.AuthModule;
import com.czx.work.module.MessageModule;
import com.czx.work.util.DateUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MessagePanel extends JPanel {
    private User loginUser;
    private JTable messageTable;
    private DefaultTableModel tableModel;
    private JScrollPane tableScrollPane;
    private JTextArea chatArea; // 聊天记录显示区域
    private JTextField inputField; // 消息输入框

    public MessagePanel(User loginUser) {
        this.loginUser = loginUser;
        setLayout(null);
        setBackground(Color.WHITE);

        // 标题
        JLabel titleLabel = new JLabel("消息中心");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        titleLabel.setBounds(500, 30, 200, 30);
        add(titleLabel);

        // 消息列表表格
        initMessageTable();
        tableScrollPane = new JScrollPane(messageTable);
        tableScrollPane.setBounds(50, 80, 500, 600);
        add(tableScrollPane);

        // 聊天区域
        JPanel chatPanel = new JPanel();
        chatPanel.setLayout(new BorderLayout());
        chatPanel.setBounds(600, 80, 500, 500);
        chatPanel.setBorder(BorderFactory.createTitledBorder("聊天记录"));
        add(chatPanel);

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        chatPanel.add(new JScrollPane(chatArea), BorderLayout.CENTER);

        // 消息输入框+发送按钮
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BorderLayout());
        inputPanel.setBounds(600, 590, 500, 40);
        add(inputPanel);

        inputField = new JTextField();
        inputPanel.add(inputField, BorderLayout.CENTER);

        JButton sendBtn = new JButton("发送");
        sendBtn.addActionListener(e -> sendReplyMessage());
        inputPanel.add(sendBtn, BorderLayout.EAST);

        // 初始化聊天区域为空
        chatArea.setText("请选择一条消息开始沟通...");
    }

    // 初始化消息列表表格
    private void initMessageTable() {
        String[] columnNames = {"消息ID", "物品ID", "发送者", "消息内容", "发送时间"};
        tableModel = new DefaultTableModel(null, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 表格不可编辑
            }
        };

        messageTable = new JTable(tableModel);
        messageTable.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        messageTable.setRowHeight(30);
        messageTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 14));

        // 列宽调整+居中对齐
        messageTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        messageTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        messageTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        messageTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        messageTable.getColumnModel().getColumn(4).setPreferredWidth(110);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < columnNames.length; i++) {
            messageTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        // 表格行点击事件（加载聊天记录）
        messageTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = messageTable.getSelectedRow();
                if (selectedRow >= 0) {
                    String itemId = (String) tableModel.getValueAt(selectedRow, 1);
                    String senderId = (String) tableModel.getValueAt(selectedRow, 2);
                    loadChatRecords(itemId, senderId);
                }
            }
        });
    }

    // 刷新消息列表
    public void refreshData() {
        tableModel.setRowCount(0); // 清空表格
        try {
            MessageModule msgModule = new MessageModule();
            AuthModule authModule = new AuthModule();
            List<Message> messages = msgModule.getReceivedMessages(loginUser.getUserId());

            if (messages.isEmpty()) {
                chatArea.setText("暂无消息~");
                return;
            }

            // 添加消息到表格
            for (Message msg : messages) {
                User sender = authModule.getUserById(msg.getSenderId());
                Object[] rowData = {
                        msg.getMsgId(),
                        msg.getItemId(),
                        sender.getUsername(),
                        msg.getContent(),
                        DateUtil.format(msg.getSendTime())
                };
                tableModel.addRow(rowData);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "加载消息失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 加载聊天记录
    private void loadChatRecords(String itemId, String senderName) {
        try {
            AuthModule authModule = new AuthModule();
            User sender = authModule.getUserByUsername(senderName);
            if (sender == null) {
                chatArea.setText("发送者不存在！");
                return;
            }

            MessageModule msgModule = new MessageModule();
            List<Message> chatMessages = msgModule.getItemMessages(itemId, loginUser.getUserId(), sender.getUserId());

            // 拼接聊天记录
            StringBuilder sb = new StringBuilder();
            for (Message msg : chatMessages) {
                User msgSender = authModule.getUserById(msg.getSenderId());
                sb.append("[").append(DateUtil.format(msg.getSendTime())).append("] ")
                        .append(msgSender.getUsername()).append("：")
                        .append(msg.getContent()).append("\n");
            }
            chatArea.setText(sb.toString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "加载聊天记录失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 回复消息
    private void sendReplyMessage() {
        int selectedRow = messageTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "请先选择一条消息！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String content = inputField.getText().trim();
        if (content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "消息内容不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // 获取选中消息的信息
            String itemId = (String) tableModel.getValueAt(selectedRow, 1);
            String senderName = (String) tableModel.getValueAt(selectedRow, 2);

            AuthModule authModule = new AuthModule();
            User receiver = authModule.getUserByUsername(senderName);
            if (receiver == null) {
                JOptionPane.showMessageDialog(this, "接收者不存在！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 发送消息
            MessageModule msgModule = new MessageModule();
            msgModule.sendMessage(loginUser.getUserId(), receiver.getUserId(), itemId, content);

            // 刷新聊天记录
            loadChatRecords(itemId, senderName);
            inputField.setText(""); // 清空输入框
            refreshData(); // 刷新消息列表
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "发送消息失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
}