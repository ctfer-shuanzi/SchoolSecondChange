package com.czx.work.module;

import com.czx.work.entity.Item;
import com.czx.work.util.FileUtil;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class MatchModule {
    private ItemModule itemModule = new ItemModule();

    /**
     * 为当前物品匹配潜在交易对象
     * 规则：其他用户的「待匹配」物品，类型 = 当前物品的期望置换类型
     */
    public List<Item> matchItems(String currentItemId) throws IOException, ClassNotFoundException {
        Item currentItem = itemModule.getItemById(currentItemId);
        if (currentItem == null || currentItem.getExpectType() == null) {
            return null; // 物品不存在或无期望置换类型
        }

        List<Item> allItems = FileUtil.readItems();
        return allItems.stream()
                .filter(item ->
                        !item.getUserId().equals(currentItem.getUserId()) // 排除自己发布的物品
                                && "待匹配".equals(item.getStatus()) // 仅匹配待匹配状态
                                && item.getType().equals(currentItem.getExpectType()) // 类型匹配期望置换类型
                )
                .collect(Collectors.toList());
    }
}
