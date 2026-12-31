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
    private final boolean tema;
    private int ticks;

    public MusicaNivelZero(SoundEvent som, boolean tema) {
        super(som, SoundCategory.AMBIENT);
        this.tema = tema;
        repeat = true;
        repeatDelay = 0;
        volume = tema ? 0.65F : 0.6F;
        attenuationType = ISound.AttenuationType.NONE;
    }

    @Override
    public void update() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.player.dimension != NivelZero.DIM) donePlaying = true;
        // o tema baixa depois de 0:14 e continua baixo nas repeticoes
        if (tema && ++ticks > 280) volume = Math.max(0.2F, 0.65F - (ticks - 280) * 0.011F);
    }
}
