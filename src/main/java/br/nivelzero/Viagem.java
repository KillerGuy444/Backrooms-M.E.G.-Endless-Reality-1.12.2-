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

    /** A cabine em X=0 Z=0 e um bloco de margem em volta dela. */
    public static boolean noElevador(double x, double z) {
        return x > -3.0 && x < 4.0 && z > -3.0 && z < 4.0;
    }

    public static void entrar(EntityPlayerMP p) {
        if (p.dimension == NivelZero.DIM) return;
        NBTTagCompound d = p.getEntityData();
        d.setInteger("nz_voltaDim", p.dimension);
        d.setLong("nz_voltaPos", p.getPosition().up().toLong());
        final BlockPos destino = centro(p.getPosition());
        p.changeDimension(NivelZero.DIM, (ITeleporter) (w, e, yaw) -> e.moveToBlockPosAndAngles(destino, yaw, 0));
        p.sendMessage(new TextComponentTranslation("backroomsmeg.aviso"));
    }

    public static void sairPeloElevador(EntityPlayerMP p) {
        if (p.dimension != NivelZero.DIM) return;
        irParaOverworld(p);
        Conquistas.dar(p, "saida");
    }

    public static void irParaOverworld(EntityPlayerMP p) {
        if (p.dimension != NivelZero.DIM) return;
        p.getEntityData().setBoolean("nz_sobre", true);
        p.changeDimension(0, (ITeleporter) (w, e, yaw) -> {
            BlockPos inicio = w.getSpawnPoint();
            BlockPos destino = inicio;
            for (int i = 0; i < 12; i++) {
                BlockPos c = GeradorOverworld.chao(w, inicio.getX() + p.getRNG().nextInt(6001) - 3000,
                        inicio.getZ() + p.getRNG().nextInt(6001) - 3000);
                destino = c.up();
                if (!w.getBlockState(c).getMaterial().isLiquid()) break;
            }
            e.moveToBlockPosAndAngles(destino, yaw, 0);
        });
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
