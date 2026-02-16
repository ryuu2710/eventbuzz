package com.ryu;

public class UserCreatedEvent {
    private String userId;
    private String email;

    public UserCreatedEvent(String userId, String email) {
        this.userId = userId;
        this.email = email;
    }

    public String getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }
}
