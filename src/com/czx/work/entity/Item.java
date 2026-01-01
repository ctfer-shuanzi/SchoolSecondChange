package com.czx.work.entity;

import java.io.Serializable;
import java.util.Date;

public class Item implements Serializable {
    private static final long serialVersionUID = 1L;
    private String itemId;       // 物品ID：I+UUID前8位
    private String userId;       // 发布者ID
    private String title;        // 物品标题
    private String type;         // 物品类型：数码/书籍/生活用品/运动器材
    private String description;  // 物品描述
    private double price;        // 价格（0表示置换）
    private String status;       // 状态：待匹配/沟通中/已成交/已完成
    private String expectType;   // 期望置换类型（可选）
    private Date publishTime;    // 发布时间

    public Item(String itemId, String userId, String title, String type, String description, double price, String expectType) {
        this.itemId = itemId;
        this.userId = userId;
        this.title = title;
        this.type = type;
        this.description = description;
        this.price = price;
        this.status = "待匹配";  // 默认状态
        this.expectType = expectType;
        this.publishTime = new Date();
    }

    // Getter + Setter
    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getExpectType() { return expectType; }
    public void setExpectType(String expectType) { this.expectType = expectType; }
    public Date getPublishTime() { return publishTime; }
    public void setPublishTime(Date publishTime) { this.publishTime = publishTime; }

    @Override
    public String toString() {
        String priceStr = price == 0 ? "置换" : "¥" + price;
        return "物品ID：" + itemId + " | 标题：" + title + " | 类型：" + type + " | 价格：" + priceStr +
                " | 状态：" + status + " | 期望置换：" + (expectType == null ? "无" : expectType) +
                " | 发布时间：" + publishTime.toLocaleString();
    }
}