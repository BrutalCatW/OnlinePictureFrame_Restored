package com.creativemd.opf;

import java.lang.reflect.Method;
import java.util.HashMap;

public class EventBus {

    protected HashMap<Class<?>, EventApiCallHandler> downloader = new HashMap();

    public void downloader(EventType eventType) {
        try {
            Class<?> eventClass = eventType.getClass();
            if (!this.downloader.containsKey(eventClass)) {
                this.downloader.put(eventClass, new EventApiCallHandler(eventClass));
            }

            ((CallHandler) this.downloader.get(eventClass)).downloader(eventType);
        } catch (Exception var3) {}

    }

    public void downloader(Object listener) {
        Class<?> clazz = !(listener instanceof Class) ? listener.getClass() : (Class) listener;
        Method[] methods = clazz.getMethods();
        Method[] var4 = methods;
        int var5 = methods.length;

        for (int var6 = 0; var6 < var5; ++var6) {
            Method currentMethod = var4[var6];
            if (currentMethod.isAnnotationPresent(CustomEventSubscribe.class)) {
                CustomEventSubscribe annotation = (CustomEventSubscribe) currentMethod
                        .getAnnotation(CustomEventSubscribe.class);
                Class<?> methodEventType = currentMethod.getParameterTypes()[0];
                this.downloader(methodEventType).downloader(annotation.downloader(), listener, currentMethod);
            }
        }

    }

    public CallHandler downloader(Class<?> eventTypeClass) {
        if (!this.downloader.containsKey(eventTypeClass)) {
            this.downloader.put(eventTypeClass, new EventApiCallHandler(eventTypeClass));
        }

        return (CallHandler) this.downloader.get(eventTypeClass);
    }
}
