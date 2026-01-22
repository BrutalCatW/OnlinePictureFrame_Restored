package com.creativemd.opf;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Client-side initialization for OPFrame Registers renderers for picture frames
 */
@SideOnly(Side.CLIENT)
public class OPFrameClient {

    public static int renderID;
    public static int downloader; // Alias for obfuscated code

    /**
     * Initialize client-side rendering
     */
    public static void initClient() {
        renderID = RenderingRegistry.getNextAvailableRenderId();
        downloader = renderID; // Initialize alias
        RenderingRegistry.registerBlockHandler(renderID, new PicBlockRenderer());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityPicFrame.class, new PicTileRenderer());
    }
}
