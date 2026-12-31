
package dev.redline.client.render;

import dev.redline.client.config.RedlineConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

public final class HudOverlay {
    private HudOverlay() {}

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null ||
                client.options.hudHidden) return;

        if (RedlineConfig.enabled("dynamic_island")) {
            renderIsland(client, context);
        }

        if (RedlineConfig.enabled("block_inspector")) {
            renderBlockInfo(client, context);
        }

        if (RedlineConfig.enabled("crosshair_overlay")) {
            renderCrosshair(client, context);
        }
    }

    private static void renderIsland(
            MinecraftClient client, DrawContext context) {

        int width = 168;
        int left = (client.getWindow().getScaledWidth() - width) / 2;

        context.fill(left, 8, left + width, 34, 0xE91A1A26);
        context.fill(left, 8, left + width, 10, 0xFF9B72FF);

        String name = client.player.getName().getString();
        int fps = client.getCurrentFps();

        String ping = "--";

        if (client.getNetworkHandler() != null) {
            PlayerListEntry entry =
                    client.getNetworkHandler().getPlayerListEntry(
                            client.player.getUuid());

            if (entry != null) {
                ping = entry.getLatency() + " ms";
            }
        }

        String line = name + "  |  " + fps + " FPS  |  " + ping;

        int textWidth = client.textRenderer.getWidth(line);

        context.drawTextWithShadow(
                client.textRenderer,
                line,
                left + Math.max(6, (width - textWidth) / 2),
                18,
                0xFFF5F1FF
        );
    }

    private static void renderBlockInfo(
            MinecraftClient client, DrawContext context) {

        HitResult hit = client.crosshairTarget;

        if (hit == null ||
                hit.getType() != HitResult.Type.BLOCK ||
                !(hit instanceof BlockHitResult blockHit)) {
            return;
        }

        var state = client.world.getBlockState(blockHit.getBlockPos());

        String name = state.getBlock().getName().getString();

        String distance = String.format(
                java.util.Locale.ROOT,
                "%.1f m",
                client.player.getEyePos().distanceTo(hit.getPos())
        );

        String label = name + "  •  " + distance;

        int width = client.textRenderer.getWidth(label) + 18;
        int x = (client.getWindow().getScaledWidth() - width) / 2;
        int y = client.getWindow().getScaledHeight() / 2 + 24;

        context.fill(x, y, x + width, y + 20, 0xD91A1A26);

        context.drawTextWithShadow(
                client.textRenderer,
                label,
                x + 9,
                y + 6,
                0xFFEDE8FF
        );
    }

    private static void renderCrosshair(
            MinecraftClient client, DrawContext context) {

        int cx = client.getWindow().getScaledWidth() / 2;
        int cy = client.getWindow().getScaledHeight() / 2;

        int size = (int) RedlineConfig.value("crosshair_size", 5);
        int gap = (int) RedlineConfig.value("crosshair_gap", 3);

        int color =
                (int) RedlineConfig.value("crosshair_color", 0xFFB36B)
                        | 0xFF000000;

        context.fill(cx - size, cy - 1, cx - gap, cy + 1, color);
        context.fill(cx + gap, cy - 1, cx + size, cy + 1, color);
        context.fill(cx - 1, cy - size, cx + 1, cy - gap, color);
        context.fill(cx - 1, cy + gap, cx + 1, cy + size, color);
    }
}
