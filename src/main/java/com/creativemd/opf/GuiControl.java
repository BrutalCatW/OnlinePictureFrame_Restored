package com.creativemd.opf;

import javax.vecmath.Vector2d;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public abstract class GuiControl {

    public static Minecraft texture = Minecraft.getMinecraft();
    public int failed;
    public int renderDistance;
    public int url;
    public boolean owner;
    public SubGui creator;
    public String sizeX;
    int sizeY;

    public GuiControl(String name, int x, int y, int width, int height) {
        this.sizeX = name;
        this.failed = x;
        this.renderDistance = y;
        this.sizeY = width;
        this.url = height;
        this.owner = true;
    }

    static void downloader() {
        texture.getSoundHandler()
                .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
    }

    public static Vector2d downloader(int width, int height) {
        Minecraft mc = Minecraft.getMinecraft();
        ScaledResolution scaledresolution = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
        int i = scaledresolution.getScaledWidth();
        int j = scaledresolution.getScaledHeight();
        int x = Mouse.getEventX() * i / mc.displayWidth;
        int y = j - Mouse.getEventY() * j / mc.displayHeight - 1;
        x -= (i - width) / 2;
        y -= (j - height) / 2;
        return new Vector2d((double) x, (double) y);
    }

    private static Vector2d downloader(Vector2d pos, Vector2d center) {
        Vector2d result = new Vector2d(pos);
        result.sub(center);
        Vector2d temp = new Vector2d(result);
        result.x = Math.cos(Math.toRadians(0.0D)) * temp.x - Math.sin(Math.toRadians(0.0D)) * temp.y;
        result.y = Math.sin(Math.toRadians(0.0D)) * temp.x + Math.cos(Math.toRadians(0.0D)) * temp.y;
        result.add(center);
        return result;
    }

    public abstract void downloader(FontRenderer var1);

    public void texture(FontRenderer renderer) {
        Vector2d centerOffset = this.sizeX();
        GL11.glPushMatrix();
        GL11.glTranslated((double) this.failed + centerOffset.x, (double) this.renderDistance + centerOffset.y, 0.0D);
        GL11.glRotated(0.0D, 0.0D, 0.0D, 1.0D);
        GL11.glTranslated(-centerOffset.x, -centerOffset.y, 0.0D);
        this.downloader(renderer);
        GL11.glPopMatrix();
    }

    public boolean texture() {
        return this.owner;
    }

    boolean failed() {
        Vector2d mouse = this.creator.sizeX();
        Vector2d pos = this.failed((int) mouse.x, (int) mouse.y);
        return this.owner && this.texture((int) pos.x, (int) pos.y);
    }

    public boolean texture(int posX, int posY) {
        return posX >= this.failed && posX < this.failed + this.sizeY
                && posY >= this.renderDistance
                && posY < this.renderDistance + this.url;
    }

    public boolean renderDistance() {
        return false;
    }

    public boolean downloader(int posX, int posY, int button) {
        return false;
    }

    public boolean url() {
        return false;
    }

    public void failed(int posX, int posY, int button) {}

    public void texture(int posX, int posY, int button) {}

    public boolean downloader(String name) {
        return this.sizeX.equalsIgnoreCase(name);
    }

    public void owner() {}

    public boolean downloader(char character, int key) {
        return false;
    }

    public void creator() {}

    public void downloader(GuiControlEvent event) {
        this.creator.downloader(event);
    }

    private Vector2d sizeX() {
        return new Vector2d((double) ((float) this.sizeY / 2.0F), (double) ((float) this.url / 2.0F));
    }

    public Vector2d failed(int x, int y) {
        Vector2d pos = new Vector2d((double) x, (double) y);
        Vector2d centerOffset = this.sizeX();
        return downloader(
                pos,
                new Vector2d((double) this.failed + centerOffset.x, (double) this.renderDistance + centerOffset.y));
    }
}
