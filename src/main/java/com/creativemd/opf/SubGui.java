package com.creativemd.opf;

import java.util.ArrayList;
import java.util.Iterator;

import javax.vecmath.Vector2d;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.nbt.NBTTagCompound;

import com.creativemd.opf.common.packet.GuiControlPacket;
import com.creativemd.opf.common.packet.GuiLayerPacket;
import com.creativemd.opf.common.packet.PacketHandler;

public abstract class SubGui {

    private static final Minecraft owner = Minecraft.getMinecraft();
    private final CreativeCoreEventBus creator = new CreativeCoreEventBus();
    public GuiContainerSub downloader;
    public SubContainer texture;
    public ArrayList<GuiControl> failed = new ArrayList();
    int renderDistance = 372;
    int url = 261;

    public SubGui() {
        this.creator.downloader((Object) this);
    }

    private int sizeY() {
        return 0;
    }

    public void downloader(NBTTagCompound nbt, boolean isPacket) {
        if (!isPacket) {
            PacketHandler.sendPacketToServer(new GuiLayerPacket(nbt, this.sizeY(), false));
        }

    }

    private void texture(NBTTagCompound nbt) {
        this.texture(nbt, false);
    }

    public void texture(NBTTagCompound nbt, boolean isPacket) {
        this.failed();
        if (!isPacket) {
            PacketHandler.sendPacketToServer(new GuiLayerPacket(nbt, this.sizeY(), true));
        }

        this.downloader.downloader(this);
    }

    void downloader() {
        this.texture();

        Iterator i;
        GuiControl control;
        for (i = this.failed.iterator(); i.hasNext(); control.creator = this) {
            control = (GuiControl) i.next();
        }

        if (this.texture != null) {
            for (int var3 = 0; var3 < this.texture.failed.size(); ++var3) {
                ((ContainerControl) this.texture.failed.get(var3)).downloader();
                this.failed.add(((ContainerControl) this.texture.failed.get(var3)).downloader);
            }
        }

        for (i = this.failed.iterator(); i.hasNext(); control.creator = this) {
            control = (GuiControl) i.next();
        }

    }

    protected GuiControl downloader(String name) {
        Iterator var2 = this.failed.iterator();

        while (var2.hasNext()) {
            GuiControl control = (GuiControl) var2.next();
            if (control.sizeX.equalsIgnoreCase(name)) {
                return control;
            }
        }

        return null;
    }

    public abstract void texture();

    void failed() {
        Iterator var1 = this.failed.iterator();

        while (var1.hasNext()) {
            GuiControl control = (GuiControl) var1.next();
            control.creator();
        }

        this.creator.texture();
    }

    public void downloader(GuiControlEvent event) {
        this.creator.downloader((EventType) event);
    }

    public void renderDistance() {}

    protected void downloader(NBTTagCompound nbt) {
        PacketHandler.sendPacketToServer(new GuiControlPacket(this.sizeY(), 0, nbt));
    }

    void url() {
        Vector2d mouse = this.sizeX();
        Iterator var2 = this.failed.iterator();

        while (var2.hasNext()) {
            GuiControl control = (GuiControl) var2.next();
            Vector2d pos = control.failed((int) mouse.x, (int) mouse.y);
            if (control.texture()) {
                control.texture((int) pos.x, (int) pos.y, 0);
            }
        }

    }

    void downloader(int button) {
        Vector2d mouse = this.sizeX();
        Iterator var3 = this.failed.iterator();

        while (var3.hasNext()) {
            GuiControl control = (GuiControl) var3.next();
            Vector2d pos = control.failed((int) mouse.x, (int) mouse.y);
            if (control.texture()) {
                control.failed((int) pos.x, (int) pos.y, button);
            }
        }

    }

    void texture(int button) {
        Vector2d mouse = this.sizeX();
        Iterator var3 = this.failed.iterator();

        while (var3.hasNext()) {
            GuiControl control = (GuiControl) var3.next();
            Vector2d pos = control.failed((int) mouse.x, (int) mouse.y);
            if (control.texture()) {
                if (control.texture((int) pos.x, (int) pos.y) && control.downloader((int) pos.x, (int) pos.y, button)) {
                    control.downloader((GuiControlEvent) (new ControlClickEvent(control)));
                    return;
                }

                control.owner();
            }
        }

    }

    void owner() {
        Vector2d mouse = this.sizeX();
        Iterator var2 = this.failed.iterator();

        GuiControl control;
        Vector2d pos;
        do {
            if (!var2.hasNext()) {
                return;
            }

            control = (GuiControl) var2.next();
            pos = control.failed((int) mouse.x, (int) mouse.y);
        } while (!control.texture() || !control.texture((int) pos.x, (int) pos.y) || !control.url());

    }

    void creator() {
        Vector2d mouse = this.sizeX();
        Iterator var2 = this.failed.iterator();

        GuiControl control;
        Vector2d pos;
        do {
            if (!var2.hasNext()) {
                return;
            }

            control = (GuiControl) var2.next();
            pos = control.failed((int) mouse.x, (int) mouse.y);
        } while (!control.texture() || !control.texture((int) pos.x, (int) pos.y) || !control.renderDistance());

    }

    boolean downloader(char character, int key) {
        Iterator var3 = this.failed.iterator();

        GuiControl control;
        do {
            if (!var3.hasNext()) {
                if (key != 1 && key != owner.gameSettings.keyBindInventory.getKeyCode()) {
                    return false;
                }

                this.texture(new NBTTagCompound());
                owner.thePlayer.closeScreen();
                return true;
            }

            control = (GuiControl) var3.next();
        } while (!control.texture() || !control.downloader(character, key));

        return true;
    }

    public Vector2d sizeX() {
        return GuiControl.downloader(this.renderDistance, this.url);
    }

    void downloader(FontRenderer fontRenderer) {
        for (int i = this.failed.size() - 1; i >= 0; --i) {
            GuiControl control = (GuiControl) this.failed.get(i);
            if (control.owner && control.renderDistance + control.url >= 0 && control.renderDistance <= this.url) {
                control.texture(fontRenderer);
            }
        }

    }
}
