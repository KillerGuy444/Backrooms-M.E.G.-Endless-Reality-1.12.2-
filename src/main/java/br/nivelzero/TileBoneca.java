package br.nivelzero;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.SoundCategory;

public class TileBoneca extends TileEntity implements ITickable {
    private int recarga;
    private int companhia;

    @Override
    public void update() {
        if (world.isRemote) return;
        if (recarga > 0) recarga--;
        if (world.getTotalWorldTime() % 10 != 0) return;
        EntityPlayer p = world.getClosestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, false);
        if (p == null) {
            companhia = 0;
            return;
        }
        if (recarga == 0) {
            world.playSound(null, pos, Registro.SUSSURRO, SoundCategory.BLOCKS, 0.35F, 0.9F + world.rand.nextFloat() * 0.2F);
            recarga = 400;
        }
        companhia += 10;
        PotionEffect nausea = p.getActivePotionEffect(MobEffects.NAUSEA);
        if (companhia == 200 && nausea != null) {
            int resto = nausea.getDuration() / 2;
            p.removePotionEffect(MobEffects.NAUSEA);
            p.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, resto));
        }
    }
}
