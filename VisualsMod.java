package pl.visuals.mod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Kliencki mod "Visuals":
 *  - panel HUD z paskami HP pobliskich graczy,
 *  - rozblysk czasteczek gdy gracz dostanie obrazenia,
 *  - efekt czasteczek gdy pobliski gracz zginie,
 *  - gdy TY zabijesz gracza: animacja (rekin / piorun / czarna dziura / fajerwerk), klawisz K zmienia.
 */
public class VisualsMod implements ClientModInitializer {
    public static final String MOD_ID = "visuals";

    /** Zasieg (w blokach), w jakim gracze pojawiaja sie w panelu HUD. */
    public static final double HUD_RANGE = 32.0;
    /** Maksymalna liczba wierszy w panelu. */
    public static final int HUD_MAX_ROWS = 6;

    private static boolean hudEnabled = true;
    private static boolean effectsEnabled = true;
    /** Animacja zabojstwa: 0 losowa, 1 rekin, 2 piorun, 3 czarna dziura, 4 fajerwerk. */
    private static int animationMode = 1;

    @Override
    public void onInitializeClient() {
        PlayerWatcher watcher = new PlayerWatcher();
        HealthHud hud = new HealthHud(watcher);

        KeyBinding toggleHud = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visuals.toggle_hud", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, "category.visuals"));
        KeyBinding toggleEffects = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visuals.toggle_effects", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, "category.visuals"));

        KeyBinding cycleAnimation = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visuals.cycle_animation", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.visuals"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleHud.wasPressed()) {
                hudEnabled = !hudEnabled;
                if (client.player != null) {
                    client.player.sendMessage(Text.translatable(
                            hudEnabled ? "message.visuals.hud_on" : "message.visuals.hud_off"), true);
                }
            }
            while (toggleEffects.wasPressed()) {
                effectsEnabled = !effectsEnabled;
                if (client.player != null) {
                    client.player.sendMessage(Text.translatable(
                            effectsEnabled ? "message.visuals.fx_on" : "message.visuals.fx_off"), true);
                }
            }
            while (cycleAnimation.wasPressed()) {
                animationMode = (animationMode + 1) % AnimationPicker.MODES;
                if (client.player != null) {
                    client.player.sendMessage(Text.translatable("message.visuals.anim_" + animationMode), true);
                }
            }
            watcher.tick(client);
        });

        AttackEntityCallback.EVENT.register(watcher::onAttack);
        HudRenderCallback.EVENT.register(hud::render);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> watcher.clear());
    }

    public static boolean isHudEnabled() {
        return hudEnabled;
    }

    public static int animationMode() {
        return animationMode;
    }

    public static boolean areEffectsEnabled() {
        return effectsEnabled;
    }
}
