package com.visuals.mixin;

import com.visuals.module.ModuleManager;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Mixin(ChatHud.class)
public class ChatHudMixin {
    @ModifyVariable(method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
            at = @At("HEAD"), argsOnly = true)
    private Text visuals$timestamp(Text message) {
        var ct = ModuleManager.chatTimestamps;
        if (ct == null || !ct.isEnabled()) return message;
        String t = LocalTime.now().format(DateTimeFormatter.ofPattern(ct.seconds.on() ? "HH:mm:ss" : "HH:mm"));
        return Text.literal(t + " ").formatted(Formatting.DARK_GRAY).append(message);
    }
}
