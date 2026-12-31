package dev.redline.client.module;

import dev.redline.client.config.RedlineConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.ParticlesMode;

import java.util.List;

public final class ModuleRegistry {
    public record ModuleInfo(String id, String name, String category, String description, boolean implemented) {}

    private static final List<ModuleInfo> MODULES = List.of(
            new ModuleInfo("dynamic_island", "Dynamic Island", "HUD", "Ник, FPS и ping в верхней панели.", true),
            new ModuleInfo("block_inspector", "Block Inspector", "VISUALS", "Название блока и дистанция под прицелом.", true),
            new ModuleInfo("crosshair_overlay", "Crosshair Overlay", "VISUALS", "Дополнительный геометрический прицел.", true),
            new ModuleInfo("fps_saver", "FPS Saver", "UTILITIES", "Переключает частицы в режим Minimal.", true),
            new ModuleInfo("sky_pro", "SKY PRO", "VISUALS", "Кастомное небо и облака — в разработке.", false),
            new ModuleInfo("hand_editor", "Hand Editor", "VISUALS", "Редактор положения рук — в разработке.", false),
            new ModuleInfo("hand_animations", "Hand Animations", "VISUALS", "Кастомные анимации рук — в разработке.", false)
    );

    private static ParticlesMode previousParticles;
    private static boolean particlesCaptured;

    private ModuleRegistry() {}

    public static void initialize() {
        applyFpsSaver(RedlineConfig.enabled("fps_saver"));
    }

    public static List<ModuleInfo> all() {
        return MODULES;
    }

    public static void setEnabled(String id, boolean enabled) {
        ModuleInfo module = MODULES.stream().filter(m -> m.id().equals(id)).findFirst().orElse(null);
        if (module == null || !module.implemented()) return;
        RedlineConfig.setEnabled(id, enabled);
        if ("fps_saver".equals(id)) applyFpsSaver(enabled);
    }

    private static void applyFpsSaver(boolean enabled) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.options == null) return;

        try {
            if (enabled) {
                if (!particlesCaptured) {
                    previousParticles = client.options.getParticles().getValue();
                    particlesCaptured = true;
                }
                client.options.getParticles().setValue(ParticlesMode.MINIMAL);
            } else if (particlesCaptured) {
                client.options.getParticles().setValue(previousParticles);
                particlesCaptured = false;
            }
        } catch (RuntimeException exception) {
            System.err.println("[REDLINE] FPS Saver could not update particles: " + exception.getMessage());
        }
    }
}
