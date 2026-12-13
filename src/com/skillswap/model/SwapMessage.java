package com.skillswap.model;

public class SwapMessage {
    private final long id;
    private final String senderName;
    private final String message;
    private final String sentAt;

    public SwapMessage(long id, String senderName, String message, String sentAt) {
        this.id = id;
        this.senderName = senderName;
        this.message = message;
        this.sentAt = sentAt;
    }

    public long getId() { return id; }
    public String getSenderName() { return senderName; }
    public String getMessage() { return message; }
    public String getSentAt() { return sentAt; }
}
