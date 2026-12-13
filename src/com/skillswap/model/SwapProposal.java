package com.skillswap.model;

public class SwapProposal {
    private final long id;
    private final String senderName;
    private final String senderPublicId;
    private final String message;
    private final String createdAt;

    public SwapProposal(long id, String senderName, String senderPublicId, String message, String createdAt) {
        this.id = id;
        this.senderName = senderName;
        this.senderPublicId = senderPublicId;
        this.message = message;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public String getSenderName() { return senderName; }
    public String getSenderPublicId() { return senderPublicId; }
    public String getMessage() { return message; }
    public String getCreatedAt() { return createdAt; }
}
