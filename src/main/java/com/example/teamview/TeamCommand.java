package com.example.teamview;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;

public class TeamCommand extends CommandBase {
    @Override public String getCommandName() { return "teamview"; }
    @Override public List<String> getCommandAliases() { return Arrays.asList("tv"); }
    @Override public String getCommandUsage(ICommandSender s) {
        return "/tv <add|remove|list|clear|auto|tags|hud|reload> [player]";
    }
    @Override public int getRequiredPermissionLevel() { return 0; }
    @Override public boolean canCommandSenderUseCommand(ICommandSender s) { return true; }

    private void msg(ICommandSender s, String text) {
        s.addChatMessage(new ChatComponentText("\u00a7b[TeamView] \u00a7f" + text));
    }

    @Override
    public void processCommand(ICommandSender s, String[] a) {
        if (a.length == 0) { msg(s, getCommandUsage(s)); return; }
        String sub = a[0].toLowerCase();
        if (sub.equals("add") && a.length > 1) {
            msg(s, TeamManager.add(a[1]) ? "Added \u00a7a" + a[1] : a[1] + " is already on your team.");
        } else if (sub.equals("remove") && a.length > 1) {
            msg(s, TeamManager.remove(a[1]) ? "Removed \u00a7c" + a[1] : a[1] + " isn't on your team.");
        } else if (sub.equals("list")) {
            List<String> m = TeamManager.members();
            msg(s, m.isEmpty() ? "Your team is empty." : "Team: \u00a7a" + String.join("\u00a7f, \u00a7a", m));
        } else if (sub.equals("clear")) {
            TeamManager.clear();
            msg(s, "Team cleared.");
        } else if (sub.equals("reload")) {
            TeamConfig.reload();
            msg(s, "Config reloaded.");
        } else if (sub.equals("auto")) {
            TeamManager.autoDetect = !TeamManager.autoDetect;
            msg(s, "Auto-detect " + (TeamManager.autoDetect ? "\u00a7aon" : "\u00a7coff"));
        } else if (sub.equals("tags")) {
            TeamConfig.showTags = !TeamConfig.showTags;
            msg(s, "Nametags " + (TeamConfig.showTags ? "\u00a7aon" : "\u00a7coff"));
        } else if (sub.equals("hud")) {
            TeamConfig.showHud = !TeamConfig.showHud;
            msg(s, "HUD " + (TeamConfig.showHud ? "\u00a7aon" : "\u00a7coff"));
        } else {
            msg(s, getCommandUsage(s));
        }
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender s, String[] a, BlockPos pos) {
        if (a.length == 1) return getListOfStringsMatchingLastWord(a, "add", "remove", "list", "clear", "auto", "tags", "hud", "reload");
        if (a.length == 2 && (a[0].equalsIgnoreCase("add") || a[0].equalsIgnoreCase("remove"))) {
            List<String> names = new ArrayList<String>();
            if (a[0].equalsIgnoreCase("add")) {
                for (EntityPlayer p : Minecraft.getMinecraft().theWorld.playerEntities) names.add(p.getName());
            } else names.addAll(TeamManager.members());
            return getListOfStringsMatchingLastWord(a, names);
        }
        return null;
    }
}
