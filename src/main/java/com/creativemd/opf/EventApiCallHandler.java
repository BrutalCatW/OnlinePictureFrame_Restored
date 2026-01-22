package com.creativemd.opf;

import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.LinkedHashMap;

public class EventApiCallHandler extends CallHandler {

    public EventApiCallHandler(Class<?> eventType) {}

    protected boolean downloader(EventType eventType) {
        boolean isCanceled = false;

        try {
            isCanceled = this.texture(eventType);
        } catch (Exception var4) {}

        return isCanceled;
    }

    private boolean texture(EventType eventTypeInstance) {
        try {
            for (int i = 0; i < 5; ++i) {
                LinkedHashMap<Object, Method> linkedHashMap = (LinkedHashMap) super.downloader
                        .get(CustomEventSubscribe.downloader.downloader(i));
                if (linkedHashMap != null) {
                    Iterator var4 = linkedHashMap.keySet().iterator();

                    while (var4.hasNext()) {
                        Object originalEntry = var4.next();
                        ((Method) linkedHashMap.get(originalEntry)).invoke(originalEntry, eventTypeInstance);
                    }
                }
            }
        } catch (Exception var6) {}

        return eventTypeInstance.texture();
    }
}
