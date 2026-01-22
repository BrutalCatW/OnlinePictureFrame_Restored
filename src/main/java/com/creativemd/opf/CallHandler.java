package com.creativemd.opf;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.LinkedHashMap;

public abstract class CallHandler {

    protected final HashMap<CustomEventSubscribe.downloader, LinkedHashMap<Object, Method>> downloader = new HashMap();

    public CallHandler() {
        this.downloader.put(CustomEventSubscribe.downloader.Highest, new LinkedHashMap());
        this.downloader.put(CustomEventSubscribe.downloader.High, new LinkedHashMap());
        this.downloader.put(CustomEventSubscribe.downloader.Normal, new LinkedHashMap());
        this.downloader.put(CustomEventSubscribe.downloader.Low, new LinkedHashMap());
        this.downloader.put(CustomEventSubscribe.downloader.Lowest, new LinkedHashMap());
    }

    protected abstract boolean downloader(EventType var1);

    public void downloader(CustomEventSubscribe.downloader priority, Object Listener, Method method) {
        ((LinkedHashMap) this.downloader.get(priority)).put(Listener, method);
    }
}
