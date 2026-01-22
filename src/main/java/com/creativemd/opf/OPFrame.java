package com.creativemd.opf;

import java.io.File;

import net.minecraftforge.common.MinecraftForge;

import com.creativemd.opf.common.packet.CreativeCorePacket;
import com.creativemd.opf.common.packet.CreativeMessageHandler;
import com.creativemd.opf.common.packet.GuiControlPacket;
import com.creativemd.opf.common.packet.GuiLayerPacket;
import com.creativemd.opf.common.packet.GuiUpdatePacket;
import com.creativemd.opf.common.packet.PacketReciever;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.Mod.Instance;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@Mod(modid = OPFrame.MODID, name = "OnlinePictureFrame Restored", version = OPFrame.VERSION)
public class OPFrame {

    public static final String MODID = "opframe";
    public static final String VERSION = "2.0.0";

    // Built-in fallback images
    public static final String VLC_32_PNG = "vlc32.png";
    public static final String VLC_64_PNG = "vlc64.png";
    public static final String ERROR_404_PNG = "404.png";
    public static final String NOT_SUPPORTED_PNG = "not_supported_filetype.png";

    @Instance(MODID)
    public static OPFrame instance;

    public static OPFrameConfig CONFIG;
    public static SimpleNetworkWrapper network;
    public static SimpleNetworkWrapper texture; // Alias for obfuscated code
    public static BlockPicFrame blockPicFrame;

    private static final TickHandler tickHandler = new TickHandler();

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        // Load configuration
        File configFile = new File(event.getModConfigurationDirectory(), "OnlinePictureFrame.cfg");
        System.out.println("[OPFrame] Loading config from: " + configFile.getAbsolutePath());

        CONFIG = new OPFrameConfig(configFile);

        // Always log config on startup
        System.out.println("[OPFrame] Config loaded successfully");
        System.out
                .println("[OPFrame] URL Prefix: '" + (CONFIG.urlPrefix.isEmpty() ? "(none)" : CONFIG.urlPrefix) + "'");
        System.out.println("[OPFrame] Proxy enabled: " + CONFIG.useProxy);
        if (CONFIG.useProxy) {
            System.out.println("[OPFrame] Proxy: '" + CONFIG.proxyHost + "':" + CONFIG.proxyPort);
            if (CONFIG.proxyUsername != null && !CONFIG.proxyUsername.isEmpty()) {
                System.out.println("[OPFrame] Proxy authentication configured for user: " + CONFIG.proxyUsername);
            }
        }
        System.out.println("[OPFrame] Debug logging: " + CONFIG.enableDebugLogging);
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        // Register network channel
        network = NetworkRegistry.INSTANCE.newSimpleChannel("OPFramePacket");
        texture = network; // Initialize alias
        network.registerMessage(PacketReciever.class, CreativeMessageHandler.class, 0, Side.CLIENT);
        network.registerMessage(PacketReciever.class, CreativeMessageHandler.class, 0, Side.SERVER);

        // Register GUI handler
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new GuiHandler());

        // Register packets
        CreativeCorePacket.registerPacket(GuiUpdatePacket.class, "guiupdatepacket");
        CreativeCorePacket.registerPacket(GuiControlPacket.class, "guicontrolpacket");
        CreativeCorePacket.registerPacket(GuiLayerPacket.class, "guilayerpacket");

        // Register tick handler
        FMLCommonHandler.instance().bus().register(tickHandler);

        // Register world unload handler for video cleanup
        MinecraftForge.EVENT_BUS.register(new WorldUnloadHandler());

        // Register block
        blockPicFrame = new BlockPicFrame();
        GameRegistry.registerBlock(blockPicFrame, "opframe_block");
        blockPicFrame.setBlockName("opframe");

        // Register tile entity
        GameRegistry.registerTileEntity(TileEntityPicFrame.class, "OPFrameTileEntity");

        // Client-side initialization
        if (FMLCommonHandler.instance().getEffectiveSide().isClient()) {
            initClient();
        }

        if (CONFIG.enableDebugLogging) {
            System.out.println("[OPFrame] Initialization complete");
        }
    }

    @EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        // Register commands
        event.registerServerCommand(new CreateFrameCommand());

        if (CONFIG.enableDebugLogging) {
            System.out.println("[OPFrame] Server starting - commands registered");
        }
    }

    @SideOnly(Side.CLIENT)
    private void initClient() {
        OPFrameClient.initClient();

        if (CONFIG.enableDebugLogging) {
            System.out.println("[OPFrame] Client initialization complete");
        }
    }
}
