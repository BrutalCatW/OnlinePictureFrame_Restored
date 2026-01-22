package com.creativemd.opf;

import java.util.Objects;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GuiContainerSub extends GuiContainer {

    private static final ResourceLocation downloader = new ResourceLocation("opframe:textures/gui/gui.png");
    private final SubGui texture;

    GuiContainerSub(EntityPlayer player, TileEntityPicFrame te, SubGui gui, SubContainer container) {
        super(new ContainerSub(player, te, container));
        super.width = 372;
        super.height = 261;
        ((ContainerSub) super.inventorySlots).texture = this;
        gui.texture = container;
        gui.downloader = this;
        this.texture = gui;
        gui.downloader();
    }

    public SubGui downloader() {
        return this.texture;
    }

    void downloader(SubGui layer) {
        ((ContainerSub) super.inventorySlots).downloader.remove(layer.texture);
    }

    public void drawDefaultBackground() {}

    public void drawGuiContainerForegroundLayer(int par1, int par2) {
        GL11.glPushMatrix();
        int k = super.guiLeft;
        int l = super.guiTop;
        GL11.glTranslatef((float) (-k), (float) (-l), 0.0F);
        this.drawWorldBackground(0);
        int offX = (super.width - 372) / 2 - k;
        int offY = (super.height - 261) / 2 - l;
        GL11.glTranslatef((float) k, (float) l, 0.0F);
        GL11.glTranslatef((float) offX, (float) offY, 0.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        super.mc.renderEngine.bindTexture(downloader);
        func_146110_a(0, 0, 0.0F, 0.0F, 372, 261, 372.0F, 261.0F);
        this.texture.downloader(super.fontRendererObj);
        GL11.glTranslatef((float) (-offX), (float) (-offY), 0.0F);
        GL11.glEnable(2896);
        GL11.glPopMatrix();
    }

    public void keyTyped(char character, int key) {
        if (this.texture != null && !this.texture.downloader(character, key)) {
            super.keyTyped(character, key);
        }

    }

    public void handleInput() {
        if (Mouse.isCreated()) {
            int j = Mouse.getDWheel();
            if (j != 0) {
                ((SubGui) Objects.requireNonNull(this.texture)).creator();
            }

            ((SubGui) Objects.requireNonNull(this.texture)).url();
        }

        super.handleInput();
    }

    public void mouseClicked(int x, int y, int button) {
        super.mouseClicked(x, y, button);
        ((SubGui) Objects.requireNonNull(this.texture)).texture(button);
    }

    public void mouseClickMove(int x, int y, int button, long time) {
        super.mouseClickMove(x, y, button, time);
        ((SubGui) Objects.requireNonNull(this.texture)).owner();
    }

    protected void mouseMovedOrUp(int x, int y, int button) {
        super.mouseMovedOrUp(x, y, button);
        this.downloader(button);
    }

    private void downloader(int button) {
        ((SubGui) Objects.requireNonNull(this.texture)).downloader(button);
    }

    public void onGuiClosed() {
        this.texture.failed();
    }

    protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {}
}
