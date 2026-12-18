package com.olayacol.darkclient.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.olayacol.darkclient.module.ModuleManager;
import com.olayacol.darkclient.module.ModuleManager.ModuleEntry;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class ClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir().resolve("darkclient.json");

    public static class SavedModule {
        public boolean enabled;
        public int x;
        public int y;
        public float scale = 1.0f;
        public boolean background = true;
    }

    public Map<String, SavedModule> modules = new LinkedHashMap<>();

    public static void load(ModuleManager manager) {
        if (!Files.exists(CONFIG_PATH)) {
            save(manager);
            return;
        }
        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            ClientConfig cfg = GSON.fromJson(reader, ClientConfig.class);
            if (cfg == null || cfg.modules == null) return;
            for (ModuleEntry entry : manager.all()) {
                SavedModule saved = cfg.modules.get(entry.id);
                if (saved != null) {
                    entry.enabled = saved.enabled;
                    entry.hudX = saved.x;
                    entry.hudY = saved.y;
                    entry.scale = saved.scale > 0 ? saved.scale : 1.0f;
                    entry.background = saved.background;
                }
            }
        } catch (IOException ignored) {
        }
    }

    public static void save(ModuleManager manager) {
        ClientConfig cfg = new ClientConfig();
        for (ModuleEntry entry : manager.all()) {
            SavedModule saved = new SavedModule();
            saved.enabled = entry.enabled;
            saved.x = entry.hudX;
            saved.y = entry.hudY;
            saved.scale = entry.scale;
            saved.background = entry.background;
            cfg.modules.put(entry.id, saved);
        }
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(cfg, writer);
            }
        } catch (IOException ignored) {
        }
    }
}
