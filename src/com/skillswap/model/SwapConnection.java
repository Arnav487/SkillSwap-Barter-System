package com.skillswap.model;

public class SwapConnection {
    private final long id;
    private final String otherUserName;
    private final boolean currentUserCompleted;
    private final boolean otherUserCompleted;

    public SwapConnection(long id, String otherUserName, boolean currentUserCompleted, boolean otherUserCompleted) {
        this.id = id;
        this.otherUserName = otherUserName;
        this.currentUserCompleted = currentUserCompleted;
        this.otherUserCompleted = otherUserCompleted;
    }

    public long getId() { return id; }
    public String getOtherUserName() { return otherUserName; }
    public boolean isCurrentUserCompleted() { return currentUserCompleted; }
    public boolean isOtherUserCompleted() { return otherUserCompleted; }
}
