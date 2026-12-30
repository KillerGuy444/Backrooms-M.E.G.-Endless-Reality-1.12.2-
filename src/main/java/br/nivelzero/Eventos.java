package br.nivelzero;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod.EventBusSubscriber(modid = NivelZero.ID)
public class Eventos {
    @SubscribeEvent
    public static void dano(LivingHurtEvent e) {
        if (e.getEntityLiving() instanceof EntityPlayerMP && e.getSource() == DamageSource.IN_WALL
                && e.getEntityLiving().getRNG().nextFloat() < 0.25F) {
            e.getEntityLiving().getEntityData().setBoolean("nz_atravessar", true);
        }
        if (!(e.getSource().getImmediateSource() instanceof EntityPlayer)) return;
        EntityPlayer quem = (EntityPlayer) e.getSource().getImmediateSource();
        if (quem.getHeldItemMainhand().getItem() != Registro.CANO) return;
        if (e.getEntityLiving() instanceof EntidadeVermezinho) {
            e.setAmount(e.getAmount() * 2.2F);
        } else if (e.getEntityLiving() instanceof EntityPlayer && Ilusoes.ativa((EntityPlayer) e.getEntityLiving())) {
            Ilusoes.encerrar((EntityPlayer) e.getEntityLiving());
            e.setAmount(1.0F);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP p = (EntityPlayerMP) e.player;
        Ilusoes.tick(p);
        NBTTagCompound d = p.getEntityData();
        net.minecraft.block.Block chao = p.world.getBlockState(new BlockPos(p.posX, p.posY - 0.5, p.posZ)).getBlock();
        boolean sobre = chao == Registro.PORTAL;
        if (sobre && !d.getBoolean("nz_sobre")) d.setBoolean("nz_atravessar", true);
        d.setBoolean("nz_sobre", sobre);
        if (chao == Registro.ELEVADOR && p.dimension == NivelZero.DIM) {
            int t = d.getInteger("nz_elevador") + 1;
            d.setInteger("nz_elevador", t);
            if (t == 1) p.world.playSound(null, p.getPosition(), Registro.SINO, net.minecraft.util.SoundCategory.BLOCKS, 1.0F, 1.0F);
            if (t >= 40) {
                d.setInteger("nz_elevador", 0);
                Viagem.sair(p);
                return;
            }
        } else {
            d.setInteger("nz_elevador", 0);
        }
        if (p.getEntityData().getBoolean("nz_atravessar")) {
            p.getEntityData().removeTag("nz_atravessar");
            Viagem.entrar(p);
        }
    }

    @SubscribeEvent
    public static void clonar(PlayerEvent.Clone e) {
        NBTTagCompound antes = e.getOriginal().getEntityData();
        NBTTagCompound depois = e.getEntityPlayer().getEntityData();
        for (String k : new String[]{"nz_voltaDim", "nz_voltaPos", "nz_memoria", "nz_vez"}) {
            if (antes.hasKey(k)) depois.setTag(k, antes.getTag(k).copy());
        }
    }

    @SubscribeEvent
    public static void renascer(net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent e) {
        if (e.player.dimension != NivelZero.DIM) return;
        BlockPos base = e.player.getPosition().add(e.player.getRNG().nextInt(64) - 32, 0, e.player.getRNG().nextInt(64) - 32);
        BlockPos p = Viagem.centro(base);
        e.player.setPositionAndUpdate(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
    }

    @SubscribeEvent
    public static void entrarNoJogo(net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent e) {
        e.player.getEntityData().setInteger("nz_ticks", 0);
    }
}
