package com.visuals.module;

public enum Category {
    RENDER("Render", "\u2726"),
    HUD("HUD", "\u25A3"),
    WORLD("World", "\u2600"),
    HAND("Hand", "\u270B"),
    CLIENT("Client", "\u2699");

    public final String title;
    public final String icon;

    Category(String title, String icon) {
        this.title = title;
        this.icon = icon;
    }
}
