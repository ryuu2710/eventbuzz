package com.ryu;

import java.lang.reflect.Method;

public class Subscription {
    private final Object targetObject;
    private final Method targetMethod;

    public Subscription(Object targetObject, Method targetMethod) {
        this.targetObject = targetObject;
        this.targetMethod = targetMethod;
    }

    public Object getTargetObject() {
        return targetObject;
    }

    public Method getTargetMethod() {
        return targetMethod;
    }
}
