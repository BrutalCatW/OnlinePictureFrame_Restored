package com.creativemd.opf;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ChatAllowedCharacters;

import org.apache.commons.lang3.ArrayUtils;
import org.lwjgl.opengl.GL11;

public class GuiTextfield extends GuiControl {

    private static final FontRenderer flipped;
    private static final int MAX_LENGTH = 512; // Maximum text length for long URLs
    public String downloader;
    private boolean rotation = false;
    private int posX;
    private int posY = 0;
    private int visibleFrame = 0;
    private char[] transparency;
    private int error;

    public GuiTextfield(String name, String text, int x, int y, int width, int height) {
        super(name, x, y, width, height);
        this.downloader = text;
    }

    public void owner() {
        this.rotation = false;
    }

    public GuiTextfield sizeX() {
        this.transparency = new char[] { '-', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', '.' };
        return this;
    }

    private String sizeY() {
        return this.visibleFrame != -1 && this.visibleFrame != this.posX && this.downloader != null ? this.downloader
                .substring(Math.min(this.posX, this.visibleFrame), Math.max(this.posX, this.visibleFrame)) : "";
    }

    public boolean downloader(int posX, int posY, int button) {
        boolean wasFocused = this.rotation;
        this.rotation = true;
        if (!wasFocused) {
            this.error = 0;
        }

        int l = posX - (super.failed - super.sizeY / 2);
        String s = flipped.trimStringToWidth(this.downloader.substring(this.posY), this.flipped());
        this.creator(flipped.trimStringToWidth(s, l).length() + this.posY);
        return true;
    }

    private void texture(String text) {
        String s1 = "";
        String s2 = ChatAllowedCharacters.filerAllowedCharacters(text);
        StringBuilder s3 = new StringBuilder();
        char[] chars = s2.toCharArray();
        int j;
        int k;
        if (this.transparency != null) {
            j = chars.length;

            for (k = 0; k < j; ++k) {
                char l = chars[k];
                if (ArrayUtils.contains(this.transparency, l)) {
                    s3.append(l);
                }
            }

            s2 = s3.toString();
        }

        int var10 = Math.min(this.posX, this.visibleFrame);
        j = Math.max(this.posX, this.visibleFrame);
        k = MAX_LENGTH - this.downloader.length() - (var10 - this.visibleFrame);
        if (this.downloader.length() > 0) {
            s1 = s1 + this.downloader.substring(0, var10);
        }

        int var11;
        if (k < s2.length()) {
            s1 = s1 + s2.substring(0, k);
            var11 = k;
        } else {
            s1 = s1 + s2;
            var11 = s2.length();
        }

        if (this.downloader.length() > 0 && j < this.downloader.length()) {
            s1 = s1 + this.downloader.substring(j);
        }

        this.downloader = s1;
        this.downloader(var10 - this.visibleFrame + var11);
        this.downloader(new ControlChangedEvent(this));
    }

    private void downloader(int offset) {
        this.creator(this.visibleFrame + offset);
    }

    private int texture(int pos) {
        return this.failed(pos);
    }

    private int failed(int pos) {
        return this.func_146197_a(pos, this.posX);
    }

    private int func_146197_a(int p_146197_1_, int p_146197_2_) {
        int k = p_146197_2_;
        boolean flag1 = p_146197_1_ < 0;
        int l = Math.abs(p_146197_1_);

        for (int i1 = 0; i1 < l; ++i1) {
            if (!flag1) {
                int j1 = this.downloader.length();
                k = this.downloader.indexOf(32, k);
                if (k == -1) {
                    k = j1;
                } else {
                    while (k < j1 && this.downloader.charAt(k) == ' ') {
                        ++k;
                    }
                }
            } else {
                while (k > 0 && this.downloader.charAt(k - 1) == ' ') {
                    --k;
                }

                while (k > 0 && this.downloader.charAt(k - 1) != ' ') {
                    --k;
                }
            }
        }

        return k;
    }

    private void renderDistance(int pos) {
        if (this.downloader.length() != 0) {
            if (this.visibleFrame != this.posX) {
                this.texture("");
            } else {
                this.url(this.texture(pos) - this.posX);
            }
        }

        this.downloader(new ControlChangedEvent(this));
    }

    private void url(int pos) {
        if (this.downloader.length() != 0) {
            if (this.visibleFrame != this.posX) {
                this.texture("");
            } else {
                boolean flag = pos < 0;
                int j = flag ? this.posX + pos : this.posX;
                int k = flag ? this.posX : this.posX + pos;
                String s = "";
                if (j >= 0) {
                    s = this.downloader.substring(0, j);
                }

                if (k < this.downloader.length()) {
                    s = s + this.downloader.substring(k);
                }

                this.downloader = s;
                if (flag) {
                    this.downloader(pos);
                }
            }
        }

        this.downloader(new ControlChangedEvent(this));
    }

    private int flipped() {
        return super.sizeY - 8;
    }

    private void owner(int p_146199_1_) {
        int j = this.downloader.length();
        if (p_146199_1_ > j) {
            p_146199_1_ = j;
        }

        if (p_146199_1_ < 0) {
            p_146199_1_ = 0;
        }

        this.visibleFrame = p_146199_1_;
        if (flipped != null) {
            if (this.posY > j) {
                this.posY = j;
            }

            int k = this.flipped();
            String s = flipped.trimStringToWidth(this.downloader.substring(this.posY), k);
            int l = s.length() + this.posY;
            if (p_146199_1_ == this.posY) {
                this.posY -= flipped.trimStringToWidth(this.downloader, k, true).length();
            }

            if (p_146199_1_ > l) {
                this.posY += p_146199_1_ - l;
            } else if (p_146199_1_ <= this.posY) {
                this.posY -= this.posY - p_146199_1_;
            }

            if (this.posY < 0) {
                this.posY = 0;
            }

            if (this.posY > j) {
                this.posY = j;
            }
        }

    }

    private void creator(int pos) {
        this.posX = pos;
        int j = this.downloader.length();
        if (this.posX < 0) {
            this.posX = 0;
        }

        if (this.posX > j) {
            this.posX = j;
        }

        this.owner(this.posX);
    }

    public boolean downloader(char character, int key) {
        if (!this.rotation) {
            return false;
        } else {
            switch (character) {
                case '\u0001':
                    this.creator(this.downloader.length());
                    this.owner(0);
                    return true;
                case '\u0003':
                    GuiScreen.setClipboardString(this.sizeY());
                    return true;
                case '\u0016':
                    this.texture(GuiScreen.getClipboardString());
                    return true;
                case '\u0018':
                    GuiScreen.setClipboardString(this.sizeY());
                    this.texture("");
                    return true;
                default:
                    switch (key) {
                        case 14:
                            if (GuiScreen.isCtrlKeyDown()) {
                                this.renderDistance(-1);
                            } else {
                                this.url(-1);
                            }

                            return true;
                        case 199:
                            if (GuiScreen.isShiftKeyDown()) {
                                this.owner(0);
                            } else {
                                this.creator(0);
                            }

                            return true;
                        case 203:
                            if (GuiScreen.isShiftKeyDown()) {
                                if (GuiScreen.isCtrlKeyDown()) {
                                    this.owner(this.failed(-1));
                                } else {
                                    this.owner(this.visibleFrame - 1);
                                }
                            } else if (GuiScreen.isCtrlKeyDown()) {
                                this.creator(this.texture(-1));
                            } else {
                                this.downloader(-1);
                            }

                            return true;
                        case 205:
                            if (GuiScreen.isShiftKeyDown()) {
                                if (GuiScreen.isCtrlKeyDown()) {
                                    this.owner(this.failed(1));
                                } else {
                                    this.owner(this.visibleFrame + 1);
                                }
                            } else if (GuiScreen.isCtrlKeyDown()) {
                                this.creator(this.texture(1));
                            } else {
                                this.downloader(1);
                            }

                            return true;
                        case 207:
                            if (GuiScreen.isShiftKeyDown()) {
                                this.owner(this.downloader.length());
                            } else {
                                this.creator(this.downloader.length());
                            }

                            return true;
                        case 211:
                            if (GuiScreen.isCtrlKeyDown()) {
                                this.renderDistance(1);
                            } else {
                                this.url(1);
                            }

                            return true;
                        default:
                            if (ChatAllowedCharacters.isAllowedCharacter(character)) {
                                this.texture(Character.toString(character));
                                return true;
                            } else {
                                return false;
                            }
                    }
            }
        }
    }

    public void downloader(FontRenderer renderer) {
        Gui.drawRect(-1, -1, super.sizeY + 1, super.url + 1, -12895429);
        Gui.drawRect(0, 0, super.sizeY, super.url, 1711276032);
        int enabledColor = 14737632;
        int j = this.posX - this.posY;
        int k = this.visibleFrame - this.posY;
        String s = flipped.trimStringToWidth(this.downloader.substring(this.posY), this.flipped());
        boolean flag = j >= 0 && j <= s.length();
        boolean flag1 = this.rotation && this.error / 6 % 2 == 0 && flag;
        int i1 = (super.url - 8) / 2;
        int j1 = 4;
        if (k > s.length()) {
            k = s.length();
        }

        if (s.length() > 0) {
            String flag2 = flag ? s.substring(0, j) : s;
            j1 = flipped.drawStringWithShadow(flag2, 4, i1, enabledColor);
        }

        boolean var14 = this.posX < this.downloader.length() || this.downloader.length() >= MAX_LENGTH;
        int k1 = j1;
        if (!flag) {
            k1 = j > 0 ? 4 + super.sizeY : 4;
        } else if (var14) {
            k1 = j1 - 1;
            --j1;
        }

        if (s.length() > 0 && flag && j < s.length()) {
            flipped.drawStringWithShadow(s.substring(j), j1, i1, enabledColor);
        }

        if (flag1) {
            if (var14) {
                Gui.drawRect(k1, i1 - 1, k1 + 1, i1 + 1 + flipped.FONT_HEIGHT, -3092272);
            } else {
                flipped.drawStringWithShadow("_", k1, i1, enabledColor);
            }
        }

        if (k != j) {
            int l1 = 4 + flipped.getStringWidth(s.substring(0, k));
            this.downloader(k1, i1 - 1, l1 - 1, i1 + 1 + flipped.FONT_HEIGHT);
        }

    }

    private void downloader(int p_146188_1_, int p_146188_2_, int p_146188_3_, int p_146188_4_) {
        int i1;
        if (p_146188_1_ < p_146188_3_) {
            i1 = p_146188_1_;
            p_146188_1_ = p_146188_3_;
            p_146188_3_ = i1;
        }

        if (p_146188_2_ < p_146188_4_) {
            i1 = p_146188_2_;
            p_146188_2_ = p_146188_4_;
            p_146188_4_ = i1;
        }

        if (p_146188_3_ > super.failed + super.sizeY) {
            p_146188_3_ = super.failed + super.sizeY;
        }

        if (p_146188_1_ > super.failed + super.sizeY) {
            p_146188_1_ = super.failed + super.sizeY;
        }

        Tessellator tessellator = Tessellator.instance;
        GL11.glColor4f(0.0F, 0.0F, 255.0F, 255.0F);
        GL11.glDisable(3553);
        GL11.glEnable(3058);
        GL11.glLogicOp(5387);
        tessellator.startDrawingQuads();
        tessellator.addVertex((double) p_146188_1_, (double) p_146188_4_, 0.0D);
        tessellator.addVertex((double) p_146188_3_, (double) p_146188_4_, 0.0D);
        tessellator.addVertex((double) p_146188_3_, (double) p_146188_2_, 0.0D);
        tessellator.addVertex((double) p_146188_1_, (double) p_146188_2_, 0.0D);
        tessellator.draw();
        GL11.glDisable(3058);
        GL11.glEnable(3553);
    }

    static {
        flipped = Minecraft.getMinecraft().fontRenderer;
    }
}
