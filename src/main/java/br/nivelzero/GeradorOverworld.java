package br.nivelzero;

import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

/** Pedacos das Backrooms no Overworld; o carpete instavel do centro leva ao Nivel 0. */
public class GeradorOverworld implements IWorldGenerator {
    @Override
    public void generate(Random r, int cx, int cz, World w, IChunkGenerator gerador, IChunkProvider provedor) {
        if (w.provider.getDimension() != 0) return;
        if (r.nextInt(NivelZero.Opcoes.entradaChunks) != 0 || r.nextInt(100) >= NivelZero.Opcoes.entradaChance) return;
        BlockPos topo = w.getTopSolidOrLiquidBlock(new BlockPos(cx * 16 + 12, 0, cz * 16 + 12));
        if (topo.getY() < 5 || topo.getY() > 240 || w.getBlockState(topo.down()).getMaterial().isLiquid()) return;
        BlockPos base = topo.down();
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                boolean borda = Math.abs(x) == 3 || Math.abs(z) == 3;
                boolean porta = z == 3 && Math.abs(x) <= 1;
                w.setBlockState(base.add(x, 0, z), Registro.CARPETE.getDefaultState(), 2);
                for (int y = 1; y <= 3; y++) {
                    if (borda && !porta) w.setBlockState(base.add(x, y, z), Registro.PAPEL.getDefaultState(), 2);
                    else w.setBlockToAir(base.add(x, y, z));
                }
                // teto quebrado, com buracos
                if (r.nextInt(5) != 0) w.setBlockState(base.add(x, 4, z), Registro.PAPEL.getDefaultState(), 2);
            }
        }
        w.setBlockState(base.add(0, 4, 0), Registro.LAMPADA.getDefaultState(), 2);
        w.setBlockState(base, Registro.PORTAL.getDefaultState(), 2);
    }
}
