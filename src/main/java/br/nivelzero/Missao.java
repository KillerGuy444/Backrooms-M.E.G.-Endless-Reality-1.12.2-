package br.nivelzero;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentTranslation;

/** Level 0: juntar cinco Bonecas da Louise para poder usar o elevador. */
public class Missao {
    public static final int META = 5;

    public static int bonecas(EntityPlayer p) {
        Item boneca = Item.getItemFromBlock(Registro.BONECA);
        int total = 0;
        for (int i = 0; i < p.inventory.getSizeInventory(); i++) {
            ItemStack s = p.inventory.getStackInSlot(i);
            if (s.getItem() == boneca) total += s.getCount();
        }
        return total;
    }

    public static void tick(EntityPlayerMP p) {
        if (p.dimension != NivelZero.DIM) return;
        if (p.ticksExisted % 20 == 0) {
            int n = Math.min(bonecas(p), META);
            if (n != p.getEntityData().getInteger("nz_bonecas")) {
                p.getEntityData().setInteger("nz_bonecas", n);
                p.sendStatusMessage(new TextComponentTranslation("backroomsmeg.missao.progresso", n, META), true);
            }
        }
        // sem as cinco bonecas, o jogador e empurrado para fora da cabine
        boolean dentro = p.posX > -1.6 && p.posX < 2.6 && p.posZ > -1.6 && p.posZ < 2.9;
        if (dentro && !p.capabilities.isCreativeMode && !p.isSpectator() && bonecas(p) < META) {
            p.setPositionAndUpdate(p.posX, p.posY, 4.5);
            p.sendMessage(new TextComponentTranslation("backroomsmeg.missao.bloqueado", bonecas(p), META));
        }
    }
}
