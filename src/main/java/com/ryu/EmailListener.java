package com.ryu;

public class EmailListener {

    @Subscribe
    public void sendEmail(UserCreatedEvent event) {
        System.out.println("Email sent successfully to: " + event.getEmail());
    }
}
