package com.example.teamview;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.Team;

public class TeamManager {
    private static final Set<String> team = new LinkedHashSet<String>();
    /** Master switch for all automatic detection. */
    public static boolean autoDetect = true;

    private static final int[] COLORS = {
        0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
        0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF
    };

    private static File file() {
        return new File(Minecraft.getMinecraft().mcDataDir, "config/teamview.txt");
    }

    // ---------- manual list ----------
    public static boolean isManual(String name) { return team.contains(name.toLowerCase()); }
    public static boolean add(String name) { boolean r = team.add(name.toLowerCase()); save(); return r; }
    public static boolean remove(String name) { boolean r = team.remove(name.toLowerCase()); save(); return r; }
    public static void clear() { team.clear(); save(); }
    public static List<String> members() { return new ArrayList<String>(team); }

    // ---------- armor color ----------
    /** RGB of the first dyed leather armor piece (chest, helmet, legs, boots), or -1. */
    public static int armorColor(EntityPlayer p) {
        int[] order = {2, 3, 1, 0}; // getCurrentArmor: 0 boots, 1 legs, 2 chest, 3 helmet
        for (int slot : order) {
            ItemStack st = p.getCurrentArmor(slot);
            if (st != null && st.getItem() instanceof ItemArmor) {
                ItemArmor ia = (ItemArmor) st.getItem();
                if (ia.getArmorMaterial() == ItemArmor.ArmorMaterial.LEATHER && ia.hasColor(st))
                    return ia.getColor(st) & 0xFFFFFF;
            }
        }
        return -1;
    }

    private static boolean colorsMatch(int a, int b, int tol) {
        return Math.abs(((a >> 16) & 255) - ((b >> 16) & 255)) <= tol
            && Math.abs(((a >> 8) & 255) - ((b >> 8) & 255)) <= tol
            && Math.abs((a & 255) - (b & 255)) <= tol;
    }

    // ---------- name color ----------
    public static int colorIndex(EntityPlayer p) {
        String f = p.getDisplayName().getFormattedText();
        for (int i = 0; i < f.length() - 1; i++) {
            if (f.charAt(i) == '\u00a7') {
                int idx = "0123456789abcdef".indexOf(Character.toLowerCase(f.charAt(i + 1)));
                if (idx >= 0) return idx;
            }
        }
        return -1;
    }

    private static boolean isTeamColor(int idx) { return idx >= 0 && idx != 15 && idx != 7 && idx != 8; }

    // ---------- detection ----------
    public static boolean isTeammate(EntityPlayer self, EntityPlayer p) {
        if (p == self) return false;
        if (isManual(p.getName())) return true;
        if (!autoDetect) return false;

        if (TeamConfig.detectArmor) {
            int mine = armorColor(self);
            if (mine >= 0) {
                int theirs = armorColor(p);
                if (theirs >= 0 && colorsMatch(mine, theirs, TeamConfig.armorTolerance)) return true;
            }
        }
        if (TeamConfig.detectScoreboard) {
            Team a = self.getTeam(), b = p.getTeam();
            if (a != null && b != null && a.isSameTeam(b)) return true;
        }
        if (TeamConfig.detectNameColor) {
            int c = colorIndex(self);
            if (isTeamColor(c) && colorIndex(p) == c) return true;
        }
        return false;
    }

    /** Color used for the HUD marker and (when arrowColor=auto) the arrow. */
    public static int rgb(EntityPlayer p) {
        if (TeamConfig.detectArmor) {
            int ac = armorColor(p);
            if (ac >= 0) return ac;
        }
        int idx = colorIndex(p);
        return isTeamColor(idx) ? COLORS[idx] : 0x55FFFF;
    }

    // ---------- persistence ----------
    public static void load() {
        try {
            File f = file();
            if (f.exists())
                for (String line : Files.readAllLines(f.toPath(), StandardCharsets.UTF_8))
                    if (!line.trim().isEmpty()) team.add(line.trim().toLowerCase());
        } catch (Exception ignored) {}
    }

    private static void save() {
        try {
            File f = file();
            f.getParentFile().mkdirs();
            Files.write(f.toPath(), team, StandardCharsets.UTF_8);
        } catch (Exception ignored) {}
    }
}
