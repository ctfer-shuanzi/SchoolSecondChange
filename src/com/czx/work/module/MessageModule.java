package com.czx.work.module;

import com.czx.work.entity.Message;
import com.czx.work.util.FileUtil;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class MessageModule {
    /**
     * 发送匿名消息（无需暴露联系方式）
     */
    public void sendMessage(String senderId, String receiverId, String itemId, String content) throws IOException, ClassNotFoundException {
        List<Message> messages = FileUtil.readMessages();
        String msgId = "M" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Message newMsg = new Message(msgId, senderId, receiverId, itemId, content);
        messages.add(newMsg);
        FileUtil.writeMessages(messages);
    }

    /**
     * 查看用户的所有消息（作为接收者）
     */
    public List<Message> getReceivedMessages(String userId) throws IOException, ClassNotFoundException {
        List<Message> messages = FileUtil.readMessages();
        return messages.stream()
                .filter(msg -> msg.getReceiverId().equals(userId))
                .collect(Collectors.toList());
    }

    /**
     * 查看某个物品的沟通记录（双方）
     */
    public List<Message> getItemMessages(String itemId, String userId1, String userId2) throws IOException, ClassNotFoundException {
        List<Message> messages = FileUtil.readMessages();
        return messages.stream()
                .filter(msg ->
                        msg.getItemId().equals(itemId) &&
                                ((msg.getSenderId().equals(userId1) && msg.getReceiverId().equals(userId2)) ||
                                        (msg.getSenderId().equals(userId2) && msg.getReceiverId().equals(userId1)))
                )
                .collect(Collectors.toList());
    }
}