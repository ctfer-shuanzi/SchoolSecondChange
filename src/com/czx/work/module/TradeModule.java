package com.czx.work.module;

import com.czx.work.entity.Trade;
import com.czx.work.util.FileUtil;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class TradeModule {
    private ItemModule itemModule = new ItemModule();

    /**
     * 创建交易（用户发起沟通时自动创建）
     */
    public String createTrade(String itemId, String sellerId, String buyerId) throws IOException, ClassNotFoundException {
        List<Trade> trades = FileUtil.readTrades();
        // 检查该物品是否已存在交易
        for (Trade trade : trades) {
            if (trade.getItemId().equals(itemId) && "沟通中".equals(trade.getStatus())) {
                return trade.getTradeId(); // 已存在交易，返回交易ID
            }
        }

        String tradeId = "T" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Trade newTrade = new Trade(tradeId, itemId, sellerId, buyerId);
        trades.add(newTrade);
        FileUtil.writeTrades(trades);

        // 更新物品状态为「沟通中」
        itemModule.updateItemStatus(itemId, "沟通中");
        return tradeId;
    }

    /**
     * 更新交易状态（沟通中→已成交→已完成）
     */
    public boolean updateTradeStatus(String tradeId, String newStatus) throws IOException, ClassNotFoundException {
        List<Trade> trades = FileUtil.readTrades();
        for (Trade trade : trades) {
            if (trade.getTradeId().equals(tradeId)) {
                trade.setStatus(newStatus);
                // 若状态改为已完成，更新物品状态为已完成
                if ("已完成".equals(newStatus)) {
                    itemModule.updateItemStatus(trade.getItemId(), "已完成");
                }
                FileUtil.writeTrades(trades);
                return true;
            }
        }
        return false;
    }

    /**
     * 查询用户参与的所有交易（买家或卖家）
     */
    public List<Trade> getUserTrades(String userId) throws IOException, ClassNotFoundException {
        List<Trade> trades = FileUtil.readTrades();
        return trades.stream()
                .filter(trade -> trade.getSellerId().equals(userId) || trade.getBuyerId().equals(userId))
                .collect(Collectors.toList());
    }

    /**
     * 根据物品ID查询交易
     */
    public Trade getTradeByItemId(String itemId) throws IOException, ClassNotFoundException {
        List<Trade> trades = FileUtil.readTrades();
        for (Trade trade : trades) {
            if (trade.getItemId().equals(itemId)) {
                return trade;
            }
        }
        return null;
    }
}