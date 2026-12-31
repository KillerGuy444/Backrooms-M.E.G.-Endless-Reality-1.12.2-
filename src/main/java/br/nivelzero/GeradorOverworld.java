package br.nivelzero;

import java.util.Random;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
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
     * 0 = nada, 1 = estrutura, 2 = passagem. Grade fixa: cada entrada fica a 30 chunks (480 blocos)
     * das vizinhas. A semente do mundo decide onde a grade comeca.
     */
    private static int tipoAqui(World w, int cx, int cz) {
        Random inicio = new Random(w.getSeed() + 30L);
        int ox = inicio.nextInt(30);
        int oz = inicio.nextInt(30);
        if (Math.floorMod(cx - ox, 30) != 0 || Math.floorMod(cz - oz, 30) != 0) return 0;
        return sorteio(w, cz, cx).nextInt(4) == 0 ? 2 : 1;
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
    /** tipo: 0 = qualquer, 1 = estrutura, 2 = passagem. */
    public static BlockPos localizar(World w, BlockPos de, int tipo) {
        int ox = de.getX() >> 4;
        int oz = de.getZ() >> 4;
        for (int raio = 0; raio <= 400; raio++) {
            for (int i = -raio; i <= raio; i++) {
                int[][] borda = {{i, -raio}, {i, raio}, {-raio, i}, {raio, i}};
                for (int[] b : borda) {
                    if (tipo != 2 && temEstrutura(w, ox + b[0], oz + b[1]) || tipo != 1 && temPassagem(w, ox + b[0], oz + b[1])) {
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
        r.nextLong();
        BlockPos base = chao(w, cx * 16 + 16, cz * 16 + 16);
        switch (r.nextInt(7)) {
            case 0: sala(w, base, r, 2, 2, 3, 0); break;   // pequena
            case 1: sala(w, base, r, 4, 4, 3, 0); break;   // media
            case 2: sala(w, base, r, 6, 6, 4, 0); break;   // grande, com pilares
            case 3: sala(w, base, r, 4, 4, 3, 35); break;  // quebrada
            case 4: sala(w, base, r, 2, 7, 3, 0); break;   // corredor
            case 5: labirinto(w, base); break;
            default: arvore(w, base, r); break;
        }
        w.setBlockState(base, Registro.PORTAL.getDefaultState(), 2);
    }

    private static void por(World w, BlockPos p, net.minecraft.block.Block b) {
        w.setBlockState(p, b.getDefaultState(), 2);
    }

    /** dano = porcentagem de blocos que desabaram. */
    private void sala(World w, BlockPos base, Random r, int rx, int rz, int altura, int dano) {
        for (int x = -rx; x <= rx; x++) {
            for (int z = -rz; z <= rz; z++) {
                por(w, base.add(x, 0, z), Registro.CARPETE);
                boolean borda = Math.abs(x) == rx || Math.abs(z) == rz;
                boolean porta = z == rz && Math.abs(x) <= 1;
                boolean corredor = rz > rx; // corredor: pontas abertas
                boolean parede = corredor ? Math.abs(x) == rx : borda && !porta;
                if (rx == 6 && Math.abs(x) == 3 && Math.abs(z) == 3) parede = true;
                for (int y = 1; y <= altura; y++) {
                    if (parede && r.nextInt(100) >= dano * y / 2) por(w, base.add(x, y, z), Registro.PAPEL);
                    else w.setBlockToAir(base.add(x, y, z));
                }
                if (r.nextInt(100) >= dano * 2) por(w, base.add(x, altura + 1, z), Registro.PAPEL);
                else w.setBlockToAir(base.add(x, altura + 1, z));
            }
        }
        if (dano == 0) por(w, base.add(1, altura + 1, 0), Registro.LAMPADA);
    }

    /** Tres aneis de paredes com aberturas em lados diferentes, ceu aberto. */
    private void labirinto(World w, BlockPos base) {
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                por(w, base.add(x, 0, z), Registro.CARPETE);
                int anel = Math.max(Math.abs(x), Math.abs(z));
                boolean parede = anel == 6 || anel == 4 || anel == 2;
                if ((x == 0 && z == 6) || (x == 0 && z == -4) || (x == 2 && z == 0)) parede = false;
                for (int y = 1; y <= 4; y++) {
                    if (parede && y <= 3) por(w, base.add(x, y, z), Registro.PAPEL);
                    else w.setBlockToAir(base.add(x, y, z));
                }
            }
        }
    }

    /** Uma sala escondida dentro de uma arvore gigante. */
    private void arvore(World w, BlockPos base, Random r) {
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                for (int y = 1; y <= 10; y++) {
                    double d = x * x + z * z + (y - 5) * (y - 5) * 1.3;
                    boolean dentro = Math.abs(x) <= 2 && Math.abs(z) <= 2 && y <= 3;
                    boolean entrada = Math.abs(x) <= 1 && z > 0 && y <= 2;
                    if (dentro || entrada) w.setBlockToAir(base.add(x, y, z));
                    else if (d <= 30 && r.nextInt(10) != 0) {
                        w.setBlockState(base.add(x, y, z), Blocks.LEAVES.getDefaultState().withProperty(BlockLeaves.DECAYABLE, false), 2);
                    }
                }
            }
        }
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                if (Math.abs(x) <= 2 && Math.abs(z) <= 2) {
                    por(w, base.add(x, 0, z), Registro.CARPETE);
                    por(w, base.add(x, 4, z), Registro.PAPEL);
                }
                boolean borda = Math.max(Math.abs(x), Math.abs(z)) == 3;
                boolean porta = z == 3 && Math.abs(x) <= 1;
                if (borda && !porta) {
                    for (int y = 1; y <= 3; y++) {
                        por(w, base.add(x, y, z), Math.abs(x) == 3 && Math.abs(z) == 3 ? Blocks.LOG : Registro.PAPEL);
                    }
                }
            }
        }
        for (int y = 5; y <= 9; y++) por(w, base.add(0, y, 0), Blocks.LOG);
        por(w, base.add(1, 4, 0), Registro.LAMPADA);
    }
}
