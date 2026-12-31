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
    public MusicaNivelZero() {
        super(Registro.MUSICA, SoundCategory.AMBIENT);
        repeat = true;
        repeatDelay = 0;
        volume = 0.65F;
        attenuationType = ISound.AttenuationType.NONE;
    }

    @Override
    public void update() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.player.dimension != NivelZero.DIM) donePlaying = true;
    }
}
