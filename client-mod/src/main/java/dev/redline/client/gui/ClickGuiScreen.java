package dev.redline.client.gui;

import dev.redline.client.module.ModuleRegistry;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public final class ClickGuiScreen extends Screen {
    private static final int PANEL_WIDTH = 330;
    private static final int ROW_HEIGHT = 32;
    private final List<ButtonWidget> moduleButtons = new ArrayList<>();
    private String category = "VISUALS";

    public ClickGuiScreen() {
        super(Text.literal("REDLINE CLIENT"));
    }

    @Override
    protected void init() {
        rebuild();
    }

    private void rebuild() {
        clearChildren();
        moduleButtons.clear();

        int panelX = (width - PANEL_WIDTH) / 2;
        int top = Math.max(28, (height - 360) / 2);
        int tabsY = top + 42;

        addDrawableChild(ButtonWidget.builder(Text.literal("VISUALS"), b -> {
            category = "VISUALS";
            rebuild();
        }).dimensions(panelX, tabsY, 104, 24).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("HUD"), b -> {
            category = "HUD";
            rebuild();
        }).dimensions(panelX + 112, tabsY, 96, 24).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("UTILITIES"), b -> {
            category = "UTILITIES";
            rebuild();
        }).dimensions(panelX + 216, tabsY, 114, 24).build());

        int y = tabsY + 34;
        for (ModuleRegistry.ModuleInfo module : ModuleRegistry.all()) {
            if (!module.category().equals(category)) continue;
            final String id = module.id();

            String state = module.implemented()
                    ? (dev.redline.client.config.RedlineConfig.enabled(id) ? "ON" : "OFF")
                    : "SOON";
            ButtonWidget button = ButtonWidget.builder(
                    Text.literal(module.name() + "  [" + state + "]"),
                    b -> {
                        if (module.implemented()) {
                            ModuleRegistry.setEnabled(id, !dev.redline.client.config.RedlineConfig.enabled(id));
                            rebuild();
                        }
                    }
            ).dimensions(panelX + 8, y, PANEL_WIDTH - 16, 25).build();
            addDrawableChild(button);
            moduleButtons.add(button);
            y += ROW_HEIGHT;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int panelX = (width - PANEL_WIDTH) / 2;
        int top = Math.max(28, (height - 360) / 2);
        context.fill(panelX - 10, top - 8, panelX + PANEL_WIDTH + 10, Math.min(height - 12, top + 352), 0xE8171925);
        context.fill(panelX - 10, top - 8, panelX + PANEL_WIDTH + 10, top - 5, 0xFF9B72FF);
        context.drawTextWithShadow(textRenderer, "REDLINE CLIENT", panelX + 8, top + 1, 0xFFF4F0FF);
        context.drawTextWithShadow(textRenderer, "Material 3 Glass  •  Right Shift", panelX + 8, top + 20, 0xFFB8B4C8);
        super.render(context, mouseX, mouseY, delta);
        context.drawTextWithShadow(textRenderer, "Настройки сохраняются автоматически", panelX + 8,
                Math.min(height - 22, top + 337), 0xFFB8B4C8);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
