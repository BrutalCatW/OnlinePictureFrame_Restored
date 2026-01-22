package com.creativemd.opf;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * TileEntity for picture frames Handles texture loading, caching, and rendering properties
 */
public class TileEntityPicFrame extends TileEntity {

    // Client-only fields
    @SideOnly(Side.CLIENT)
    public DownloadThread downloader;

    @SideOnly(Side.CLIENT)
    public PictureTexture texture;

    @SideOnly(Side.CLIENT)
    public boolean loadFailed;

    // Shared fields (synced via NBT)
    public int renderDistance = 32;
    public String url = "";
    public String owner = "";
    public String creator = "";
    public float sizeX = 10.0F;
    public float sizeY = 10.0F;
    public boolean flipped;
    public byte rotation = 0; // Obfuscated name, original: headPos
    public byte posX = 0; // Obfuscated name, original: offsetX
    public byte posY = 0; // Obfuscated name, original: offsetY
    public boolean visibleFrame = true;
    public float transparency = 1.0F;

    @SideOnly(Side.CLIENT)
    public String errorMessage;

    public TileEntityPicFrame() {
        if (FMLCommonHandler.instance().getEffectiveSide().isClient()) {
            this.initClient();
        }
    }

    /**
     * Initialize client-side state Reset texture references without cleanup (cleanup is done explicitly when URL
     * changes or tile is invalidated)
     */
    @SideOnly(Side.CLIENT)
    public void initClient() {
        // Don't cleanup here - it's done in onDataPacket when URL changes, or in invalidate when block is removed
        this.texture = null;
        this.loadFailed = false;
        this.errorMessage = null;
    }

    /**
     * Check if texture should be loaded
     */
    @SideOnly(Side.CLIENT)
    public boolean shouldLoadTexture() {
        return !this.isTextureLoaded() && !this.loadFailed;
    }

    /**
     * Load texture from URL (called every frame until loaded)
     */
    @SideOnly(Side.CLIENT)
    public void loadTexture() {
        if (!this.shouldLoadTexture()) {
            return;
        }

        // Don't start new download if already downloading or too many active downloads
        if (this.downloader == null && DownloadThread.activeDownloads < 5) {
            // Apply URL prefix from config
            System.out.println("[OPFrame] TileEntity loading texture for URL: " + this.url);
            String fullUrl = OPFrame.CONFIG.applyUrlPrefix(this.url);
            System.out.println("[OPFrame] Full URL after prefix: " + fullUrl);

            // Check if already cached
            PictureTexture loadedTexture = (PictureTexture) DownloadThread.textureCache.get(fullUrl);
            if (loadedTexture == null) {
                synchronized (DownloadThread.downloadQueue) {
                    // Check if already queued
                    if (!DownloadThread.pendingUrls.contains(fullUrl)) {
                        // Validate URL
                        String validatedUrl = fullUrl;
                        if (!validatedUrl.startsWith("http")) {
                            if (Utils.isDebugMode()) {
                                System.out.println("[OPFrame] Broken link: " + validatedUrl);
                            }
                            validatedUrl = "404.png";
                        }

                        // Check if file type is supported
                        if (!Utils.isSupportedFileType(validatedUrl)) {
                            validatedUrl = "not_supported_filetype.png";
                        }

                        // Check if VLC is available for video files
                        if (Utils.isVideoFile(validatedUrl) && !VLCDiscovery.isVLCAvailable()) {
                            validatedUrl = System.getProperty("sun.arch.data.model").equals("32") ? "vlc32.png"
                                    : "vlc64.png";
                        }

                        // Start download
                        this.downloader = new DownloadThread(validatedUrl);
                        if (this.downloader.isFailed()) {
                            validatedUrl = "404.png";
                            this.downloader = new DownloadThread(validatedUrl);
                        }

                        if (Utils.isDebugMode()) {
                            System.out.println("[OPFrame] Started download: " + this.downloader);
                        }

                        return;
                    }
                }
            } else {
                // Use cached texture
                this.texture = loadedTexture;
            }
        }

        // Check if download completed
        if (this.downloader != null && this.downloader.isFinished()) {
            if (this.downloader.isFailed()) {
                this.loadFailed = this.downloader.isFailed();
                this.errorMessage = this.downloader.getUrl();

                if (Utils.isDebugMode()) {
                    System.out.println("[OPFrame] Download failed: " + this.loadFailed);
                }
            } else {
                // Create texture from downloaded data
                this.texture = DownloadThread.createTexture(this.downloader);
            }

            this.downloader = null;
        }
    }

