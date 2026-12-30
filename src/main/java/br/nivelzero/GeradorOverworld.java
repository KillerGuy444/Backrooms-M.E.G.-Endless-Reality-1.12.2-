package br.nivelzero;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

/** Pedacos das Backrooms no Overworld; o carpete instavel leva ao Nivel 0. */
public class GeradorOverworld implements IWorldGenerator {
    private static Random sorteio(World w, int cx, int cz) {
        Random r = new Random(w.getSeed() ^ (cx * 341873128712L + cz * 132897987541L + 9001L));
        r.nextInt();
        return r;
    }

    /**
     * 0 = nada, 1 = estrutura, 2 = passagem. Ha no maximo uma por regiao de 4x4 chunks (80% de chance),
     * o que da em media 10% a cada 2 chunks e garante pelo menos 48 blocos entre elas.
     */
    private static int tipoAqui(World w, int cx, int cz) {
        int rx = Math.floorDiv(cx, 4);
        int rz = Math.floorDiv(cz, 4);
        Random r = sorteio(w, rx, rz);
        if (r.nextInt(100) >= 80) return 0;
        if (cx != rx * 4 + r.nextInt(2) || cz != rz * 4 + r.nextInt(2)) return 0;
        return r.nextInt(4) == 0 ? 2 : 1;
    }

    private static boolean temEstrutura(World w, int cx, int cz) {
        return tipoAqui(w, cx, cz) == 1;
    }

    private static boolean temPassagem(World w, int cx, int cz) {
        return tipoAqui(w, cx, cz) == 2;
    }

    /** Parede 3x3 com um vao de 1x2. */
    private void passagem(World w, int cx, int cz) {
        BlockPos base = chao(w, cx * 16 + 16, cz * 16 + 16);
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                w.setBlockState(base.add(x, 0, z), Registro.CARPETE.getDefaultState(), 2);
                for (int y = 1; y <= 3; y++) w.setBlockToAir(base.add(x, y, z));
            }
            for (int y = 1; y <= 3; y++) {
                if (x != 0 || y == 3) w.setBlockState(base.add(x, y, 0), Registro.PAPEL.getDefaultState(), 2);
            }
        }
        w.setBlockState(base.add(0, 1, 0), Registro.PASSAGEM.getDefaultState(), 2);
        w.setBlockState(base.add(0, 2, 0), Registro.PASSAGEM.getDefaultState(), 2);
    }

    /** Procura em aneis, do mais perto para o mais longe. Retorna null se nao achar. */
    public static BlockPos localizar(World w, BlockPos de) {
        int ox = de.getX() >> 4;
        int oz = de.getZ() >> 4;
        for (int raio = 0; raio <= 400; raio++) {
            for (int i = -raio; i <= raio; i++) {
                int[][] borda = {{i, -raio}, {i, raio}, {-raio, i}, {raio, i}};
                for (int[] b : borda) {
                    if (temEstrutura(w, ox + b[0], oz + b[1]) || temPassagem(w, ox + b[0], oz + b[1])) {
                        return new BlockPos((ox + b[0]) * 16 + 16, 64, (oz + b[1]) * 16 + 16);
                    }
                }
            }
        }
        return null;
    }

    /** Altura do chao (ou da agua), ignorando arvores e plantas. */
    public static BlockPos chao(World w, int x, int z) {
        BlockPos p = new BlockPos(x, 255, z);
        while (p.getY() > 1) {
            IBlockState s = w.getBlockState(p);
            Material m = s.getMaterial();
            if (m.isLiquid() || (m != Material.AIR && m != Material.LEAVES && m != Material.WOOD && !m.isReplaceable())) break;
            p = p.down();
        }
        return p;
    }

    @Override
    public void generate(Random ignorado, int cx, int cz, World w, IChunkGenerator gerador, IChunkProvider provedor) {
        if (w.provider.getDimension() != 0) return;
        if (!temEstrutura(w, cx, cz)) {
            if (temPassagem(w, cx, cz)) passagem(w, cx, cz);
            return;
        }
        Random r = sorteio(w, cx, cz);
        r.nextInt();
        r.nextInt();
        BlockPos base = chao(w, cx * 16 + 16, cz * 16 + 16);
        int tipo = r.nextInt(4);
        int rx = tipo == 1 ? 2 : tipo == 3 ? 6 : 4;
        int rz = tipo == 1 ? 7 : tipo == 3 ? 6 : 4;
        for (int x = -rx; x <= rx; x++) {
            for (int z = -rz; z <= rz; z++) {
                w.setBlockState(base.add(x, 0, z), Registro.CARPETE.getDefaultState(), 2);
                boolean borda = Math.abs(x) == rx || Math.abs(z) == rz;
                boolean porta = z == rz && Math.abs(x) <= 1;
                boolean parede = false;
                if (tipo == 0) parede = borda && !porta;                                    // sala fechada
                if (tipo == 1) parede = Math.abs(x) == rx;                                  // corredor
                if (tipo == 2) parede = (x == -rx || z == -rz) || (x % 4 == 0 && z % 4 == 0); // ruina em L com pilares
                if (tipo == 3) parede = (borda && !porta) || (x == -2 && z < 3) || (x == 2 && z > -3); // labirinto
                if (x == 0 && z == 0) parede = false;
                int altura = tipo == 2 ? 1 + r.nextInt(4) : 3;
                for (int y = 1; y <= 4; y++) {
                    if (parede && y <= altura) w.setBlockState(base.add(x, y, z), Registro.PAPEL.getDefaultState(), 2);
                    else w.setBlockToAir(base.add(x, y, z));
                }
                if (tipo != 2 && r.nextInt(tipo == 1 ? 12 : 5) != 0) {
                    w.setBlockState(base.add(x, 4, z), Registro.PAPEL.getDefaultState(), 2);
                }
            }
        }
        w.setBlockState(base.add(1, 4, 0), Registro.LAMPADA.getDefaultState(), 2);
        w.setBlockState(base, Registro.PORTAL.getDefaultState(), 2);
    }
}
