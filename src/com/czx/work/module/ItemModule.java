package com.czx.work.module;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import com.czx.work.entity.Item;
import com.czx.work.util.FileUtil;

public class ItemModule {
    /**
     * 发布二手物品
     */
    public void publishItem(String userId, String title, String type, String description, double price, String expectType) throws IOException, ClassNotFoundException {
        List<Item> items = FileUtil.readItems();
        // 生成唯一物品ID（I+UUID前8位）
        String itemId = "I" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Item newItem = new Item(itemId, userId, title, type, description, price, expectType);
        items.add(newItem);
        FileUtil.writeItems(items);
    }

    /**
     * 编辑自己发布的物品
     */
    public boolean editItem(String userId, String itemId, String newTitle, String newType, String newDesc, double newPrice) throws IOException, ClassNotFoundException {
        List<Item> items = FileUtil.readItems();
        for (Item item : items) {
            // 只能编辑自己发布的、未成交的物品
            if (item.getItemId().equals(itemId) && item.getUserId().equals(userId) && !"已成交".equals(item.getStatus())) {
                item.setTitle(newTitle);
                item.setType(newType);
                item.setDescription(newDesc);
                item.setPrice(newPrice);
                FileUtil.writeItems(items);
                return true;
            }
        }
        return false; // 物品不存在或无编辑权限
    }

    /**
     * 删除自己发布的物品
     */
    public boolean deleteItem(String userId, String itemId) throws IOException, ClassNotFoundException {
        List<Item> items = FileUtil.readItems();
        // 只能删除自己发布的、待匹配状态的物品
        boolean removed = items.removeIf(item ->
                item.getItemId().equals(itemId) && item.getUserId().equals(userId) && "待匹配".equals(item.getStatus())
        );
        if (removed) {
            FileUtil.writeItems(items);
        }
        return removed;
    }

    /**
     * 多条件查询物品（关键词+类型筛选）
     */
    public List<Item> searchItems(String keyword, String type) throws IOException, ClassNotFoundException {
        List<Item> items = FileUtil.readItems();
        return items.stream()
                .filter(item -> {
                    // 关键词匹配标题或描述
                    boolean keywordMatch = keyword == null || item.getTitle().contains(keyword) || item.getDescription().contains(keyword);
                    // 类型匹配（空表示不筛选）
                    boolean typeMatch = type == null || item.getType().equals(type);
                    return keywordMatch && typeMatch;
                })
                .collect(Collectors.toList());
    }

    /**
     * 根据物品ID查询物品
     */
    public Item getItemById(String itemId) throws IOException, ClassNotFoundException {
        List<Item> items = FileUtil.readItems();
        for (Item item : items) {
            if (item.getItemId().equals(itemId)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 查询用户自己发布的物品
     */
    public List<Item> getUserItems(String userId) throws IOException, ClassNotFoundException {
        List<Item> items = FileUtil.readItems();
        return items.stream()
                .filter(item -> item.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    /**
     * 更新物品状态
     */
    public boolean updateItemStatus(String itemId, String newStatus) throws IOException, ClassNotFoundException {
        List<Item> items = FileUtil.readItems();
        for (Item item : items) {
            if (item.getItemId().equals(itemId)) {
                item.setStatus(newStatus);
                FileUtil.writeItems(items);
                return true;
            }
        }
        return false;
    }
}