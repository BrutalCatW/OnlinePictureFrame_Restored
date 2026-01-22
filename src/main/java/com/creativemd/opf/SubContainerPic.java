package com.creativemd.opf;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;

public class SubContainerPic extends SubContainer {

    private final TileEntityPicFrame tileEntityPicFrame;

    public SubContainerPic(TileEntityPicFrame teFrame, EntityPlayer player) {
        super(player);
        this.tileEntityPicFrame = teFrame;
    }

    public void texture() {}

    public void downloader(int controlID, NBTTagCompound nbt, EntityPlayer player) {
        if (controlID == 0 && player != null && Utils.texture(player)) {
            if (Utils.renderDistance(player)) {
                // Apply server's URL prefix to ensure all clients see the same image
                // If URL is already absolute (http://...), prefix won't be applied
                String url = nbt.getString("url");
                this.tileEntityPicFrame.url = OPFrame.CONFIG.applyUrlPrefix(url);
            } else if (!nbt.getString("url").equals(this.tileEntityPicFrame.url)) {
                player.addChatMessage(new ChatComponentText("§7[§9OPF§7] §cНедостаточно прав менять картинку"));
            }

            this.tileEntityPicFrame.sizeX = Utils.downloader(player) ? nbt.getFloat("x")
                    : (nbt.getFloat("x") > 15.0F ? this.tileEntityPicFrame.sizeX : nbt.getFloat("x"));
            this.tileEntityPicFrame.sizeY = Utils.downloader(player) ? nbt.getFloat("y")
                    : (nbt.getFloat("y") > 15.0F ? this.tileEntityPicFrame.sizeX : nbt.getFloat("y"));
            this.tileEntityPicFrame.renderDistance = Utils.downloader(player) ? nbt.getInteger("render")
                    : Math.min(nbt.getInteger("render"), 80);
            this.tileEntityPicFrame.posX = nbt.getByte("posX");
            this.tileEntityPicFrame.posY = nbt.getByte("posY");
            this.tileEntityPicFrame.transparency = nbt.getFloat("transparency");
            this.tileEntityPicFrame.visibleFrame = nbt.getBoolean("visibleFrame");
            this.tileEntityPicFrame.flipped = nbt.getBoolean("flipped");
            this.tileEntityPicFrame.rotation = nbt.getByte("headPos");
            this.tileEntityPicFrame.creator = nbt.getString("creator");
            this.tileEntityPicFrame.owner();
        }

    }
}
