package com.visuals.module;

public enum Category {
    RENDER("Визуал"),
    HUD("Экран"),
    WORLD("Мир"),
    HAND("Руки"),
    CLIENT("Клиент");

    public final String title;

    Category(String title) {
        this.title = title;
    }
}
