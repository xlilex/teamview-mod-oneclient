package com.example.teamview;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class TeamRenderer {
    private final Minecraft mc = Minecraft.getMinecraft();

    private static String healthColor(float hp, float max) {
        float r = hp / max;
        return r > 0.66f ? "\u00a7a" : r > 0.33f ? "\u00a7e" : "\u00a7c";
    }

    private static int healthRgb(float hp, float max) {
        float r = hp / max;
        return r > 0.66f ? 0xFF55FF55 : r > 0.33f ? 0xFFFFFF55 : 0xFFFF5555;
    }

    private List<EntityPlayer> teammates() {
        List<EntityPlayer> out = new ArrayList<EntityPlayer>();
        for (EntityPlayer p : mc.theWorld.playerEntities)
            if (!p.isInvisible() && TeamManager.isTeammate(mc.thePlayer, p)) out.add(p);
        return out;
    }

    private void triangle(float x1, float y1, float x2, float y2, float x3, float y3, int rgb, int alpha) {
        float r = ((rgb >> 16) & 255) / 255f, g = ((rgb >> 8) & 255) / 255f, b = (rgb & 255) / 255f;
        float a = alpha / 255f;
        Tessellator t = Tessellator.getInstance();
        WorldRenderer wr = t.getWorldRenderer();
        wr.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_COLOR);
        wr.pos(x1, y1, 0).color(r, g, b, a).endVertex();
        wr.pos(x2, y2, 0).color(r, g, b, a).endVertex();
        wr.pos(x3, y3, 0).color(r, g, b, a).endVertex();
        t.draw();
    }

    /** Nametag + arrow, rendered through walls. */
    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent e) {
        if (!TeamConfig.showTags || mc.theWorld == null || mc.thePlayer == null) return;
        RenderManager rm = mc.getRenderManager();
        FontRenderer fr = mc.fontRendererObj;

        for (EntityPlayer p : teammates()) {
            double x = p.lastTickPosX + (p.posX - p.lastTickPosX) * e.partialTicks - rm.viewerPosX;
            double y = p.lastTickPosY + (p.posY - p.lastTickPosY) * e.partialTicks - rm.viewerPosY;
            double z = p.lastTickPosZ + (p.posZ - p.lastTickPosZ) * e.partialTicks - rm.viewerPosZ;
            double dist = Math.sqrt(x * x + y * y + z * z);

            float hp = p.getHealth(), max = p.getMaxHealth();
            String line = "\u00a7f" + p.getName() + " " + healthColor(hp, max) + (int) Math.ceil(hp)
                    + " \u00a77[" + (int) dist + "m]";
            int teamRgb = TeamConfig.arrowRgb(TeamManager.rgb(p));
            float as = TeamConfig.arrowSize;

            float scale = 0.016666668F * 1.6F * (float) Math.max(1.0, dist / 8.0);

            GlStateManager.pushMatrix();
            GlStateManager.translate((float) x, (float) (y + p.height + 0.75), (float) z);
            GlStateManager.rotate(-rm.playerViewY, 0f, 1f, 0f);
            GlStateManager.rotate(rm.playerViewX, 1f, 0f, 0f);
            GlStateManager.scale(-scale, -scale, scale);
            GlStateManager.disableLighting();
            GlStateManager.disableDepth();
            GlStateManager.disableCull();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);

            // --- nametag ---
            int w = fr.getStringWidth(line) / 2;
            Gui.drawRect(-w - 2, -2, w + 2, 10, 0x80000000);
            fr.drawString(line, -w, 0, 0xFFFFFFFF);

            int barW = Math.max(w, 20);
            float frac = Math.min(1f, Math.max(0f, hp / max));
            Gui.drawRect(-barW, 12, barW, 15, 0xA0000000);
            Gui.drawRect(-barW, 12, (int) (-barW + 2 * barW * frac), 15, healthRgb(hp, max));

            // --- arrow above the nametag (points down at the player) ---
            if (TeamConfig.arrowEnabled) {
                GlStateManager.disableTexture2D();
                triangle(-8 * as, -17 * as - 0, 8 * as, -17 * as, 0, -3, 0x000000, 200);   // outline
                triangle(-6 * as, -15 * as + 0, 6 * as, -15 * as, 0, -5, teamRgb, 255);     // fill
                GlStateManager.enableTexture2D();
            }

            GlStateManager.enableCull();
            GlStateManager.enableDepth();
            GlStateManager.disableBlend();
            GlStateManager.enableLighting();
            GlStateManager.color(1f, 1f, 1f, 1f);
            GlStateManager.popMatrix();
        }
    }

    /** HUD list of teammates. */
    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post e) {
        if (e.type != RenderGameOverlayEvent.ElementType.ALL) return;
        if (!TeamConfig.showHud || mc.theWorld == null || mc.thePlayer == null) return;

        List<EntityPlayer> near = teammates();
        List<String> shown = new ArrayList<String>();
        for (EntityPlayer p : near) shown.add(p.getName().toLowerCase());
        List<String> far = new ArrayList<String>();
        for (String n : TeamManager.members()) if (!shown.contains(n)) far.add(n);
        if (near.isEmpty() && far.isEmpty()) return;

        FontRenderer fr = mc.fontRendererObj;
        int x = 4, y = 40;
        fr.drawStringWithShadow("\u00a7b\u00a7lTeam", x, y, 0xFFFFFF);
        y += 11;

        for (EntityPlayer p : near) {
            float hp = p.getHealth(), max = p.getMaxHealth();
            String text = "\u00a7f" + p.getName() + " " + healthColor(hp, max) + (int) Math.ceil(hp)
                    + "\u00a7c\u2764 \u00a77" + (int) mc.thePlayer.getDistanceToEntity(p) + "m";
            Gui.drawRect(x - 2, y + 1, x, y + 8, 0xFF000000 | TeamManager.rgb(p));
            fr.drawStringWithShadow(text, x + 2, y, 0xFFFFFF);
            y += 10;
        }
        for (String n : far) {
            fr.drawStringWithShadow("\u00a77" + n + " \u00a78(out of range)", x + 2, y, 0xFFFFFF);
            y += 10;
        }
    }
}
