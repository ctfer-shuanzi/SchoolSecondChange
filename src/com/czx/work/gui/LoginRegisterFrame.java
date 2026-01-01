package com.czx.work.gui;

import com.czx.work.entity.User;
import com.czx.work.module.AuthModule;

import javax.swing.*;
import java.awt.*;

public class LoginRegisterFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel cardPanel;
    private LoginPanel loginPanel;
    private RegisterPanel registerPanel;

    public LoginRegisterFrame() {
        // 窗口配置
        setTitle("校园二手物品置换平台 - 登录/注册");
        setSize(400, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // 居中显示
        setResizable(false);

        // 卡片布局初始化
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        loginPanel = new LoginPanel(this);
        registerPanel = new RegisterPanel(this);

        // 添加卡片
        cardPanel.add(loginPanel, "login");
        cardPanel.add(registerPanel, "register");
        add(cardPanel);

        // 默认显示登录面板
        cardLayout.show(cardPanel, "login");
    }

    // 切换到注册面板
    public void showRegisterPanel() {
        cardLayout.show(cardPanel, "register");
    }

    // 切换到登录面板
    public void showLoginPanel() {
        cardLayout.show(cardPanel, "login");
    }

    // 登录成功，打开主界面
    public void loginSuccess(User loginUser) {
        this.dispose(); // 关闭当前窗口
        new MainFrame(loginUser).setVisible(true); // 打开主界面
    }

    public static void main(String[] args) {
        // Swing 线程安全启动
        SwingUtilities.invokeLater(() -> new LoginRegisterFrame().setVisible(true));
    }
}

// 登录面板
class LoginPanel extends JPanel {
    private LoginRegisterFrame parentFrame;
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginPanel(LoginRegisterFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(null); // 绝对布局（简化界面设计）

        // 标题
        JLabel titleLabel = new JLabel("用户登录");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setBounds(150, 50, 100, 30);
        add(titleLabel);

        // 用户名标签+输入框
        JLabel userLabel = new JLabel("用户名：");
        userLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        userLabel.setBounds(50, 120, 80, 25);
        add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(130, 120, 200, 25);
        add(usernameField);

        // 密码标签+输入框
        JLabel pwdLabel = new JLabel("密码：");
        pwdLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        pwdLabel.setBounds(50, 170, 80, 25);
        add(pwdLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(130, 170, 200, 25);
        add(passwordField);

        // 登录按钮
        JButton loginBtn = new JButton("登录");
        loginBtn.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        loginBtn.setBounds(80, 230, 100, 30);
        loginBtn.addActionListener(e -> doLogin());
        add(loginBtn);

        // 注册按钮（切换到注册面板）
        JButton registerBtn = new JButton("注册账号");
        registerBtn.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        registerBtn.setBounds(200, 230, 100, 30);
        registerBtn.addActionListener(e -> parentFrame.showRegisterPanel());
        add(registerBtn);

        // 背景色
        setBackground(Color.WHITE);
    }

    // 登录逻辑（调用原AuthModule）
    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名或密码不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            AuthModule authModule = new AuthModule();
            User user = authModule.login(username, password);
            if (user != null) {
                parentFrame.loginSuccess(user); // 登录成功，打开主界面
            } else {
                JOptionPane.showMessageDialog(this, "用户名或密码错误！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "登录失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
}

// 注册面板
class RegisterPanel extends JPanel {
    private LoginRegisterFrame parentFrame;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField phoneField;

    public RegisterPanel(LoginRegisterFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(null);
        setBackground(Color.WHITE);

        // 标题
        JLabel titleLabel = new JLabel("用户注册");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setBounds(150, 50, 100, 30);
        add(titleLabel);

        // 用户名、密码、手机号标签+输入框
        JLabel userLabel = new JLabel("用户名：");
        userLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        userLabel.setBounds(50, 120, 80, 25);
        add(userLabel);
        usernameField = new JTextField();
        usernameField.setBounds(130, 120, 200, 25);
        add(usernameField);

        JLabel pwdLabel = new JLabel("密码：");
        pwdLabel.setBounds(50, 170, 80, 25);
        pwdLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        add(pwdLabel);
        passwordField = new JPasswordField();
        passwordField.setBounds(130, 170, 200, 25);
        add(passwordField);

        JLabel phoneLabel = new JLabel("手机号：");
        phoneLabel.setBounds(50, 220, 80, 25);
        phoneLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        add(phoneLabel);
        phoneField = new JTextField();
        phoneField.setBounds(130, 220, 200, 25);
        add(phoneField);

        // 注册按钮
        JButton registerBtn = new JButton("注册");
        registerBtn.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        registerBtn.setBounds(80, 280, 100, 30);
        registerBtn.addActionListener(e -> doRegister());
        add(registerBtn);

        // 返回登录按钮
        JButton backBtn = new JButton("返回登录");
        backBtn.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        backBtn.setBounds(200, 280, 100, 30);
        backBtn.addActionListener(e -> parentFrame.showLoginPanel());
        add(backBtn);
    }

    // 注册逻辑
    private void doRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String phone = phoneField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名或密码不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            AuthModule authModule = new AuthModule();
            boolean success = authModule.register(username, password, phone);
            if (success) {
                JOptionPane.showMessageDialog(this, "注册成功！请登录~", "成功", JOptionPane.INFORMATION_MESSAGE);
                parentFrame.showLoginPanel(); // 返回登录面板
            } else {
                JOptionPane.showMessageDialog(this, "注册失败，用户名已存在！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "注册失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
}