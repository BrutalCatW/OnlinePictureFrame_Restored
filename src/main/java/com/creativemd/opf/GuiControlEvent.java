package com.creativemd.opf;

public abstract class GuiControlEvent extends EventType {

    public GuiControl downloader;

    GuiControlEvent(GuiControl source) {
        this.downloader = source;
    }
}
