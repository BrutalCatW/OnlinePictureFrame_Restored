package com.creativemd.opf;

import net.minecraft.client.gui.FontRenderer;

import org.lwjgl.opengl.GL11;

public class GuiLabel extends GuiControl {

    private final String downloader;

    public GuiLabel(String title, int x, int y) {
        this(GuiControl.texture.fontRenderer, title, x, y);
    }

    private GuiLabel(FontRenderer font, String title, int x, int y) {
        super(title, x, y, font.getStringWidth(title), font.FONT_HEIGHT);
        this.downloader = title;
    }

    public void downloader(FontRenderer renderer) {
        if (this.sizeX()) {
            GL11.glDisable(2896);
            renderer.drawStringWithShadow(this.downloader, 0, super.url / 4, 14737632);
        }

    }

    private boolean sizeX() {
        return true;
    }
}
