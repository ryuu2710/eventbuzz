package com.ryu;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EventBusService {
    private Map<Class<?>, CopyOnWriteArrayList<Subscription>> routingTable;
    private final ExecutorService executorService;

    public EventBusService() {
        this.routingTable = new ConcurrentHashMap<>();
        this.executorService = Executors.newFixedThreadPool(10);
    }

    public void publish(Object event) {
        // step 1: get the key
        CopyOnWriteArrayList<Subscription> subscribers = this.routingTable.get(event.getClass());

        // step 2: look up the list
        // solve edge cases if no one listening to avoid NPE
        if(subscribers != null) {
            for(Subscription sub: subscribers) {
                // step 3: loop and submit
                this.executorService.submit(() -> {
                    try {
                        sub.getTargetMethod()
                                .invoke(sub.getTargetObject(), event);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }
        }
    }

    public void subscribe(Object subscriber) {
        if(subscriber != null) {
            for(Method method: subscriber.getClass().getDeclaredMethods()) {
                if(method.isAnnotationPresent(Subscribe.class) && method.getParameterCount() == 1) {
                    // event params
                    Class<?> eventParameter = method.getParameterTypes()[0];
                    Subscription ticket = new Subscription(
                        subscriber,
                        method
                    );
                    CopyOnWriteArrayList<Subscription> subscriptionList = this.routingTable.get(eventParameter);
                    if(subscriptionList == null) {
                        subscriptionList = new CopyOnWriteArrayList<>();
                    }
                    subscriptionList.add(ticket);
                    this.routingTable.put(eventParameter, subscriptionList);
                }
            }
        }
    }

    public Map<Class<?>, CopyOnWriteArrayList<Subscription>> getRoutingTable() {
        return routingTable;
    }
}
