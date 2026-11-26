package pl.visuals.mod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Panel w lewym gornym rogu: glowa, nick, dystans i animowany pasek HP pobliskich graczy. */
public class HealthHud {
    private static final int PANEL_X = 6;
    private static final int PANEL_Y = 6;
    private static final int PANEL_WIDTH = 132;
    private static final int ROW_HEIGHT = 22;
    private static final int PADDING = 3;

    private final PlayerWatcher watcher;

    public HealthHud(PlayerWatcher watcher) {
        this.watcher = watcher;
    }

    public void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!VisualsMod.isHudEnabled() || client.world == null || client.player == null
                || client.options.hudHidden || client.getDebugHud().shouldShowDebugHud()) {
            return;
        }

        List<AbstractClientPlayerEntity> nearby = new ArrayList<>();
        for (AbstractClientPlayerEntity p : client.world.getPlayers()) {
            if (p == client.player || p.isSpectator()) {
                continue;
            }
            if (p.squaredDistanceTo(client.player) <= VisualsMod.HUD_RANGE * VisualsMod.HUD_RANGE) {
                nearby.add(p);
            }
        }
        if (nearby.isEmpty()) {
            return;
        }
        nearby.sort(Comparator.comparingDouble(p -> p.squaredDistanceTo(client.player)));
        if (nearby.size() > VisualsMod.HUD_MAX_ROWS) {
            nearby = nearby.subList(0, VisualsMod.HUD_MAX_ROWS);
        }

        TextRenderer font = client.textRenderer;
        int y = PANEL_Y;
        for (AbstractClientPlayerEntity p : nearby) {
            drawRow(ctx, font, client, p, PANEL_X, y);
            y += ROW_HEIGHT + 2;
        }
    }

    private void drawRow(DrawContext ctx, TextRenderer font, MinecraftClient client,
                         AbstractClientPlayerEntity p, int x, int y) {
        PlayerWatcher.Tracked t = watcher.get(p.getUuid());
        float max = Math.max(1.0f, p.getMaxHealth());
        float hp = p.getHealth();
        float shown = t != null ? t.displayHealth() : hp;
        float ghost = t != null ? t.ghostHealth() : hp;
        int flash = t != null ? t.flashTicks() : 0;

        // Tlo wiersza; przy obrazeniach czerwony rozblysk zanikajacy w czasie.
        int bgAlpha = 0x90;
        int bg = (bgAlpha << 24) | 0x101010;
        ctx.fill(x, y, x + PANEL_WIDTH, y + ROW_HEIGHT, bg);
        if (flash > 0) {
            int a = MathHelper.clamp(flash * 14, 0, 160);
            ctx.fill(x, y, x + PANEL_WIDTH, y + ROW_HEIGHT, (a << 24) | 0xFF2020);
        }

        // Glowa gracza.
        int face = ROW_HEIGHT - PADDING * 2;
        PlayerSkinDrawer.draw(ctx, p.getSkinTextures(), x + PADDING, y + PADDING, face);

        int textX = x + PADDING + face + 4;
        int barX = textX;
        int barRight = x + PANEL_WIDTH - PADDING;
        int barWidth = barRight - barX;
        int barY = y + ROW_HEIGHT - PADDING - 5;

        // Nick i dystans.
        String name = p.getName().getString();
        if (font.getWidth(name) > 46) {
            name = font.trimToWidth(name, 40) + "..";
        }
        ctx.drawTextWithShadow(font, name, textX, y + PADDING, 0xFFFFFFFF);

        String hpText = String.valueOf(Math.round(hp * 10.0f) / 10.0f);
        String dist = Math.round(Math.sqrt(p.squaredDistanceTo(client.player))) + "m";
        String right = hpText + " | " + dist;
        ctx.drawTextWithShadow(font, right, barRight - font.getWidth(right), y + PADDING, 0xFFAAAAAA);

        // Pasek HP: tlo, "duch" (ostatnio utracone), wlasciwy pasek.
        ctx.fill(barX - 1, barY - 1, barRight + 1, barY + 5, 0xFF000000);
        ctx.fill(barX, barY, barRight, barY + 4, 0xFF3A3A3A);

        int ghostPx = Math.round(barWidth * MathHelper.clamp(ghost / max, 0.0f, 1.0f));
        if (ghostPx > 0) {
            ctx.fill(barX, barY, barX + ghostPx, barY + 4, 0xFFE8E8E8);
        }
        float ratio = MathHelper.clamp(shown / max, 0.0f, 1.0f);
        int fillPx = Math.round(barWidth * ratio);
        if (fillPx > 0) {
            ctx.fill(barX, barY, barX + fillPx, barY + 4, healthColor(ratio));
        }
    }

    /** Plynne przejscie zielony -> zolty -> czerwony. */
    private static int healthColor(float ratio) {
        int green = 0x55FF55;
        int yellow = 0xFFDD33;
        int red = 0xFF4040;
        int rgb = ratio > 0.5f
                ? lerpColor((ratio - 0.5f) * 2.0f, yellow, green)
                : lerpColor(ratio * 2.0f, red, yellow);
        return 0xFF000000 | rgb;
    }

    private static int lerpColor(float t, int from, int to) {
        int r = (int) MathHelper.lerp(t, (from >> 16) & 0xFF, (to >> 16) & 0xFF);
        int g = (int) MathHelper.lerp(t, (from >> 8) & 0xFF, (to >> 8) & 0xFF);
        int b = (int) MathHelper.lerp(t, from & 0xFF, to & 0xFF);
        return (r << 16) | (g << 8) | b;
    }
}
