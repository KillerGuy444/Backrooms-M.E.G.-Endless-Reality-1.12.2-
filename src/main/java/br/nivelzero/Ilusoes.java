package br.nivelzero;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;

/** Estado das ilusoes, guardado no servidor. Tipo 0 = Louise, 1 = Julius. */
public class Ilusoes {
    public static final int DURACAO = 240;

    public static boolean ativa(EntityPlayer p) {
        return p.getEntityData().getInteger("nz_ticks") > 0;
    }

    public static void iniciar(EntityPlayerMP p) {
        if (!NivelZero.Opcoes.cenasDeTrauma || ativa(p)) return;
        NBTTagCompound d = p.getEntityData();
        int escolha = d.getInteger("nz_memoria"); // 0 alternar, 1 louise, 2 julius
        int tipo = escolha == 0 ? d.getInteger("nz_vez") % 2 : escolha - 1;
        d.setInteger("nz_vez", d.getInteger("nz_vez") + 1);
        d.setInteger("nz_tipo", tipo);
        d.setInteger("nz_ticks", DURACAO);
        d.setInteger("nz_parado", 0);
        d.setBoolean("nz_resistiu", false);
        NivelZero.REDE.sendTo(new PacoteIlusao(DURACAO, tipo), p);
    }

    public static void encerrar(EntityPlayer p, boolean aplicarEfeito) {
        NBTTagCompound d = p.getEntityData();
        d.setInteger("nz_ticks", 0);
        p.removePotionEffect(MobEffects.SLOWNESS);
        if (aplicarEfeito) {
            p.addPotionEffect(new PotionEffect(d.getInteger("nz_tipo") == 0 ? MobEffects.SLOWNESS : MobEffects.WEAKNESS, 80));
        }
        if (p instanceof EntityPlayerMP) {
            NivelZero.REDE.sendTo(new PacoteIlusao(0, 0), (EntityPlayerMP) p);
        }
    }

    public static void tick(EntityPlayerMP p) {
        if (!ativa(p)) return;
        NBTTagCompound d = p.getEntityData();
        int t = d.getInteger("nz_ticks") - 1;
        int tipo = d.getInteger("nz_tipo");
        boolean parado = p.getDistanceSq(d.getDouble("nz_x"), p.posY, d.getDouble("nz_z")) < 0.0001;
        d.setDouble("nz_x", p.posX);
        d.setDouble("nz_z", p.posZ);
        d.setInteger("nz_parado", parado ? d.getInteger("nz_parado") + 1 : 0);
        boolean resiste = tipo == 0 ? p.isSneaking() : d.getInteger("nz_parado") >= 60;
        if (resiste && !d.getBoolean("nz_resistiu") && t > 80) {
            d.setBoolean("nz_resistiu", true);
            t -= 80;
            NivelZero.REDE.sendTo(new PacoteIlusao(t, tipo), p);
        }
        if (t <= 0) {
            encerrar(p, true);
            return;
        }
        d.setInteger("nz_ticks", t);
        if (t % 10 == 0) p.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 15, 3, false, false));
    }
}
