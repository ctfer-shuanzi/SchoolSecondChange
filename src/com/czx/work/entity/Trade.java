package com.czx.work.entity;

import java.io.Serializable;
import java.util.Date;

public class Trade implements Serializable {
    private static final long serialVersionUID = 1L;
    private String tradeId;      // 交易ID：T+UUID前8位
    private String itemId;       // 关联物品ID
    private String sellerId;     // 卖家ID（物品发布者）
    private String buyerId;      // 买家ID（沟通方）
    private String status;       // 交易状态：沟通中/已成交/已完成
    private Date tradeTime;      // 成交时间（状态改为已成交时记录）

    public Trade(String tradeId, String itemId, String sellerId, String buyerId) {
        this.tradeId = tradeId;
        this.itemId = itemId;
        this.sellerId = sellerId;
        this.buyerId = buyerId;
        this.status = "沟通中";   // 默认状态
        this.tradeTime = null;
    }

    // Getter + Setter
    public String getTradeId() { return tradeId; }
    public void setTradeId(String tradeId) { this.tradeId = tradeId; }
    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }
    public String getSellerId() { return sellerId; }
    public void setSellerId(String sellerId) { this.sellerId = sellerId; }
    public String getBuyerId() { return buyerId; }
    public void setBuyerId(String buyerId) { this.buyerId = buyerId; }
    public String getStatus() { return status; }
    public void setStatus(String status) {
        this.status = status;
        if ("已成交".equals(status) && this.tradeTime == null) {
            this.tradeTime = new Date();
        }
    }
    public Date getTradeTime() { return tradeTime; }

    @Override
    public String toString() {
        String timeStr = tradeTime == null ? "未成交" : tradeTime.toLocaleString();
        return "交易ID：" + tradeId + " | 物品ID：" + itemId + " | 卖家ID：" + sellerId +
                " | 买家ID：" + buyerId + " | 状态：" + status + " | 成交时间：" + timeStr;
    }
}