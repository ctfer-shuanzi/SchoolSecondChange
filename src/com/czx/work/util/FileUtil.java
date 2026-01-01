package com.czx.work.util;

import com.czx.work.entity.Item;
import com.czx.work.entity.Message;
import com.czx.work.entity.Trade;
import com.czx.work.entity.User;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileUtil {
    // 文件路径（项目根目录下的data文件夹）
    private static final String USER_FILE = "data/users.dat";
    private static final String ITEM_FILE = "data/items.dat";
    private static final String MSG_FILE = "data/messages.dat";
    private static final String TRADE_FILE = "data/trades.dat";

    // 初始化文件夹（程序启动时自动创建data目录）
    static {
        File dir = new File("data");
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    // ------------------------------ 用户文件操作 ------------------------------
    public static void writeUsers(List<User> users) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USER_FILE))) {
            oos.writeObject(users);
        }
    }

    @SuppressWarnings("unchecked")
    public static List<User> readUsers() throws IOException, ClassNotFoundException {
        File file = new File(USER_FILE);
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(USER_FILE))) {
            return (List<User>) ois.readObject();
        }
    }

    // ------------------------------ 物品文件操作 ------------------------------
    public static void writeItems(List<Item> items) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ITEM_FILE))) {
            oos.writeObject(items);
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Item> readItems() throws IOException, ClassNotFoundException {
        File file = new File(ITEM_FILE);
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ITEM_FILE))) {
            return (List<Item>) ois.readObject();
        }
    }

    // ------------------------------ 消息文件操作 ------------------------------
    public static void writeMessages(List<Message> messages) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(MSG_FILE))) {
            oos.writeObject(messages);
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Message> readMessages() throws IOException, ClassNotFoundException {
        File file = new File(MSG_FILE);
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(MSG_FILE))) {
            return (List<Message>) ois.readObject();
        }
    }

    // ------------------------------ 交易文件操作 ------------------------------
    public static void writeTrades(List<Trade> trades) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(TRADE_FILE))) {
            oos.writeObject(trades);
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Trade> readTrades() throws IOException, ClassNotFoundException {
        File file = new File(TRADE_FILE);
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(TRADE_FILE))) {
            return (List<Trade>) ois.readObject();
        }
    }
}