package com.ryu;

public class PaymentListener {

    @Subscribe
    public void createPayment(UserCreatedEvent event) {
        System.out.println("Create payment service");
    }
}
