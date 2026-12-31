package dev.redline.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class RedlineConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("redline-client.json");
    private static final Map<String, Boolean> MODULES = new ConcurrentHashMap<>();
    private static final Map<String, Double> VALUES = new ConcurrentHashMap<>();

    private RedlineConfig() {}

    public static synchronized void load() {
        defaults();
        if (!Files.isRegularFile(FILE)) {
            save();
            return;
        }

        try {
            JsonObject root = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), JsonObject.class);
            if (root == null) return;

            if (root.has("modules") && root.get("modules").isJsonObject()) {
                JsonObject modules = root.getAsJsonObject("modules");
                for (String key : modules.keySet()) {
                    if (modules.get(key).isJsonPrimitive()) {
                        MODULES.put(key, modules.get(key).getAsBoolean());
                    }
                }
            }
            if (root.has("values") && root.get("values").isJsonObject()) {
                JsonObject values = root.getAsJsonObject("values");
                for (String key : values.keySet()) {
                    if (values.get(key).isJsonPrimitive()) {
                        VALUES.put(key, values.get(key).getAsDouble());
                    }
                }
            }
        } catch (Exception exception) {
            System.err.println("[REDLINE] Config load failed; defaults retained: " + exception.getMessage());
        }
    }

    private static void defaults() {
        MODULES.clear();
        VALUES.clear();
        MODULES.put("dynamic_island", true);
        MODULES.put("block_inspector", true);
        MODULES.put("crosshair_overlay", false);
        MODULES.put("fps_saver", false);
        MODULES.put("sky_pro", false);
        MODULES.put("hand_editor", false);
        MODULES.put("hand_animations", false);

        VALUES.put("crosshair_size", 5.0);
        VALUES.put("crosshair_gap", 3.0);
        VALUES.put("crosshair_color", (double) 0xFFB36B);
    }

    public static boolean enabled(String id) {
        return MODULES.getOrDefault(id, false);
    }

    public static synchronized void setEnabled(String id, boolean enabled) {
        MODULES.put(id, enabled);
        save();
    }

    public static double value(String id, double fallback) {
        return VALUES.getOrDefault(id, fallback);
    }

    public static synchronized void setValue(String id, double value) {
        VALUES.put(id, value);
        save();
    }

    public static synchronized void save() {
        try {
            Files.createDirectories(FILE.getParent());
            JsonObject root = new JsonObject();
            JsonObject modules = new JsonObject();
            MODULES.forEach(modules::addProperty);
            JsonObject values = new JsonObject();
            VALUES.forEach(values::addProperty);
            root.add("modules", modules);
            root.add("values", values);

            Path temp = FILE.resolveSibling(FILE.getFileName() + ".tmp");
            Files.writeString(temp, GSON.toJson(root), StandardCharsets.UTF_8);
            try {
                Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            System.err.println("[REDLINE] Config save failed: " + exception.getMessage());
        }
    }
}
