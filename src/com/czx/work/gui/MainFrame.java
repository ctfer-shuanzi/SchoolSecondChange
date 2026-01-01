package com.czx.work.gui;

import com.czx.work.entity.User;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private User loginUser;
    private JPanel leftMenuPanel; // 左侧菜单面板
    private JPanel rightContentPanel; // 右侧内容面板
    private CardLayout contentCardLayout; // 内容面板卡片布局

    // 功能面板（对应左侧菜单）
    private PublishItemPanel publishItemPanel;
    private MyItemsPanel myItemsPanel;
    private SearchItemsPanel searchItemsPanel;
    private MatchItemsPanel matchItemsPanel;
    private MessagePanel messagePanel;
    private TradeRecordsPanel tradeRecordsPanel;
    private PersonalInfoPanel personalInfoPanel;

    public MainFrame(User loginUser) {
        this.loginUser = loginUser;
        initFrame();
        initLeftMenu();
        initRightContent();
        addListeners();
    }

    // 初始化窗口配置
    private void initFrame() {
        setTitle("校园二手物品置换平台 - 欢迎您，" + loginUser.getUsername());
        setSize(1400, 900);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout(10, 10)); // 边框布局，间距10
    }

    // 初始化左侧菜单面板
    private void initLeftMenu() {
        leftMenuPanel = new JPanel();
        leftMenuPanel.setPreferredSize(new Dimension(200, 800));
        leftMenuPanel.setLayout(new GridLayout(7, 1, 0, 10)); // 7个菜单按钮，垂直间距10
        leftMenuPanel.setBackground(new Color(52, 152, 219));

        // 菜单按钮（文字+图标，简化为文字）
        String[] menuTexts = {"发布物品", "我的物品", "查询物品", "智能匹配", "消息中心", "交易记录", "个人信息"};
        for (String text : menuTexts) {
            JButton menuBtn = new JButton(text);
            menuBtn.setFont(new Font("微软雅黑", Font.PLAIN, 18));
            menuBtn.setForeground(Color.WHITE);
            menuBtn.setBackground(new Color(52, 152, 219));
            menuBtn.setBorderPainted(false); // 取消边框
            leftMenuPanel.add(menuBtn);
        }

        add(leftMenuPanel, BorderLayout.WEST);
    }

    // 初始化右侧内容面板（卡片布局，切换功能面板）
    private void initRightContent() {
        contentCardLayout = new CardLayout();
        rightContentPanel = new JPanel(contentCardLayout);
        rightContentPanel.setBackground(Color.WHITE);

        // 初始化所有功能面板
        publishItemPanel = new PublishItemPanel(loginUser);
        myItemsPanel = new MyItemsPanel(loginUser);
        searchItemsPanel = new SearchItemsPanel(loginUser);
        matchItemsPanel = new MatchItemsPanel(loginUser);
        messagePanel = new MessagePanel(loginUser);
        tradeRecordsPanel = new TradeRecordsPanel(loginUser);
        personalInfoPanel = new PersonalInfoPanel(loginUser);

        // 添加到内容面板（卡片名称与菜单文字一致）
        rightContentPanel.add(publishItemPanel, "发布物品");
        rightContentPanel.add(myItemsPanel, "我的物品");
        rightContentPanel.add(searchItemsPanel, "查询物品");
        rightContentPanel.add(matchItemsPanel, "智能匹配");
        rightContentPanel.add(messagePanel, "消息中心");
        rightContentPanel.add(tradeRecordsPanel, "交易记录");
        rightContentPanel.add(personalInfoPanel, "个人信息");

        add(rightContentPanel, BorderLayout.CENTER);
    }

    // 为左侧菜单按钮添加点击事件（切换内容面板）
    private void addListeners() {
        Component[] components = leftMenuPanel.getComponents();
        for (Component comp : components) {
            if (comp instanceof JButton) {
                JButton menuBtn = (JButton) comp;
                menuBtn.addActionListener(e -> {
                    String menuText = menuBtn.getText();
                    contentCardLayout.show(rightContentPanel, menuText);
                    // 刷新面板数据（如我的物品、消息中心）
                    refreshContentPanel(menuText);
                });
            }
        }
    }

    // 刷新内容面板数据（切换菜单时更新）
    private void refreshContentPanel(String menuText) {
        switch (menuText) {
            case "我的物品":
                myItemsPanel.refreshData();
                break;
            case "消息中心":
                messagePanel.refreshData();
                break;
            case "交易记录":
                tradeRecordsPanel.refreshData();
                break;
            case "智能匹配":
                matchItemsPanel.refreshData();
                break;
            case "查询物品":
                searchItemsPanel.refreshData();
                break;
            default:
                break;
        }
    }
}