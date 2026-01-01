package com.czx.work.entity;

import java.io.Serializable;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private String userId;       // 用户ID：U+UUID前8位
    private String username;     // 用户名（唯一）
    private String password;     // 密码
    private String phone;        // 联系电话（可选）

    public User(String userId, String username, String password, String phone) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.phone = phone;
    }

    // Getter + Setter
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override
    public String toString() {
        return "用户ID：" + userId + " | 用户名：" + username + " | 联系电话：" + (phone == null ? "未填写" : phone);
    }
}