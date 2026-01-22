package com.creativemd.opf;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;

public class CreateFrameCommand implements ICommand {

    private List<String> downloader = new ArrayList();

    public CreateFrameCommand() {
        this.downloader.add("frame");
        this.downloader.add("createframe");
        this.downloader.add("giveframe");
    }

    public String getCommandName() {
        return "makeframe";
    }

    public String getCommandUsage(ICommandSender sender) {
        return "/makeframe name.(png|gif)";
    }

    public List getCommandAliases() {
        return this.downloader;
    }

    public void processCommand(ICommandSender sender, String[] args) {
        if (sender instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) sender;
            switch (args.length) {
                case 0:
                    player.addChatMessage(
                            new ChatComponentText(
                                    "§7[§9OPF§7] §cНедостаточно аргументов. " + this.getCommandUsage(sender)));
                    break;
                case 1:
                    String pictureName = args[0];
                    // Apply URL prefix from server config for validation
                    String fullLink = OPFrame.CONFIG.applyUrlPrefix(pictureName);
                    if (fullLink.startsWith("http") && Utils.url(fullLink) != 200) {
                        player.addChatMessage(
                                new ChatComponentText("§7[§9OPF§7] §cТакой картинки нет: " + pictureName));
                        return;
                    }

                    ItemStack frame = new ItemStack(Item.getItemFromBlock(OPFrame.blockPicFrame));
                    frame.setStackDisplayName("§c" + pictureName);
                    // Store FULL URL (with server's prefix applied) so all clients see the same image
                    // If input is already absolute (http://...), fullLink == pictureName
                    frame.getTagCompound().setString("url", fullLink);
                    frame.getTagCompound().setString("creator", player.getGameProfile().getName());
                    frame.getTagCompound().setFloat("sizeX", 10.0F);
                    frame.getTagCompound().setFloat("sizeY", 5.5F);
                    frame.getTagCompound().setInteger("render", 50);
                    frame.getTagCompound().setBoolean("visibleFrame", true);
                    player.inventory.addItemStackToInventory(frame);
            }

        }
    }

    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        if (!(sender instanceof EntityPlayerMP)) {
            return false;
        } else {
            EntityPlayerMP mpPlayer = (EntityPlayerMP) sender;
            return MinecraftServer.getServer().getConfigurationManager().func_152596_g(mpPlayer.getGameProfile())
                    && Utils.failed((EntityPlayer) mpPlayer);
        }
    }

    public List addTabCompletionOptions(ICommandSender p_71516_1_, String[] p_71516_2_) {
        return null;
    }

    public boolean isUsernameIndex(String[] p_82358_1_, int p_82358_2_) {
        return false;
    }

    public int compareTo(Object o) {
        return 0;
    }
}