    /**
     * Check if texture is loaded
     */
    @SideOnly(Side.CLIENT)
    public boolean isTextureLoaded() {
        return this.texture != null;
    }

    /**
     * Get max render distance squared
     */
    @SideOnly(Side.CLIENT)
    public double getMaxRenderDistanceSquared() {
        return Math.pow((double) this.renderDistance, 2.0D);
    }

    /**
     * Calculate bounding box based on size, position, and direction
     */
    public AxisAlignedBB getBoundingBox() {
        CubeObject cube = new CubeObject(0.0D, 0.0D, 0.0D, 0.05D, 1.0D, 1.0D);

        float sizeX = this.sizeX;
        float sizeY = this.sizeY;
        double offsetXAmount = 0.0D;
        double offsetYAmount = 0.0D;

        // Apply X offset
        if (this.posX == 1) {
            offsetXAmount += (double) (-sizeX + 1.0F) / 2.0D;
        } else if (this.posX == 2) {
            offsetXAmount += (double) (-sizeX + 1.0F);
        }

        // Apply Y offset
        if (this.posY == 1) {
            offsetYAmount += (double) (-sizeY + 1.0F) / 2.0D;
        } else if (this.posY == 2) {
            offsetYAmount += (double) (-sizeY + 1.0F);
        }

        ForgeDirection direction = ForgeDirection.getOrientation(this.getBlockMetadata());

        if (direction == ForgeDirection.UP) {
            cube.creator -= (double) (sizeX - 1.0F);
            cube.url -= (double) (sizeY - 1.0F);
            cube.creator -= offsetXAmount;
            cube.sizeY -= offsetXAmount;
            cube.url -= offsetYAmount;
            cube.sizeX -= offsetYAmount;
        } else {
            cube.sizeY += (double) (sizeX - 1.0F);
            cube.sizeX += (double) (sizeY - 1.0F);
            cube.creator += offsetXAmount;
            cube.sizeY += offsetXAmount;
            cube.url += offsetYAmount;
            cube.sizeX += offsetYAmount;
        }

        cube = new CubeObject(
                Math.min(cube.renderDistance, cube.creator),
                Math.min(cube.url, cube.sizeX),
                Math.min(cube.owner, cube.sizeY),
                Math.max(cube.renderDistance, cube.creator),
                Math.max(cube.url, cube.sizeX),
                Math.max(cube.owner, cube.sizeY));

        return CubeObject.rotateCube(cube, direction).toAABB()
                .getOffsetBoundingBox((double) this.xCoord, (double) this.yCoord, (double) this.zCoord);
    }

    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox() {
        return this.getBoundingBox();
    }

    @Override
    public void updateEntity() {
        if (this.worldObj.isRemote) {
            // Try to load texture if not loaded yet
            if (!this.isTextureLoaded() && !this.url.isEmpty()) {
                this.loadTexture();
            }

            // Tick animation if texture is loaded
            if (this.texture != null) {
                // Update video position for 3D audio
                if (this.texture instanceof VideoTexture) {
                    ((VideoTexture) this.texture).setFramePosition(this.xCoord, this.yCoord, this.zCoord);
                }

                this.texture.tick();
            }
        }
    }

