package com.creativemd.opf;

import java.util.ArrayList;
import java.util.Iterator;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class CreativeCoreEventBus extends EventBus {

    ArrayList<EventType> texture = new ArrayList();

    public CreativeCoreEventBus() {
        if (FMLCommonHandler.instance().getEffectiveSide().isClient()) {
            this.downloader();
        } else {
            this.renderDistance();
        }

    }

    private void renderDistance() {
        TickHandler.renderDistance.add(this);
    }

    @SideOnly(Side.CLIENT)
    public void downloader() {
        TickHandler.failed.add(this);
    }

    void downloader(EventType event, boolean force) {
        event.downloader();
        if (!super.downloader.containsKey(event.getClass())) {
            super.downloader.put(event.getClass(), new CreativeCoreCallHandler(event.getClass()));
        }

        ((CreativeCoreCallHandler) super.downloader.get(event.getClass())).downloader(event);
    }

    public void downloader(EventType eventType) {
        try {
            Class<?> eventClass = eventType.getClass();
            if (!super.downloader.containsKey(eventClass)) {
                super.downloader.put(eventClass, new CreativeCoreCallHandler(eventClass));
            }

            ((CreativeCoreCallHandler) super.downloader.get(eventClass)).downloader(eventType);
        } catch (Exception var3) {}

    }

    public void texture() {
        Iterator var1 = super.downloader.values().iterator();

        while (var1.hasNext()) {
            Object value = var1.next();
            ((CreativeCoreCallHandler) value).downloader().clear();
        }

        super.downloader.clear();
        if (FMLCommonHandler.instance().getEffectiveSide().isClient()) {
            this.failed();
        } else {
            this.url();
        }

    }

    private void url() {
        TickHandler.renderDistance.remove(this);
    }

    @SideOnly(Side.CLIENT)
    public void failed() {
        TickHandler.failed.remove(this);
    }

    public CallHandler downloader(Class<?> eventTypeClass) {
        if (!super.downloader.containsKey(eventTypeClass)) {
            super.downloader.put(eventTypeClass, new CreativeCoreCallHandler(eventTypeClass));
        }

        return (CallHandler) super.downloader.get(eventTypeClass);
    }
}
