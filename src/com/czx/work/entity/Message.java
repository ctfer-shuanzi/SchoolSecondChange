package com.czx.work.entity;

import java.io.Serializable;
import java.util.Date;

public class Message implements Serializable {
    private static final long serialVersionUID = 1L;
    private String msgId;        // 消息ID：M+UUID前8位
    private String senderId;     // 发送者ID
    private String receiverId;   // 接收者ID
    private String itemId;       // 关联物品ID
    private String content;      // 消息内容
    private Date sendTime;       // 发送时间

    public Message(String msgId, String senderId, String receiverId, String itemId, String content) {
        this.msgId = msgId;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.itemId = itemId;
        this.content = content;
        this.sendTime = new Date();
    }

    // Getter + Setter
    public String getMsgId() { return msgId; }
    public void setMsgId(String msgId) { this.msgId = msgId; }
    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }
    public String getReceiverId() { return receiverId; }
    public void setReceiverId(String receiverId) { this.receiverId = receiverId; }
    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Date getSendTime() { return sendTime; }
    public void setSendTime(Date sendTime) { this.sendTime = sendTime; }

    @Override
    public String toString() {
        return "[" + sendTime.toLocaleString() + "] 发送者ID：" + senderId + " | 内容：" + content;
    }
}
