package com.czx.work.module;

import com.czx.work.entity.User;
import com.czx.work.util.FileUtil;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public class AuthModule {
    /**
     * 学生注册（用户名唯一）
     */
    public boolean register(String username, String password, String phone) throws IOException, ClassNotFoundException {
        List<User> users = FileUtil.readUsers();
        // 检查用户名是否已存在
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return false;
            }
        }
        // 生成唯一用户ID（U+UUID前8位）
        String userId = "U" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        User newUser = new User(userId, username, password, phone);
        users.add(newUser);
        FileUtil.writeUsers(users);
        return true;
    }

    /**
     * 学生登录（用户名+密码验证）
     */
    public User login(String username, String password) throws IOException, ClassNotFoundException {
        List<User> users = FileUtil.readUsers();
        for (User user : users) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                return user; // 登录成功，返回用户对象
            }
        }
        return null; // 用户名或密码错误
    }

    /**
     * 根据用户ID查询用户
     */
    public User getUserById(String userId) throws IOException, ClassNotFoundException {
        List<User> users = FileUtil.readUsers();
        for (User user : users) {
            if (user.getUserId().equals(userId)) {
                return user;
            }
        }
        return null;
    }

    /**
     * 根据用户名查询用户
     */
    public User getUserByUsername(String username) throws IOException, ClassNotFoundException {
        List<User> users = FileUtil.readUsers();
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }
}