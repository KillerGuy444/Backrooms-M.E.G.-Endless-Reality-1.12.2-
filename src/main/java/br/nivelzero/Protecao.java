package br.nivelzero;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ExplosionEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = NivelZero.ID)
public class Protecao {
    private static final DamageSource CAMA = new DamageSource("nivelzero.cama").setDamageBypassesArmor();

    private static boolean podeQuebrar(Block b) {
        return b == Registro.BONECA || b == Registro.SANGUE || b == Blocks.CHEST || b == Blocks.CRAFTING_TABLE || b == Blocks.BED;
    }

    @SubscribeEvent
    public static void quebrar(BlockEvent.BreakEvent e) {
        if (e.getWorld().provider.getDimension() == NivelZero.DIM && !e.getPlayer().capabilities.isCreativeMode
                && !podeQuebrar(e.getState().getBlock())) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void explodir(ExplosionEvent.Detonate e) {
        if (e.getWorld().provider.getDimension() == NivelZero.DIM) {
            e.getAffectedBlocks().clear();
        }
    }

    @SubscribeEvent
    public static void dormir(PlayerInteractEvent.RightClickBlock e) {
        if (e.getWorld().isRemote || e.getWorld().provider.getDimension() != NivelZero.DIM) return;
        if (e.getWorld().getBlockState(e.getPos()).getBlock() != Blocks.BED) return;
        if (e.getEntityPlayer().isSneaking() && !e.getItemStack().isEmpty()) return;
        EntityPlayerMP p = (EntityPlayerMP) e.getEntityPlayer();
        BlockPos pos = e.getPos();
        e.setCanceled(true);
        e.getWorld().setBlockToAir(pos);
        e.getWorld().createExplosion(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 5.0F, false);
        if (!p.capabilities.disableDamage) {
            Conquistas.dar(p, "cama");
            p.attackEntityFrom(CAMA, 10000.0F);
        }
    }
}
