package com.creativemd.opf;

import java.util.ArrayList;
import java.util.Iterator;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.RenderTickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class TickHandler {

    @SideOnly(Side.CLIENT)
    public static int downloader;
    @SideOnly(Side.CLIENT)
    public static boolean texture;
    @SideOnly(Side.CLIENT)
    public static ArrayList<CreativeCoreEventBus> failed;
    static ArrayList<CreativeCoreEventBus> renderDistance = new ArrayList();

    @SubscribeEvent
    public void downloader(TickEvent tick) {}

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void downloader(RenderTickEvent tick) {
        if (tick.phase == Phase.START) {
            if (failed == null) {
                failed = new ArrayList();
            }

            try {
                Iterator var2 = failed.iterator();

                while (var2.hasNext()) {
                    CreativeCoreEventBus event = (CreativeCoreEventBus) var2.next();

                    for (int j = 0; j < event.texture.size(); ++j) {
                        event.downloader((EventType) event.texture.get(j), true);
                    }

                    event.texture.clear();
                }
            } catch (Exception var5) {}
        }

    }
}
