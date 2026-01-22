package com.creativemd.opf;

import net.minecraftforge.event.world.WorldEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Event handler for world unload events Stops all video textures when client disconnects or exits to menu
 */
public class WorldUnloadHandler {

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        // Only run on client side
        if (event.world.isRemote) {
            if (Utils.isDebugMode()) {
                System.out.println("[OPFrame] World unloading, stopping all video textures");
            }

            // Stop all active video textures
            VideoTexture.stopAllVideos();
        }
    }
}
