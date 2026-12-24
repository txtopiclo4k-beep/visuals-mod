package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.*;

public class ChatTimestamps extends Module {
    public final BoolSetting seconds = add(new BoolSetting("Секунды", false));

    public ChatTimestamps() {
        super("ChatTimestamps", "Время перед каждым сообщением в чате.", Category.CLIENT);
    }
}
