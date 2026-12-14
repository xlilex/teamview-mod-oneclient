package com.example.teamview;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

/** Everything editable lives in config/teamview.cfg (reload in-game with /tv reload). */
public class TeamConfig {
    public static Configuration cfg;

    // arrow
    public static String arrowColor = "auto";
    public static float arrowSize = 1.0f;
    public static boolean arrowEnabled = true;

    // detection
    public static boolean detectArmor = true;
    public static int armorTolerance = 8;
    public static boolean detectScoreboard = true;
    public static boolean detectNameColor = true;

    // display
    public static boolean showTags = true;
    public static boolean showHud = true;

    public static void init(File file) {
        cfg = new Configuration(file);
        sync();
    }

    public static void reload() {
        cfg.load();
        sync();
    }

    private static void sync() {
        String a = "arrow", d = "detection", g = "display";
        arrowColor = cfg.getString("arrowColor", a, "auto",
                "Arrow color as hex RRGGBB (e.g. FF00FF). Use 'auto' to use the teammate's team/armor color.");
        arrowSize = cfg.getFloat("arrowSize", a, 1.0f, 0.3f, 3.0f, "Arrow scale multiplier.");
        arrowEnabled = cfg.getBoolean("arrowEnabled", a, true, "Draw the arrow above nametags.");

        detectArmor = cfg.getBoolean("detectByArmorColor", d, true,
                "Auto-add players wearing dyed leather armor with the same color as yours.");
        armorTolerance = cfg.getInt("armorColorTolerance", d, 8, 0, 255,
                "Max difference per RGB channel for two armor colors to count as a match (0 = exact).");
        detectScoreboard = cfg.getBoolean("detectByScoreboardTeam", d, true,
                "Auto-add players on the same scoreboard team as you.");
        detectNameColor = cfg.getBoolean("detectByNameColor", d, true,
                "Auto-add players whose name color matches yours (ignores white/gray).");

        showTags = cfg.getBoolean("showNametags", g, true, "Show nametag + health bar above teammates.");
        showHud = cfg.getBoolean("showHud", g, true, "Show the team list on screen.");

        if (cfg.hasChanged()) cfg.save();
    }

    /** Returns the configured arrow color, or the fallback when set to 'auto' / invalid. */
    public static int arrowRgb(int fallback) {
        String s = arrowColor.trim();
        if (s.equalsIgnoreCase("auto")) return fallback;
        if (s.startsWith("#")) s = s.substring(1);
        try {
            return Integer.parseInt(s, 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
