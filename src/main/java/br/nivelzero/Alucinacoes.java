package br.nivelzero;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Caixa da missao, cena do elevador, vultos e alucinacoes. Tudo so no cliente. */
@Mod.EventBusSubscriber(modid = NivelZero.ID, value = Side.CLIENT)
public class Alucinacoes {
    private static class Visao {
        final EntityMob figura;
        final int id;
        int vida;
        Visao(EntityMob f, int id, int vida) { this.figura = f; this.id = id; this.vida = vida; }
    }

    private static final List<Visao> VISOES = new ArrayList<>();
    private static int proximoId = -73100;
    private static int proximaVisao = 300;
    private static int proximoSom = 400;
    private static int cena;

    public static void iniciarCena() {
        Minecraft.getMinecraft().addScheduledTask(() -> cena = 70);
    }

    private static int nivel(Minecraft mc) {
        PotionEffect l = mc.player.getActivePotionEffect(Registro.LOUCURA);
        return l == null ? 0 : Math.min(8, l.getAmplifier() + 1);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (e.phase != TickEvent.Phase.END || mc.isGamePaused()) return;
        if (mc.player == null || mc.world == null || mc.player.dimension != NivelZero.DIM) {
            limpar(mc);
            cena = 0;
            return;
        }
        if (cena > 0) {
            cena--;
            double dx = 0.5 - mc.player.posX;
            double dz = 2.5 - mc.player.posZ;
            double dy = 66.4 - (mc.player.posY + mc.player.getEyeHeight());
            mc.player.rotationYaw = (float) (Math.atan2(dz, dx) * 180 / Math.PI) - 90F;
            mc.player.rotationPitch = (float) -(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180 / Math.PI);
        }
        int n = nivel(mc);
        Random r = mc.player.getRNG();
        for (Iterator<Visao> it = VISOES.iterator(); it.hasNext();) {
            Visao v = it.next();
            if (--v.vida <= 0 || v.figura.world != mc.world || mc.player.getDistanceSq(v.figura) < 25) {
                mc.world.removeEntityFromWorld(v.id);
                it.remove();
            }
        }
        // quanto mais loucura, mais visoes ao mesmo tempo e com mais frequencia
        if (--proximaVisao <= 0) {
            proximaVisao = Math.max(30, (500 + r.nextInt(500)) / (1 + n));
            if (VISOES.size() < 1 + n) criar(mc, r, n);
        }
        if (n > 0 && --proximoSom <= 0) {
            proximoSom = Math.max(60, (700 + r.nextInt(600)) / (1 + n));
            SoundEvent[] sons = {Registro.GUINCHO, Registro.GOSMA, Registro.SUSSURRO, Registro.PASSOS, Registro.ESTALO};
            mc.world.playSound(mc.player.posX + r.nextInt(9) - 4, mc.player.posY + 1, mc.player.posZ + r.nextInt(9) - 4,
                    sons[r.nextInt(sons.length)], SoundCategory.AMBIENT, 0.35F, 0.7F + r.nextFloat() * 0.5F, false);
        }
    }

    private static void criar(Minecraft mc, Random r, int n) {
        if (mc.player.posY < 63.5) return;
        double ang = (mc.player.rotationYaw + r.nextInt(141) - 70) * Math.PI / 180;
        double dist = 7 + r.nextInt(10);
        BlockPos b = new BlockPos(mc.player.posX - Math.sin(ang) * dist, mc.player.posY + 0.5, mc.player.posZ + Math.cos(ang) * dist);
        if (!mc.world.isAirBlock(b) || !mc.world.isAirBlock(b.up()) || mc.world.isAirBlock(b.down())) return;
        // sem loucura: so vultos. Com loucura: tambem copias falsas dos mobs
        int tipo = n == 0 ? 0 : r.nextInt(3);
        EntityMob f = tipo == 1 ? new EntidadeBacteria(mc.world) : tipo == 2 ? new EntidadeVermezinho(mc.world) : new EntidadeVulto(mc.world);
        float giro = (float) (Math.atan2(mc.player.posZ - b.getZ(), mc.player.posX - b.getX()) * 180 / Math.PI) - 90F;
        f.setPosition(b.getX() + 0.5, b.getY(), b.getZ() + 0.5);
        f.rotationYaw = f.rotationYawHead = f.renderYawOffset = giro;
        int id = proximoId--;
        if (proximoId < -73400) proximoId = -73100;
        mc.world.addEntityToWorld(id, f);
        VISOES.add(new Visao(f, id, 15 + r.nextInt(35)));
    }

    private static void limpar(Minecraft mc) {
        if (mc.world != null) {
            for (Visao v : VISOES) mc.world.removeEntityFromWorld(v.id);
        }
        VISOES.clear();
    }

    /** Retangulo de cantos arredondados. */
    private static void arredondado(int x1, int y1, int x2, int y2, int cor) {
        Gui.drawRect(x1 + 3, y1, x2 - 3, y1 + 1, cor);
        Gui.drawRect(x1 + 1, y1 + 1, x2 - 1, y1 + 3, cor);
        Gui.drawRect(x1, y1 + 3, x2, y2 - 3, cor);
        Gui.drawRect(x1 + 1, y2 - 3, x2 - 1, y2 - 1, cor);
        Gui.drawRect(x1 + 3, y2 - 1, x2 - 3, y2, cor);
    }

    @SubscribeEvent
    public static void desenhar(RenderGameOverlayEvent.Post e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL || mc.player == null) return;
        int w = e.getResolution().getScaledWidth();
        int h = e.getResolution().getScaledHeight();
        PotionEffect cego = mc.player.getActivePotionEffect(MobEffects.BLINDNESS);
        if (cego != null && cego.getAmplifier() >= 100) Gui.drawRect(0, 0, w, h, 0xF4000000);
        if (mc.player.dimension != NivelZero.DIM) return;
        if (cena > 0) {
            Gui.drawRect(0, 0, w, h / 8, 0xFF000000);
            Gui.drawRect(0, h - h / 8, w, h, 0xFF000000);
            String s = I18n.format("backroomsmeg.elevador.abriu");
            mc.fontRenderer.drawStringWithShadow(s, (w - mc.fontRenderer.getStringWidth(s)) / 2, h - h / 8 - 14, 0xFFFFFF);
            return;
        }
        if (mc.gameSettings.showDebugInfo) return;
        String titulo = I18n.format("backroomsmeg.missao.titulo");
        String texto = I18n.format("backroomsmeg.missao.texto", Math.min(Missao.bonecas(mc.player), Missao.META), Missao.META);
        int largura = Math.max(mc.fontRenderer.getStringWidth(titulo), mc.fontRenderer.getStringWidth(texto)) + 14;
        // desce se houver icones de efeitos no canto
        int y = mc.player.getActivePotionEffects().isEmpty() ? 5 : 54;
        int x = w - largura - 5;
        arredondado(x, y, x + largura, y + 29, 0xFF8A6D00);
        arredondado(x + 2, y + 2, x + largura - 2, y + 27, 0xFFD9B82E);
        mc.fontRenderer.drawStringWithShadow(titulo, x + 7, y + 5, 0xFFFFFF);
        mc.fontRenderer.drawStringWithShadow(texto, x + 7, y + 16, 0xFFFFFF);
    }
}
