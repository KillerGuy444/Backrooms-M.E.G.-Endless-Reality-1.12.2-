package br.nivelzero;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Musica baixa em loop, so no Nivel 0. Volume pelo controle "Ambiente". */
@SideOnly(Side.CLIENT)
public class MusicaNivelZero extends MovingSound {
    private static final float MEDIO = 0.65F;
    private static final float BAIXO = 0.2F;
    private int ticks;

    public MusicaNivelZero() {
        super(Registro.MUSICA, SoundCategory.AMBIENT);
        repeat = true;
        repeatDelay = 0;
        volume = MEDIO;
        attenuationType = ISound.AttenuationType.NONE;
    }

    @Override
    public void update() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.player.dimension != NivelZero.DIM) donePlaying = true;
        ticks++;
        // de 0:14 em diante baixa ao longo de 2 segundos e fica baixa nas repeticoes
        if (ticks > 280) volume = Math.max(BAIXO, MEDIO - (ticks - 280) * (MEDIO - BAIXO) / 40F);
    }
}
