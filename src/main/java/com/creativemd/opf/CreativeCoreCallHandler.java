package com.creativemd.opf;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.LinkedHashMap;

public class CreativeCoreCallHandler extends EventApiCallHandler {

    public CreativeCoreCallHandler(Class<?> eventType) {
        super(eventType);
    }

    protected boolean downloader(EventType eventType) {
        return super.downloader(eventType);
    }

    public HashMap<CustomEventSubscribe.downloader, LinkedHashMap<Object, Method>> downloader() {
        return super.downloader;
    }
}
