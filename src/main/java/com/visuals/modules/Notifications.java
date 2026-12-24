package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.module.ModuleManager;
import com.visuals.setting.*;

import java.util.ArrayList;
import java.util.List;

public class Notifications extends Module {
    public final BoolSetting toggles = add(new BoolSetting("Вкл/выкл модулей", true));
    public final NumberSetting time = add(new NumberSetting("Время показа", 2.0, 0.8, 6.0, 0.2));

    public static final class Note {
        public final String title, text;
        public final int kind; // 0 info, 1 on, 2 off, 3 warning
        public final long born = System.currentTimeMillis();
        public float y = -1;
        Note(String title, String text, int kind) { this.title = title; this.text = text; this.kind = kind; }
    }

    public static final List<Note> NOTES = new ArrayList<>();
    public static boolean suppress = true;

    public Notifications() {
        super("Notifications", "Всплывающие уведомления в углу экрана.", Category.CLIENT);
        setEnabled(true);
    }

    @Override public boolean showInList() { return false; }

    public static void push(String title, String text, int kind) {
        Notifications n = ModuleManager.notifications;
        if (n == null || !n.isEnabled() || mc.player == null) return;
        NOTES.add(new Note(title, text, kind));
        while (NOTES.size() > 5) NOTES.remove(0);
    }

    public static void onToggle(Module m) {
        if (suppress || m instanceof Notifications || ModuleManager.notifications == null || !ModuleManager.notifications.toggles.on()) return;
        push(m.getName(), m.isEnabled() ? "Включён" : "Выключен", m.isEnabled() ? 1 : 2);
    }
}
