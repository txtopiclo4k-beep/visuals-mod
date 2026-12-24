package com.visuals;

import com.visuals.config.ConfigManager;
import com.visuals.gui.ClickGuiScreen;
import com.visuals.hud.HudRenderer;
import com.visuals.module.Module;
import com.visuals.module.ModuleManager;
import com.visuals.render.WorldEffects;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "visuals";
    public static final Logger LOGGER = LoggerFactory.getLogger("Visuals");

    public static KeyBinding menuKey;

    /** Last entity the player attacked + when. Used by TargetHUD and TargetCircle. */
    public static LivingEntity target;
    public static long targetTime;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        ConfigManager.load();

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visuals.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.visuals"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ClickGuiScreen());
            }
            for (Module m : ModuleManager.all()) if (m.isEnabled()) m.onTick();
            if (target != null && (target.isRemoved() || !target.isAlive()
                    || System.currentTimeMillis() - targetTime > 15000)) {
                target = null;
            }
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient && player == MinecraftClient.getInstance().player) {
                if (entity instanceof LivingEntity living) {
                    target = living;
                    targetTime = System.currentTimeMillis();
                }
                ModuleManager.hitParticles.onHit(entity);
            }
            return ActionResult.PASS;
        });

        HudElementRegistry.attachElementAfter(VanillaHudElements.CHAT,
                Identifier.of(MOD_ID, "hud"), HudRenderer::render);

        WorldRenderEvents.AFTER_ENTITIES.register(WorldEffects::render);

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> ConfigManager.save());
        LOGGER.info("Visuals loaded. Press Right Shift to open the menu.");
    }
}
