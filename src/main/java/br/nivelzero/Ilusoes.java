package br.nivelzero;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

/** Estado dos traumas, guardado no servidor. Tipo 0 = Louise, 1 = Julius. */
public class Ilusoes {
    public static boolean ativa(EntityPlayer p) {
        return p.getEntityData().getInteger("nz_ticks") > 0;
    }

    /** Durante o trauma e 5 segundos depois, os Vermezinhos ignoram o jogador. */
    public static boolean protegido(EntityPlayer p) {
        return ativa(p) || p.getEntityData().getInteger("nz_folga") > 0;
    }

    /** Quem veste o Manto de Pele nao e visto pelos mobs das Backrooms. */
    public static boolean oculto(EntityPlayer p) {
        return (p.dimension == NivelZero.DIM && p.posY < 63.5)
                || p.getItemStackFromSlot(net.minecraft.inventory.EntityEquipmentSlot.CHEST).getItem() == Registro.MANTO;
    }

    public static void iniciar(EntityPlayerMP p) {
        if (ativa(p)) return;
        NBTTagCompound d = p.getEntityData();
        int escolha = d.getInteger("nz_memoria"); // 0 alternar, 1 louise, 2 julius
        int tipo = escolha == 0 ? d.getInteger("nz_vez") % 2 : escolha - 1;
        d.setInteger("nz_vez", d.getInteger("nz_vez") + 1);
        d.setInteger("nz_tipo", tipo);
        Conquistas.dar(p, tipo == 0 ? "louise" : "julius");
        if (!NivelZero.Opcoes.cenasDeTrauma) {
            if (tipo == 0) efeitosLouise(p); else efeitosJulius(p);
            return;
        }
        int duracao = tipo == 0 ? 300 : 200;
        d.setInteger("nz_ticks", duracao);
        if (tipo == 0) efeitosLouise(p);
        NivelZero.REDE.sendTo(new PacoteIlusao(duracao, tipo), p);
    }

    private static void efeito(EntityPlayer p, Potion tipo, int segundos, int nivel) {
        p.addPotionEffect(new PotionEffect(tipo, segundos * 20, nivel - 1));
    }

    private static void efeitosLouise(EntityPlayer p) {
        efeito(p, MobEffects.NAUSEA, 15, 2);
        efeito(p, MobEffects.BLINDNESS, 12, 5);
        efeito(p, MobEffects.SLOWNESS, 20, 2);
        efeito(p, MobEffects.WEAKNESS, 20, 6);
    }

    private static void efeitosJulius(EntityPlayer p) {
        efeito(p, MobEffects.NAUSEA, 5, 5);
        efeito(p, MobEffects.WEAKNESS, 20, 1);
        efeito(p, MobEffects.HUNGER, 5, 5); // "exaustao"
    }

    /** Usado pelo cano: encerra a cena e limpa os efeitos. */
    public static void encerrar(EntityPlayer p) {
        p.getEntityData().setInteger("nz_ticks", 0);
        for (Potion e : new Potion[]{MobEffects.NAUSEA, MobEffects.BLINDNESS, MobEffects.SLOWNESS, MobEffects.WEAKNESS, MobEffects.HUNGER}) {
            p.removePotionEffect(e);
        }
        if (p instanceof EntityPlayerMP) {
            NivelZero.REDE.sendTo(new PacoteIlusao(0, 0), (EntityPlayerMP) p);
        }
    }

    public static void tick(EntityPlayerMP p) {
        NBTTagCompound d = p.getEntityData();
        if (!ativa(p)) {
            int folga = d.getInteger("nz_folga");
            if (folga > 0) d.setInteger("nz_folga", folga - 1);
            return;
        }
        d.setInteger("nz_folga", 100);
        int t = d.getInteger("nz_ticks") - 1;
        d.setInteger("nz_ticks", t);
        // A mae grita 2 segundos depois de aparecer
        if (d.getInteger("nz_tipo") == 1 && t == 160) efeitosJulius(p);
    }
}
