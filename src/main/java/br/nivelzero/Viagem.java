package br.nivelzero;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.common.util.ITeleporter;

public class Viagem {
    /** Centro de uma celula: nunca tem parede nem pilar. */
    public static BlockPos centro(BlockPos p) {
        return new BlockPos((p.getX() >> 3) * 8 + 4, 65, (p.getZ() >> 3) * 8 + 4);
    }

    public static void entrar(EntityPlayerMP p) {
        if (p.dimension == NivelZero.DIM) return;
        NBTTagCompound d = p.getEntityData();
        d.setInteger("nz_voltaDim", p.dimension);
        d.setLong("nz_voltaPos", p.getPosition().up().toLong());
        final BlockPos destino = centro(p.getPosition());
        p.changeDimension(NivelZero.DIM, (ITeleporter) (w, e, yaw) -> e.moveToBlockPosAndAngles(destino, yaw, 0));
        p.sendMessage(new TextComponentTranslation("nivelzero.aviso"));
    }

    public static void sair(EntityPlayerMP p) {
        if (p.dimension != NivelZero.DIM) return;
        NBTTagCompound d = p.getEntityData();
        int dim = d.getInteger("nz_voltaDim");
        final BlockPos destino = d.hasKey("nz_voltaPos") ? BlockPos.fromLong(d.getLong("nz_voltaPos"))
                : p.getServer().getWorld(dim).getSpawnPoint();
        d.setBoolean("nz_sobre", true); // nao reentra sem sair do carpete antes
        p.changeDimension(dim, (ITeleporter) (w, e, yaw) -> e.moveToBlockPosAndAngles(destino, yaw, 0));
    }
}
