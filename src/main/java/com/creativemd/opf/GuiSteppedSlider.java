package com.creativemd.opf;

public class GuiSteppedSlider extends GuiAnalogeSlider {

    public GuiSteppedSlider(String name, int x, int y, int width, int height, int value, float min, float max) {
        super(name, x, y, width, height, (float) value, min, max);
    }

    public void texture(int posX, int posY, int button) {
        super.texture(posX, posY, button);
        super.downloader = (float) ((int) super.downloader);
    }

    public void downloader(float value) {
        super.downloader((float) ((int) value));
    }
}
