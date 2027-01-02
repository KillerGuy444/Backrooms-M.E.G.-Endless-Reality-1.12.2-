package br.nivelzero;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Pensamentos do jogador ao chegar nas Backrooms. */
@Mod.EventBusSubscriber(modid = NivelZero.ID, value = Side.CLIENT)
public class Falas {
    private static final int DURACAO = 70;
    private static final int TOTAL = DURACAO * 4;
    private static final int ESPERA = 30;
    private static Integer dimensaoAnterior;
    private static int ticks = TOTAL;

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (e.phase != TickEvent.Phase.END) return;
        if (mc.world == null) {
            dimensaoAnterior = null;
            ticks = TOTAL;
            return;
        }
        if (mc.player == null || mc.isGamePaused()) return;
        int agora = mc.player.dimension;
        if (dimensaoAnterior != null && dimensaoAnterior != NivelZero.DIM && agora == NivelZero.DIM) ticks = -ESPERA;
        else if (agora != NivelZero.DIM) ticks = TOTAL;
        dimensaoAnterior = agora;
        if (ticks < TOTAL) ticks++;
    }

    @SubscribeEvent
    public static void desenhar(RenderGameOverlayEvent.Post e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL || mc.player == null || dimensaoAnterior == null
                || mc.player.dimension != NivelZero.DIM || ticks < 0 || ticks >= TOTAL) return;
        FontRenderer f = mc.fontRenderer;
        String s = I18n.format("backroomsmeg.fala." + (ticks / DURACAO + 1));
        int x = (e.getResolution().getScaledWidth() - f.getStringWidth(s)) / 2;
        // acima da hotbar e do nome do item selecionado
        int y = e.getResolution().getScaledHeight() - 84;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx != 0 || dy != 0) f.drawString(s, x + dx, y + dy, 0x000000);
            }
        }
        f.drawString(s, x, y, 0xFFFFFF);
    }
}
