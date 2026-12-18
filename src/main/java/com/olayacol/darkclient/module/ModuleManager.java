package com.olayacol.darkclient.module;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ModuleManager {
    public enum Category { ALL, HUD, PVP, PERF, COSMETICS }

    public static class ModuleEntry {
        public final String id;
        public final String name;
        public final String description;
        public final Category category;
        public boolean enabled;
        public int hudX;
        public int hudY;
        public int width = 80;
        public int height = 18;
        public float scale = 1.0f;
        public boolean background = true;

        public ModuleEntry(String id, String name, String description, Category category,
                           boolean enabled, int x, int y, int width, int height) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.category = category;
            this.enabled = enabled;
            this.hudX = x;
            this.hudY = y;
            this.width = width;
            this.height = height;
        }
    }

    private final Map<String, ModuleEntry> modules = new LinkedHashMap<>();

    public ModuleManager() {
        register(new ModuleEntry("fps_display", "FpsDisplay", "Current frames per second", Category.HUD, true, 8, 8, 72, 16));
        register(new ModuleEntry("cps_display", "CpsDisplay", "LMB / RMB clicks per second", Category.HUD, true, 8, 28, 96, 16));
        register(new ModuleEntry("coords_display", "CoordsDisplay", "XYZ position & facing", Category.HUD, true, 8, 48, 138, 16));
        register(new ModuleEntry("ping_display", "PingDisplay", "Connection latency in ms", Category.HUD, true, 8, 68, 78, 16));
        register(new ModuleEntry("effect_timer", "EffectTimer", "Active effects & duration", Category.HUD, true, 8, 92, 118, 44));
        register(new ModuleEntry("armor_status", "ArmorStatus", "Vertical armor & durability", Category.HUD, true, 8, 146, 86, 72));
        register(new ModuleEntry("keystrokes", "Keystrokes", "WASD, space & CPS", Category.HUD, true, 8, 228, 68, 86));
        register(new ModuleEntry("totem_count", "TotemCount", "Totems in inventory", Category.PVP, true, 160, 8, 76, 18));
        register(new ModuleEntry("shield_monitor", "ShieldMonitor", "Shield cooldown status", Category.PVP, true, 242, 8, 96, 18));
    }

    private void register(ModuleEntry entry) {
        modules.put(entry.id, entry);
    }

    public List<ModuleEntry> all() {
        return List.copyOf(modules.values());
    }

    public ModuleEntry get(String id) {
        return modules.get(id);
    }
}
