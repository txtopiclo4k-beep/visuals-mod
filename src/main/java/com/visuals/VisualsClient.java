package com.visuals;

import com.visuals.config.ConfigManager;
import com.visuals.gui.ClickGuiScreen;
import com.visuals.hud.HudRenderer;
import com.visuals.module.Module;
import com.visuals.module.ModuleManager;
import com.visuals.modules.Notifications;
import com.visuals.render.WorldEffects;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class VisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "visuals";
    public static final Logger LOGGER = LoggerFactory.getLogger("Visuals");

    public static KeyBinding menuKey, zoomKey, freelookKey;

    /** Last entity the player attacked + when. Used by TargetHUD and TargetCircle. */
    public static LivingEntity target;
    public static long targetTime;

    // session stats
    public static long sessionStart = System.currentTimeMillis();
    public static int kills, hits, deaths;
    private static float lastTargetHp = -1;
    private static LivingEntity hpOf;
    private static boolean killCounted, wasDead;

    private static final Map<Module, Boolean> keyState = new HashMap<>();

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        ConfigManager.load();
        Notifications.suppress = false;

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visuals.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.visuals"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visuals.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.visuals"));
        freelookKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visuals.freelook", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, "category.visuals"));

        ClientTickEvents.END_CLIENT_TICK.register(VisualsClient::tick);

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient && player == MinecraftClient.getInstance().player) {
                if (entity instanceof LivingEntity living) {
                    if (living != target) killCounted = false;
                    target = living;
                    targetTime = System.currentTimeMillis();
                }
                hits++;
                ModuleManager.hitParticles.onHit(entity);
                if (ModuleManager.hitMarker.isEnabled()) ModuleManager.hitMarker.onHit();
                if (ModuleManager.hitSound.isEnabled()) ModuleManager.hitSound.play();
            }
            return ActionResult.PASS;
        });

        HudElementRegistry.attachElementAfter(VanillaHudElements.CHAT, Identifier.of(MOD_ID, "hud"), HudRenderer::render);

        WorldRenderEvents.AFTER_ENTITIES.register(WorldEffects::render);
        WorldRenderEvents.LAST.register(WorldEffects::capture);
        WorldRenderEvents.BLOCK_OUTLINE.register(WorldEffects::blockOutline);

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            sessionStart = System.currentTimeMillis();
            kills = hits = deaths = 0;
        });

        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof GameMenuScreen && ModuleManager.clickGui.pauseButton.on()) {
                Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("Visuals"),
                        b -> client.setScreen(new ClickGuiScreen())).dimensions(6, 6, 64, 20).build());
            }
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> ConfigManager.save());
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            String r = "";
            try { r = com.mojang.blaze3d.systems.RenderSystem.getDevice().getRenderer(); } catch (Throwable ignored) {}
            com.visuals.modules.RenderFix.phoneRenderer = com.visuals.modules.RenderFix.detect(r);
            com.visuals.modules.RenderFix rf = ModuleManager.renderFix;
            if (com.visuals.modules.RenderFix.phoneRenderer && !rf.autoDone.on()) {
                rf.setEnabled(true);
                rf.autoDone.set(true);
                ConfigManager.save();
            }
            System.out.println("[Visuals] GL renderer: " + r + " phone=" + com.visuals.modules.RenderFix.phoneRenderer);
        });
        LOGGER.info("Visuals loaded. Press Right Shift to open the menu.");
    }

    private static void tick(MinecraftClient client) {
        while (menuKey.wasPressed()) {
            if (client.currentScreen == null) client.setScreen(new ClickGuiScreen());
        }
        ModuleManager.zoom.held = zoomKey.isPressed() && client.currentScreen == null;
        if (!ModuleManager.zoom.held) ModuleManager.zoom.scrollMul = 1;
        ModuleManager.freelook.update(freelookKey.isPressed() && client.currentScreen == null);

        // per-module keybinds
        long handle = client.getWindow().getHandle();
        for (Module m : ModuleManager.all()) {
            if (m.getKey() < 0) continue;
            boolean down = client.currentScreen == null && InputUtil.isKeyPressed(handle, m.getKey());
            Boolean was = keyState.put(m, down);
            if (down && (was == null || !was) && m.isToggleable()) m.toggle();
        }

        for (Module m : ModuleManager.all()) if (m.isEnabled()) m.onTick();
        if (client.player == null) return;

        // combat tracking for damage numbers / kill effect / stats
        if (target != null) {
            float hp = target.getHealth();
            if (hpOf != target) { hpOf = target; lastTargetHp = hp; }
            if (lastTargetHp >= 0 && Math.abs(hp - lastTargetHp) > 0.01f && ModuleManager.damageNumbers.isEnabled()) {
                ModuleManager.damageNumbers.spawn(target, lastTargetHp - hp);
            }
            lastTargetHp = hp;
            if ((hp <= 0 || target.isDead()) && !killCounted && System.currentTimeMillis() - targetTime < 3000) {
                killCounted = true;
                kills++;
                if (ModuleManager.killEffect.isEnabled()) ModuleManager.killEffect.onKill(target);
            }
        }
        boolean dead = client.player.isDead();
        if (dead && !wasDead) deaths++;
        wasDead = dead;

        if (target != null && (target.isRemoved() || !target.isAlive()
                || System.currentTimeMillis() - targetTime > 15000)) {
            target = null;
        }
    }
}
