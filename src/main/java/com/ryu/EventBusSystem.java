package com.ryu;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class EventBusSystem {
    public static void main(String[] args) {
        EmailListener emailService = new EmailListener();
        PaymentListener paymentService = new PaymentListener();

        EventBusService eventBusService = new EventBusService();
        eventBusService.subscribe(emailService);
        eventBusService.subscribe(paymentService);

        UserCreatedEvent userCreatedEvent = new UserCreatedEvent(
                "123456",
                "nguyenphucloi@gmail.com"
        );
        eventBusService.publish(userCreatedEvent);
    }
}