    /**
     * Called when tile entity is removed/invalidated Cleanup video/texture resources to prevent memory leaks and sound
     * continuing after block is broken
     */
    @SideOnly(Side.CLIENT)
    @Override
    public void invalidate() {
        // Cleanup texture (especially important for VideoTexture to stop VLC)
        if (this.texture != null) {
            this.texture.cleanup();
            this.texture = null;
        }

        super.invalidate();
    }

    /**
     * Called when chunk is unloaded (e.g., when leaving server or dimension change) Cleanup textures to stop video
     * sound from continuing in menu
     */
    @SideOnly(Side.CLIENT)
    @Override
    public void onChunkUnload() {
        // Cleanup texture when chunk unloads to stop sound
        if (this.texture != null) {
            this.texture.cleanup();
            this.texture = null;
        }

        super.onChunkUnload();
    }

    /**
     * Check if player can use this tile entity Distance check removed to avoid PlayerAPI obfuscation issues Forge
     * handles distance check automatically in canInteractWith()
     */
    public boolean isUsableByPlayer(EntityPlayer player) {
        return this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) == this;
    }

    // Alias method with obfuscated name
    public boolean downloader(EntityPlayer player) {
        return isUsableByPlayer(player);
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setString("url", this.url);

        if (!nbt.hasKey("owner")) {
            nbt.setString("owner", this.owner);
        }

        if (!nbt.hasKey("creator")) {
            nbt.setString("creator", this.creator);
        }

        nbt.setFloat("sizeX", this.sizeX);
        nbt.setFloat("sizeY", this.sizeY);
        nbt.setInteger("render", this.renderDistance);
        nbt.setByte("offsetX", this.posX);
        nbt.setByte("offsetY", this.posY);
        nbt.setFloat("transparency", this.transparency);
        nbt.setBoolean("visibleFrame", this.visibleFrame);
        nbt.setBoolean("flipped", this.flipped);
        nbt.setByte("headPos", this.rotation);
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        this.url = nbt.getString("url");
        this.owner = nbt.getString("owner");
        this.creator = nbt.getString("creator");
        this.sizeX = nbt.getFloat("sizeX");
        this.sizeY = nbt.getFloat("sizeY");
        this.renderDistance = nbt.getInteger("render");
        this.posX = nbt.getByte("offsetX");
        this.posY = nbt.getByte("offsetY");
        this.transparency = nbt.hasKey("transparency") ? nbt.getFloat("transparency") : 1.0F;
        this.visibleFrame = nbt.getBoolean("visibleFrame");
        this.flipped = nbt.getBoolean("flipped");
        this.rotation = nbt.getByte("headPos");
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setString("url", this.url);

        if (!nbt.hasKey("owner")) {
            nbt.setString("owner", this.owner);
        }

        if (!nbt.hasKey("creator")) {
            nbt.setString("creator", this.creator);
        }

        nbt.setFloat("sizeX", this.sizeX);
        nbt.setFloat("sizeY", this.sizeY);
        nbt.setInteger("render", this.renderDistance);
        nbt.setByte("offsetX", this.posX);
        nbt.setByte("offsetY", this.posY);
        nbt.setFloat("transparency", this.transparency);
        nbt.setBoolean("visibleFrame", this.visibleFrame);
        nbt.setBoolean("flipped", this.flipped);
        nbt.setByte("headPos", this.rotation);

        return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, this.blockMetadata, nbt);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
        super.onDataPacket(net, pkt);
        NBTTagCompound nbt = pkt.func_148857_g();

        // Check if URL changed to determine if cleanup is needed
        String oldUrl = this.url;
        String newUrl = nbt.getString("url");
        boolean urlChanged = !oldUrl.equals(newUrl);

        // Update all properties
        this.url = newUrl;
        this.owner = nbt.getString("owner");
        this.creator = nbt.getString("creator");
        this.sizeX = nbt.getFloat("sizeX");
        this.sizeY = nbt.getFloat("sizeY");
        this.renderDistance = nbt.getInteger("render");
        this.posX = nbt.getByte("offsetX");
        this.posY = nbt.getByte("offsetY");
        this.transparency = nbt.getFloat("transparency");
        this.visibleFrame = nbt.getBoolean("visibleFrame");
        this.flipped = nbt.getBoolean("flipped");
        this.rotation = nbt.getByte("headPos");

        // Only cleanup if URL actually changed
        if (urlChanged && this.texture != null) {
            this.texture.cleanup();
        }

        this.initClient();
        this.worldObj.markBlockRangeForRenderUpdate(
                this.xCoord,
                this.yCoord,
                this.zCoord,
                this.xCoord,
                this.yCoord,
                this.zCoord);
    }

    /**
     * Notify world of tile entity update
     */
    public void notifyUpdate() {
        if (!this.worldObj.isRemote) {
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
            this.markDirty();
        }
    }

    // Getters
    public DownloadThread getDownloader() {
        return this.downloader;
    }

    public PictureTexture getTexture() {
        return this.texture;
    }

    public boolean isFailed() {
        return this.loadFailed;
    }

    public int getRenderDistance() {
        return this.renderDistance;
    }

    public String getUrl() {
        return this.url;
    }

    public String getOwner() {
        return this.owner;
    }

    public String getCreator() {
        return this.creator;
    }

    public float getSizeX() {
        return this.sizeX;
    }

    public float getSizeY() {
        return this.sizeY;
    }

    public boolean isFlipped() {
        return this.flipped;
    }

    public byte getHeadPos() {
        return this.rotation;
    }

    public byte getRotation() {
        return this.rotation;
    }

    public byte getOffsetX() {
        return this.posX;
    }

    public byte getPosX() {
        return this.posX;
    }

    public byte getOffsetY() {
        return this.posY;
    }

    public byte getPosY() {
        return this.posY;
    }

    public boolean isVisibleFrame() {
        return this.visibleFrame;
    }

    public float getTransparency() {
        return this.transparency;
    }

    public String getErrorMessage() {
        return this.errorMessage;
    }

    // Setters
    public void setDownloader(DownloadThread downloader) {
        this.downloader = downloader;
    }

    public void setTexture(PictureTexture texture) {
        this.texture = texture;
    }

    public void setFailed(boolean failed) {
        this.loadFailed = failed;
    }

    public void setRenderDistance(int renderDistance) {
        this.renderDistance = renderDistance;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public void setCreator(String creator) {
        this.creator = creator;
    }

    public void setSizeX(float sizeX) {
        this.sizeX = sizeX;
    }

    public void setSizeY(float sizeY) {
        this.sizeY = sizeY;
    }

    public void setFlipped(boolean flipped) {
        this.flipped = flipped;
    }

    public void setHeadPos(byte headPos) {
        this.rotation = headPos;
    }

    public void setRotation(byte rotation) {
        this.rotation = rotation;
    }

    public void setOffsetX(byte offsetX) {
        this.posX = offsetX;
    }

    public void setPosX(byte posX) {
        this.posX = posX;
    }

    public void setOffsetY(byte offsetY) {
        this.posY = offsetY;
    }

    public void setPosY(byte posY) {
        this.posY = posY;
    }

    public void setVisibleFrame(boolean visibleFrame) {
        this.visibleFrame = visibleFrame;
    }

    public void setTransparency(float transparency) {
        this.transparency = transparency;
    }

    public void setErrorMessage(String error) {
        this.errorMessage = error;
    }

    // Alias methods for obfuscated code compatibility
    public void owner() {
        notifyUpdate();
    }

    public void failed() {
        if (FMLCommonHandler.instance().getEffectiveSide().isClient()) {
            initClient();
        }
        notifyUpdate();
    }

    /**
     * Check if frame should be rendered (has valid URL)
     */
    public boolean renderDistance() {
        return !this.url.isEmpty();
    }
}
