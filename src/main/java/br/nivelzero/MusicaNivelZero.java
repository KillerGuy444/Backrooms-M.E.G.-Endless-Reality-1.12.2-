package br.nivelzero;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Faixas em loop, so no Nivel 0. Volume pelo controle "Ambiente". */
@SideOnly(Side.CLIENT)
public class MusicaNivelZero extends MovingSound {
    public static final int AMBIENCIA = 0, TEMA = 1, ELEVADOR = 2;
    private static final double RAIO = 10.0;
    private final int faixa;
    private int ticks;
    private float perto;

    public MusicaNivelZero(SoundEvent som, int faixa) {
        super(som, SoundCategory.AMBIENT);
        this.faixa = faixa;
        repeat = true;
        repeatDelay = 0;
        volume = faixa == TEMA ? 1.0F : faixa == ELEVADOR ? 0.05F : 0.6F;
        attenuationType = ISound.AttenuationType.NONE;
    }

    public static boolean pertoDoElevador() {
        Minecraft mc = Minecraft.getMinecraft();
        return mc.player != null && mc.player.getDistanceSq(0.5, 65, 0.5) <= RAIO * RAIO;
    }

    @Override
    public void update() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.player.dimension != NivelZero.DIM) {
            donePlaying = true;
            return;
        }
        boolean junto = pertoDoElevador();
        if (faixa == ELEVADOR) {
            volume = junto ? Math.min(0.8F, volume + 0.02F) : volume - 0.02F;
            if (volume <= 0.02F) donePlaying = true;
        } else if (faixa == TEMA) {
            // alto ate 0:14, depois desce em 12 segundos e fica baixo nas repeticoes
            ticks++;
            float base = ticks <= 280 ? 1.0F : Math.max(0.18F, 1.0F - (ticks - 280) * (0.82F / 240F));
            // abre espaco para a musica do elevador (so se ela existir)
            boolean abafar = junto && Cliente.temFaixa("elevador");
            perto = Math.max(0F, Math.min(1F, perto + (abafar ? 0.04F : -0.04F)));
            volume = Math.max(0.01F, base * (1F - perto));
        }
    }
}
