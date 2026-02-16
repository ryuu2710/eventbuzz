# 🚌 Event Bus (Mini Pub/Sub Framework)

A lightweight, thread-safe, and asynchronous Publisher/Subscriber (Event Bus) framework built from scratch in core Java. 

This project demonstrates how to build a highly decoupled messaging system using Java Reflection, Concurrency primitives, and custom Annotations. No external dependencies (like Guava or Spring) were used.

## 🌟 Key Features

* **Annotation-Driven:** Easily register listeners using the custom `@Subscribe` annotation.
* **Asynchronous Execution:** Event handlers run on a background thread pool (`ExecutorService`), ensuring the main application thread is never blocked.
* **Thread-Safe Routing:** Utilizes `ConcurrentHashMap` and `CopyOnWriteArrayList` to guarantee safe event dispatching even in highly concurrent environments.
* **Dynamic Discovery:** Uses Java Reflection to automatically scan objects and extract method parameters to build the routing table dynamically.
* **Null-Safe:** Defensive programming techniques implemented to prevent `NullPointerException` during unmapped event publishes.

## 🏗️ Architecture


The system revolves around three core concepts:
1. **The Event:** A simple Java object (POJO) representing a data package (e.g., `UserCreatedEvent`).
2. **The Subscriber:** A service class containing methods tagged with `@Subscribe`.
3. **The Event Bus:** The central dispatcher that maintains a `routingTable` (Map). It matches published events to their exact subscriber methods and executes them asynchronously.

---

## 🚀 Getting Started

### 1. Define an Event
Events are just plain Java objects containing the data you want to broadcast.

```java
public class UserCreatedEvent {
    private final String userId;
    private final String email;

    public UserCreatedEvent(String userId, String email) {
        this.userId = userId;
        this.email = email;
    }

    public String getUserId() { return userId; }
    public String getEmail() { return email; }
}

```

### 2. Create a Subscriber

Any standard Java class can be a subscriber. Simply add the `@Subscribe` annotation to the method that should handle the event. *Note: The method must accept exactly ONE parameter (the Event type).*

```java
public class EmailService {
    
    @Subscribe
    public void sendEmail(UserCreatedEvent event) {
        System.out.println("Asynchronously sending email to: " + event.getEmail());
    }
}

```

### 3. Initialize, Subscribe, and Publish

Boot up the Event Bus, register your services, and start firing events! The Event Bus handles the heavy lifting of reflection and routing behind the scenes.

```java
public class EventBusSystem {
    public static void main(String[] args) {
        // 1. Boot up the framework
        EventBusService eventBus = new EventBusService();

        // 2. Instantiate services
        EmailService emailService = new EmailService();
        PaymentService paymentService = new PaymentService();

        // 3. Register services (The framework's X-ray machine scans them!)
        eventBus.subscribe(emailService);
        eventBus.subscribe(paymentService);
        
        // 4. Create the data package
        UserCreatedEvent userCreatedEvent = new UserCreatedEvent(
                "123456",
                "nguyenphucloi@gmail.com"
        );
        
        // 5. Fire the event!
        eventBus.publish(userCreatedEvent);
    }
}

```

---

## 🧠 Under the Hood (Core Engine)

### The Custom `@Subscribe` Annotation

A lightweight runtime marker used by our reflection engine to identify valid listener methods.

```java
@Retention(RetentionPolicy.RUNTIME) 
@Target(ElementType.METHOD) 
public @interface Subscribe {
}

```

### The `Subscription` Ticket

An internal data structure that glues a physical object instance (the "TV set") and a specific method (the "Remote button") together.

```java
public class Subscription {
    private final Object targetObject;
    private final Method targetMethod;

    public Subscription(Object targetObject, Method targetMethod) {
        this.targetObject = targetObject;
        this.targetMethod = targetMethod;
    }

    public Object getTargetObject() { return targetObject; }
    public Method getTargetMethod() { return targetMethod; }
}

```

### The `EventBusService` Engine

The core routing mechanism.

```java
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.*;

public class EventBusService {
    // Thread-safe map mapping Event Classes -> List of Subscribers
    private final Map<Class<?>, CopyOnWriteArrayList<Subscription>> routingTable;
    // Background worker pool for async execution
    private final ExecutorService executorService;

    public EventBusService() {
        this.routingTable = new ConcurrentHashMap<>();
        this.executorService = Executors.newFixedThreadPool(10);
    }

    public void subscribe(Object subscriber) {
        if (subscriber != null) {
            // Scan the object for declared methods
            for (Method method : subscriber.getClass().getDeclaredMethods()) {
                // Look for our custom tag and validate parameters
                if (method.isAnnotationPresent(Subscribe.class) && method.getParameterCount() == 1) {
                    
                    Class<?> eventParameter = method.getParameterTypes()[0];
                    Subscription ticket = new Subscription(subscriber, method);
                    
                    // Safely insert into the routing table
                    CopyOnWriteArrayList<Subscription> subscriptionList = this.routingTable.get(eventParameter);
                    if (subscriptionList == null) {
                        subscriptionList = new CopyOnWriteArrayList<>();
                    }
                    subscriptionList.add(ticket);
                    this.routingTable.put(eventParameter, subscriptionList);
                }
            }
        }
    }

    public void publish(Object event) {
        CopyOnWriteArrayList<Subscription> subscribers = this.routingTable.get(event.getClass());

        // Defensive check: only route if someone is actually listening
        if (subscribers != null) {
            for (Subscription sub : subscribers) {
                // Hand the task off to a background thread
                this.executorService.submit(() -> {
                    try {
                        // Dynamically execute the method on the target object
                        sub.getTargetMethod().invoke(sub.getTargetObject(), event);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }
        }
    }
}

```