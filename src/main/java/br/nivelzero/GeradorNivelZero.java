package br.nivelzero;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.EnumFacing;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.IChunkGenerator;

/** Labirinto em celulas de 8x8, salas grandes, corredores sem fim e o elevador. */
public class GeradorNivelZero implements IChunkGenerator {
    private final World mundo;

    public GeradorNivelZero(World w) { mundo = w; }

    private Random sorteio(int a, int b, int sal) {
        Random r = new Random(mundo.getSeed() + a * 341873128712L + b * 132897987541L + sal);
        r.nextInt();
        return r;
    }

    private static final int LIVRE = 0, PAREDE = 1;

    /** Corredores sem fim: faixas retas a cada 80 blocos, com poucas saidas. Retorna -1 fora delas. */
    private int corredor(int ao, int atraves) {
        int m = Math.floorMod(atraves, 80);
        if (m >= 39 && m <= 41) return LIVRE;
        if (m == 38 || m == 42) return Math.floorMod(ao, 40) >= 18 && Math.floorMod(ao, 40) <= 20 ? LIVRE : PAREDE;
        return -1;
    }

    /** 0 = labirinto comum; 2 a 8 = salas especiais (uma por chunk). Chance = valor / N chunks. */
    private final java.util.Map<Long, Integer> salas = new java.util.HashMap<>();

    int sala(int cx, int cz) {
        Long chave = ((long) cx << 32) ^ (cz & 0xFFFFFFFFL);
        Integer t = salas.get(chave);
        if (t == null) {
            t = sortearSala(cx, cz);
            salas.put(chave, t);
        }
        return t;
    }

    private static boolean cruzaCorredor(int c) {
        for (int v = c * 16; v < c * 16 + 16; v++) {
            int m = Math.floorMod(v, 80);
            if (m >= 38 && m <= 42) return true;
        }
        return false;
    }

    private int sortearSala(int cx, int cz) {
        if (Math.abs(cx) <= 1 && Math.abs(cz) <= 1) return 0;
        // Room 9: em media uma a cada 40 chunks (so onde nao passa corredor)
        if (!cruzaCorredor(cx) && !cruzaCorredor(cz) && sorteio(cx, cz, 17).nextInt(22) == 0) return 9;
        Random r = sorteio(cx, cz, 7);
        if (r.nextFloat() < 0.05F / 10) return 6;
        if (r.nextFloat() < 0.10F / 8) return 2;
        if (r.nextFloat() < 0.05F / 6) return 3;
        if (r.nextFloat() < 0.15F / 10) return 4;
        if (r.nextFloat() < 0.15F / 4) return 7;
        if (r.nextFloat() < 0.20F / 4) return 5;
        if (r.nextFloat() < 0.45F / 6) return 8;
        return 0;
    }

    /** Sala deste ponto; os corredores sem fim continuam passando por dentro. */
    private int salaEm(int x, int z) {
        if (corredor(x, z) != -1 || corredor(z, x) != -1) return 0;
        return sala(x >> 4, z >> 4);
    }

    private void pendurar(ChunkPrimer c, int x, int y, int z, net.minecraft.block.Block b, EnumFacing f) {
        c.setBlockState(x, y, z, b.getDefaultState().withProperty(BlockHorizontal.FACING, f));
    }

    /** Room 9: escada preta no piso, sala fechada embaixo (x 0..11) e o quarto escuro do lado de fora. Sem mobs. */
    private void salaNove(ChunkPrimer c, int x, int z) {
        boolean dentro = x >= 1 && x <= 10 && z >= 1 && z <= 14;
        boolean parede = x <= 11 && !dentro;
        c.setBlockState(x, 58, z, Registro.CARPETE.getDefaultState());
        coluna(c, x, z, 59, 62, parede ? Registro.PAPEL.getDefaultState() : Blocks.AIR.getDefaultState());
        c.setBlockState(x, 63, z, Registro.TETO.getDefaultState());
        if (z == 8 && (x == 4 || x == 8)) c.setBlockState(x, 63, z, Registro.LAMPADA.getDefaultState());
        if (dentro) {
            // pilares pretos
            if ((x == 4 || x == 8) && (z == 6 || z == 11)) {
                coluna(c, x, z, 59, 61, Registro.PILAR.getDefaultState());
                c.setBlockState(x, 62, z, Registro.PILAR_TOPO.getDefaultState());
            }
            // apoios pretos nas paredes (livres perto da porta)
            if (x == 1) pendurar(c, x, 60, z, Registro.APOIO, EnumFacing.WEST);
            else if (x == 10 && z <= 10) pendurar(c, x, 60, z, Registro.APOIO, EnumFacing.EAST);
            else if (z == 14 && x <= 8) pendurar(c, x, 60, z, Registro.APOIO, EnumFacing.SOUTH);
            else if (z == 1) pendurar(c, x, 60, z, Registro.APOIO, EnumFacing.NORTH);
        }
        // escada: desce para o leste, de y=64 ate o chao de baixo, com o vao todo aberto
        if (z >= 2 && z <= 3 && x >= 3 && x <= 8) {
            int y = 64 - (x - 3);
            if (y > 59) coluna(c, x, z, 59, y - 1, Registro.METAL_PRETO.getDefaultState());
            pendurar(c, x, y, z, Registro.ESCADA, EnumFacing.WEST);
            if (y < 68) coluna(c, x, z, y + 1, 68, Blocks.AIR.getDefaultState());
        }
        // grade em volta do vao, no andar de cima
        if (x >= 3 && x <= 8 && z == 1) pendurar(c, x, 65, z, Registro.GRADE, EnumFacing.SOUTH);
        if (x >= 3 && x <= 8 && z == 4) pendurar(c, x, 65, z, Registro.GRADE, EnumFacing.NORTH);
        if (x == 9 && z >= 2 && z <= 3) pendurar(c, x, 65, z, Registro.GRADE, EnumFacing.WEST);
        // quarto preto 3x3 (x 12..14, z 12..14), fora da sala, atras da porta do canto
        if (x >= 11 && z >= 11) {
            boolean interior = x >= 12 && x <= 14 && z >= 12 && z <= 14;
            if (x >= 12) {
                c.setBlockState(x, 58, z, Registro.BREU.getDefaultState());
                coluna(c, x, z, 59, 61, interior ? Blocks.AIR.getDefaultState() : Registro.BREU.getDefaultState());
                c.setBlockState(x, 62, z, Registro.BREU.getDefaultState());
            } else if (z >= 12 && z <= 14) {
                coluna(c, x, z, 59, 62, Registro.PAPEL_BREU.getDefaultState());
            }
        }
        if (x == 11 && z == 13) {
            IBlockState porta = Blocks.OAK_DOOR.getDefaultState().withProperty(BlockDoor.FACING, EnumFacing.EAST);
            c.setBlockState(x, 59, z, porta.withProperty(BlockDoor.HALF, BlockDoor.EnumDoorHalf.LOWER));
            c.setBlockState(x, 60, z, porta.withProperty(BlockDoor.HALF, BlockDoor.EnumDoorHalf.UPPER));
        }
        if (x == 10 && z == 12) pendurar(c, x, 60, z, Registro.PAREDES[14], EnumFacing.WEST);
        if (x == 14 && z == 13) pendurar(c, x, 60, z, Registro.PAREDES[15], EnumFacing.WEST);
    }

    /** 0 = claro ... 3 = sem luz. Cai aos poucos em volta das manchas escuras e da Room 7. */
    private int escuridao(int x, int z) {
        double menor = 99;
        for (int rx = Math.floorDiv(x, 48) - 1; rx <= Math.floorDiv(x, 48) + 1; rx++) {
            for (int rz = Math.floorDiv(z, 48) - 1; rz <= Math.floorDiv(z, 48) + 1; rz++) {
                Random r = sorteio(rx, rz, 13);
                if (r.nextFloat() >= 0.35F) continue;
                double dx = x - (rx * 48 + 8 + r.nextInt(32));
                double dz = z - (rz * 48 + 8 + r.nextInt(32));
                menor = Math.min(menor, Math.sqrt(dx * dx + dz * dz) - (3 + r.nextInt(5)));
            }
        }
        for (int cx = (x >> 4) - 1; cx <= (x >> 4) + 1; cx++) {
            for (int cz = (z >> 4) - 1; cz <= (z >> 4) + 1; cz++) {
                if (sala(cx, cz) != 7) continue;
                int dx = Math.max(0, Math.max(cx * 16 - x, x - (cx * 16 + 15)));
                int dz = Math.max(0, Math.max(cz * 16 - z, z - (cz * 16 + 15)));
                menor = Math.min(menor, Math.max(dx, dz));
            }
        }
        if (Math.abs(x) <= 7 && Math.abs(z) <= 7) return 0; // elevador sempre claro
        return menor <= 0 ? 3 : menor <= 3 ? 2 : menor <= 6 ? 1 : 0;
    }

    private void sombrear(ChunkPrimer c, int x, int z, int nivel) {
        if (nivel == 0) return;
        for (int y = 64; y <= 69; y++) {
            net.minecraft.block.Block b = c.getBlockState(x, y, z).getBlock();
            net.minecraft.block.Block novo = null;
            if (b == Registro.CARPETE) novo = nivel == 1 ? Registro.CARPETE_S1 : nivel == 2 ? Registro.CARPETE_S2 : Registro.CARPETE_ESCURO;
            if (b == Registro.PAPEL) novo = nivel == 1 ? Registro.PAPEL_S1 : nivel == 2 ? Registro.PAPEL_S2 : Registro.PAPEL_ESCURO;
            if (b == Registro.TETO || b == Registro.LAMPADA) novo = nivel == 1 ? Registro.TETO_S1 : nivel == 2 ? Registro.TETO_S2 : Registro.TETO_ESCURO;
            if (novo != null) c.setBlockState(x, y, z, novo.getDefaultState());
        }
    }

    /** Paredes inteiras das salas. As bordas tem vaos que ligam com o labirinto vizinho. */
    private boolean paredeSala(int t, int lx, int lz) {
        if (lx == 0 || lx == 15 || lz == 0 || lz == 15) {
            int i = lz == 0 || lz == 15 ? lx : lz;
            return !(i >= 2 && i <= 5 || i >= 10 && i <= 13);
        }
        if (t == 2) return lx == 11 && lz % 4 == 0;
        if (t == 3) return (lz == 8 && lx <= 5) || ((lx == 5 || lx == 11) && lz <= 4);
        if (t == 5) return lz == 10 && lx != 4 && lx != 11;
        if (t == 6) return (lx == 2 || lx == 3 || lx == 12 || lx == 13) && (lz == 7 || lz == 8);
        if (t == 7) return (lx == 2 || lx == 3) && (lz % 5 == 2 || lz % 5 == 3);
        return false;
    }

    private boolean buraco(int t, int lx, int lz) {
        boolean meio = lx >= 2 && lx <= 13 && lz >= 2 && lz <= 13;
        if (t == 4) return meio && lx % 4 >= 2 && lz % 4 >= 2;
        if (t == 8) return meio && lx % 4 != 0 && lz % 4 != 0;
        if (t == 6) return lx >= 5 && lx <= 10 && lz >= 4 && lz <= 11;
        return false;
    }

    private void coluna(ChunkPrimer c, int x, int z, int y1, int y2, IBlockState s) {
        for (int y = y1; y <= y2; y++) c.setBlockState(x, y, z, s);
    }

    private void decorarSala(ChunkPrimer c, int lx, int lz, int t) {
        IBlockState papel = Registro.PAPEL.getDefaultState();
        if (t == 2 && lx == 11 && lz >= 1 && lz <= 14) {
            // galeria de arcos
            if (lz % 4 != 2) c.setBlockState(lx, 65, lz, papel);
            c.setBlockState(lx, 68, lz, papel);
            if (lz % 4 == 1 || lz % 4 == 3) c.setBlockState(lx, 67, lz, papel);
        }
        if (t == 3) {
            // carpetes coloridos, parede listrada e janela
            if (lz >= 9 && lz <= 14 && lx >= 1 && lx <= 5) c.setBlockState(lx, 64, lz, Blocks.WOOL.getStateFromMeta(10));
            if (lz >= 1 && lz <= 4 && lx >= 6 && lx <= 10) c.setBlockState(lx, 64, lz, Blocks.WOOL.getStateFromMeta(14));
            if (lz >= 1 && lz <= 4 && lx >= 12 && lx <= 14) c.setBlockState(lx, 64, lz, Blocks.WOOL.getStateFromMeta(11));
            if (lz == 8 && lx >= 1 && lx <= 5) coluna(c, lx, lz, 65, 68, Blocks.WOOL.getStateFromMeta(lx % 2 == 0 ? 13 : 7));
            if (lz == 0 && (lx == 7 || lx == 8)) coluna(c, lx, lz, 66, 67, Blocks.GLASS_PANE.getDefaultState());
        }
        if (t == 5) {
            IBlockState madeira = Blocks.PLANKS.getDefaultState();
            if (lz == 10 && (lx == 3 || lx == 5 || lx == 10 || lx == 12)) coluna(c, lx, lz, 65, 67, madeira);
            if (lz == 10 && (lx >= 3 && lx <= 5 || lx >= 10 && lx <= 12)) c.setBlockState(lx, 68, lz, madeira);
            if (lz == 5 && lx >= 2 && lx <= 4) c.setBlockState(lx, 65, lz, papel);
            if (lz == 5 && lx == 3) c.setBlockState(lx, 66, lz, Registro.PLACA.getDefaultState());
        }
        if (t == 7) {
            c.setBlockState(lx, 64, lz, Registro.CARPETE_ESCURO.getDefaultState());
            c.setBlockState(lx, 69, lz, Registro.TETO_ESCURO.getDefaultState());
            if (paredeSala(t, lx, lz)) {
                coluna(c, lx, lz, 66, 68, Registro.PAPEL_ESCURO.getDefaultState());
                c.setBlockState(lx, 65, lz, Registro.PAPEL_RODAPE.getDefaultState());
            }
        }
        if (buraco(t, lx, lz) && (t == 4 || t == 8)) {
            // vazio: sem chao e sem rocha-mae ate o fim do mundo
            coluna(c, lx, lz, 0, 64, Blocks.AIR.getDefaultState());
            c.setBlockState(lx, 63, lz, Registro.VAZIO.getDefaultState());
        } else if (buraco(t, lx, lz)) {
            coluna(c, lx, lz, 61, 64, Blocks.AIR.getDefaultState());
            c.setBlockState(lx, 60, lz, Registro.CARPETE.getDefaultState());
            // uma escada por buraco, para dar para sair
            boolean escada = !buraco(t, lx, lz - 1) && (t == 6 ? lx == 6 : !buraco(t, lx - 1, lz));
            if (escada) coluna(c, lx, lz, 61, 64, Blocks.LADDER.getDefaultState().withProperty(BlockLadder.FACING, EnumFacing.SOUTH));
            if (t == 6 && lx == 8 && lz == 7) coluna(c, lx, lz, 61, 66, Blocks.PLANKS.getDefaultState());
            if (t == 6 && lx == 8 && lz == 8) coluna(c, lx, lz, 61, 66, Blocks.LADDER.getDefaultState().withProperty(BlockLadder.FACING, EnumFacing.SOUTH));
        }
    }

    private boolean livre3x3(int x, int z) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (parede(x + dx, z + dz)) return false;
            }
        }
        return true;
    }

    /** Onde cada mob aparece. tipo 0 = Verme (qualquer lugar), 1 = Ladrao, 2 = Bacteria. */
    BlockPos lugar(int cx, int cz, int tipo, Random r) {
        for (int i = 0; i < 40; i++) {
            int x = cx * 16 + 1 + r.nextInt(14);
            int z = cz * 16 + 1 + r.nextInt(14);
            if (!livre3x3(x, z)) continue;
            boolean aberto = sala(cx, cz) != 0 || (livre3x3(x - 2, z) && livre3x3(x + 2, z) && livre3x3(x, z - 2) && livre3x3(x, z + 2));
            if (tipo == 1) {
                boolean passagem = corredor(x, z) == LIVRE || corredor(z, x) == LIVRE;
                boolean quina = (parede(x - 2, z) || parede(x + 2, z)) && (parede(x, z - 2) || parede(x, z + 2));
                if (!passagem && !quina && !aberto) continue;
            }
            if (tipo == 2 && !aberto && escuridao(x, z) < 2) continue;
            return new BlockPos(x, 65, z);
        }
        return null;
    }

    private boolean parede(int x, int z) {
        if (Math.abs(x) <= 7 && Math.abs(z) <= 7) return false; // area do elevador
        int t = salaEm(x, z);
        if (t == 9 && (x & 15) >= 1 && (x & 15) <= 9 && (z & 15) <= 5) return false; // area da escada
        if (t != 0 && t != 9) return paredeSala(t, x & 15, z & 15);
        int a = corredor(x, z);
        int b = corredor(z, x);
        if (a == LIVRE || b == LIVRE) return false;
        if (a == PAREDE || b == PAREDE) return true;
        // Salas grandes: algumas regioes de 32x32 so tem pilares
        if (sorteio(Math.floorDiv(x, 32), Math.floorDiv(z, 32), 3).nextFloat() < 0.22F) {
            return Math.floorMod(x, 16) < 2 && Math.floorMod(z, 16) < 2;
        }
        // Labirinto: cada celula abre para o norte OU para o oeste, o que cria becos sem saida
        int lx = Math.floorMod(x, 8);
        int lz = Math.floorMod(z, 8);
        if (lx != 0 && lz != 0) return false;
        if (lx == 0 && lz == 0) return true;
        Random r = sorteio(Math.floorDiv(x, 8), Math.floorDiv(z, 8), 1);
        boolean abreNorte = r.nextBoolean();
        boolean extra = r.nextFloat() < 0.2F;
        boolean ladoNorte = lz == 0;
        if (ladoNorte == abreNorte || extra) {
            int i = ladoNorte ? lx : lz;
            return i < 2 || i > 5;
        }
        return true;
    }

    @Override
    public Chunk generateChunk(int cx, int cz) {
        ChunkPrimer c = new ChunkPrimer();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int wx = cx * 16 + x;
                int wz = cz * 16 + z;
                                if (salaEm(wx, wz) == 6) coluna(c, x, z, 60, 63, Registro.PAPEL.getDefaultState()); // so o fosso da Room 6 tem paredes
                c.setBlockState(x, 64, z, Registro.CARPETE.getDefaultState());
                c.setBlockState(x, 69, z, Registro.TETO.getDefaultState());
                if (lampada(wx, wz)) c.setBlockState(x, 69, z, Registro.LAMPADA.getDefaultState());
                if (parede(wx, wz)) {
                    for (int y = 65; y <= 68; y++) c.setBlockState(x, y, z, Registro.PAPEL.getDefaultState());
                }
                int t = salaEm(wx, wz);
                if (t != 0) decorarSala(c, x, z, t);
                sombrear(c, x, z, escuridao(wx, wz));
                if (t == 9) salaNove(c, x, z);
                elevador(c, x, z, wx, wz);
            }
        }
        Chunk chunk = new Chunk(mundo, c, cx, cz);
        Arrays.fill(chunk.getBiomeArray(), (byte) Biome.getIdForBiome(Registro.BIOMA));
        chunk.generateSkylightMap();
        return chunk;
    }

    private boolean lampada(int x, int z) {
        if (Math.floorMod(x, 8) != 4 || Math.floorMod(z, 8) != 4) return false;
        // algumas lampadas simplesmente falharam
        return sorteio(x, z, 11).nextFloat() >= 0.12F;
    }

    /** Elevador em X=0 Z=0: cabine montada com pecas 3D, frente (sul) aberta. */
    private void elevador(ChunkPrimer c, int x, int z, int wx, int wz) {
        if (Math.abs(wx) > 2 || Math.abs(wz) > 2) return;
        boolean lateral = Math.abs(wx) == 2;
        if (wz == 2) {
            if (lateral) {
                EnumFacing f = wx < 0 ? EnumFacing.SOUTH : EnumFacing.NORTH;
                for (int y = 65; y <= 68; y++) c.setBlockState(x, y, z, peca(Registro.ELEV_PORTA, f));
            } else {
                c.setBlockState(x, 68, z, peca(Registro.ELEV_LETREIRO, EnumFacing.SOUTH));
                net.minecraft.block.Block porta = wx < 0 ? Registro.PORTA_ESQ : wx > 0 ? Registro.PORTA_DIR : Registro.PORTA_MEIO;
                for (int y = 65; y <= 67; y++) c.setBlockState(x, y, z, porta.getDefaultState());
            }
            return;
        }
        if (lateral || wz == -2) {
            EnumFacing f = wz == -2 ? EnumFacing.SOUTH : wx < 0 ? EnumFacing.EAST : EnumFacing.WEST;
            c.setBlockState(x, 65, z, peca(Registro.ELEV_CORRIMAO, f));
            c.setBlockState(x, 66, z, peca(wx == 2 && wz == 1 ? Registro.ELEV_PAINEL : Registro.ELEV_PAREDE, f));
            c.setBlockState(x, 67, z, peca(Registro.ELEV_PAREDE, f));
            c.setBlockState(x, 68, z, peca(Registro.ELEV_PAREDE, f));
        } else {
            c.setBlockState(x, 64, z, Registro.ELEVADOR.getDefaultState());
            if (wx == 0 && wz == 0) c.setBlockState(x, 69, z, Registro.LAMPADA.getDefaultState());
        }
    }

    private static net.minecraft.block.state.IBlockState peca(net.minecraft.block.Block b, EnumFacing f) {
        return b.getDefaultState().withProperty(BlockHorizontal.FACING, f);
    }

    /** Chance por chunk de cada escrita, na ordem de Registro.PAREDES. */
    private static final float[] CHANCES = {0.35F / 8, 0.25F / 8, 0.20F / 8, 0.15F / 8, 0.05F / 8, 0.01F / 8, 0.01F / 8, 0.001F / 12};
    private static final float CHANCE_SETA = 0.35F / 8;

    /** Cola um desenho numa parede do chunk. tipo -1 = seta para X=0 Z=0. */
    private void escrever(int cx, int cz, Random r, int tipo) {
        boolean largo = tipo >= 0;
        for (int tentativa = 0; tentativa < (tipo == 12 ? 400 : 80); tentativa++) {
            BlockPos p = new BlockPos(cx * 16 + 2 + r.nextInt(12), 66, cz * 16 + 2 + r.nextInt(12));
            EnumFacing f = EnumFacing.byHorizontalIndex(r.nextInt(4));
            EnumFacing direita = f.getOpposite().rotateY();
            if (!livreComParede(p, f) || (largo && !livreComParede(p.offset(direita), f))) continue;
            if (tipo == 12 && escuridao(p.getX(), p.getZ()) < 2) continue;
            int indice = tipo;
            if (tipo < 0) {
                BlockPos d = new BlockPos(0, 0, 0).offset(direita);
                double lado = -p.getX() * d.getX() - p.getZ() * d.getZ();
                BlockPos frente = new BlockPos(0, 0, 0).offset(f.getOpposite());
                double adiante = -p.getX() * frente.getX() - p.getZ() * frente.getZ();
                if (Math.abs(lado) >= 8) indice = lado > 0 ? 8 : 9; // direita ou esquerda
                else indice = adiante > 0 ? 10 : 11;                // em frente ou para tras
            }
            mundo.setBlockState(p, Registro.PAREDES[indice].getDefaultState().withProperty(BlockHorizontal.FACING, f), 2);
            return;
        }
    }

    private boolean livreComParede(BlockPos p, EnumFacing f) {
        BlockPos atras = p.offset(f.getOpposite());
        return !parede(p.getX(), p.getZ()) && parede(atras.getX(), atras.getZ()) && mundo.isAirBlock(p) && !mundo.isAirBlock(atras);
    }

    @Override
    public void populate(int cx, int cz) {
        Random r = sorteio(cx, cz, 2);
        Random escritas = sorteio(cx, cz, 4);
        for (int i = 0; i < CHANCES.length; i++) {
            if (escritas.nextFloat() < CHANCES[i]) escrever(cx, cz, escritas, i);
        }
        if (escritas.nextFloat() < CHANCE_SETA) escrever(cx, cz, escritas, -1);
        if (escritas.nextFloat() < 0.10F / 12) escrever(cx, cz, escritas, 13);
        // Level 1: 30% dos chunks com area escura
        if (escuridao(cx * 16 + 8, cz * 16 + 8) >= 2 && escritas.nextFloat() < 0.30F) escrever(cx, cz, escritas, 12);
        // Sangue no chao: em media uma mancha a cada 6 chunks
        if (r.nextInt(6) == 0) {
            BlockPos mancha = new BlockPos(cx * 16 + 2 + r.nextInt(12), 65, cz * 16 + 2 + r.nextInt(12));
            if (!parede(mancha.getX(), mancha.getZ()) && mundo.isAirBlock(mancha) && !mundo.isAirBlock(mancha.down())
                    && (Math.abs(mancha.getX()) > 7 || Math.abs(mancha.getZ()) > 7)) {
                mundo.setBlockState(mancha, Registro.SANGUE.getDefaultState(), 2);
            }
        }
        if (r.nextInt(20) == 0) {
            BlockPos p = canto(cx, cz, r);
            if (p != null) mundo.setBlockState(p, Registro.BONECA.getStateFromMeta(r.nextInt(4)), 2);
        }
        if (r.nextInt(5) == 0) {
            BlockPos p = canto(cx, cz, r);
            if (p != null && mundo.isAirBlock(p)) bau(p, r);
        }
        if (r.nextInt(8) == 0) {
            BlockPos p = canto(cx, cz, r);
            if (p != null && mundo.isAirBlock(p)) bauDeRecursos(p, r);
        }
    }

    private static ItemStack gasto(Item item, Random r) {
        ItemStack s = new ItemStack(item);
        s.setItemDamage((int) (s.getMaxDamage() * (0.4F + r.nextFloat() * 0.5F)));
        return s;
    }

    private static Item um(Random r, Item... opcoes) {
        return opcoes[r.nextInt(opcoes.length)];
    }

    private void bauDeRecursos(BlockPos p, Random r) {
        mundo.setBlockState(p, Blocks.CHEST.getDefaultState(), 2);
        TileEntity t = mundo.getTileEntity(p);
        if (!(t instanceof TileEntityChest)) return;
        List<ItemStack> itens = new ArrayList<>();
        // alta (70%)
        if (r.nextFloat() < 0.7F) itens.add(new ItemStack(Items.ROTTEN_FLESH, 1 + r.nextInt(5)));
        if (r.nextFloat() < 0.7F) itens.add(new ItemStack(um(r, Items.CARROT, Items.POTATO), 1 + r.nextInt(4)));
        // media (35%)
        if (r.nextFloat() < 0.35F) itens.add(new ItemStack(um(r, Items.BEEF, Items.MUTTON, Items.CHICKEN), 1 + r.nextInt(3)));
        if (r.nextFloat() < 0.35F) itens.add(new ItemStack(Items.SPIDER_EYE, 1 + r.nextInt(2)));
        // baixa (12%)
        if (r.nextFloat() < 0.12F) itens.add(new ItemStack(um(r, Items.COOKED_BEEF, Items.COOKED_MUTTON, Items.COOKED_CHICKEN), 1 + r.nextInt(2)));
        if (r.nextFloat() < 0.12F) {
            itens.add(gasto(um(r, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE), r));
            if (r.nextBoolean()) itens.add(gasto(um(r, Items.IRON_LEGGINGS, Items.IRON_BOOTS, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS), r));
        }
        // muito baixa (4%)
        if (r.nextFloat() < 0.04F) itens.add(gasto(um(r, Items.STONE_SWORD, Items.IRON_SWORD, Items.STONE_AXE, Items.IRON_AXE, Items.BOW, Registro.CANO), r));
        // 1%
        if (r.nextInt(100) == 0) {
            for (Item i : new Item[]{Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS}) {
                itens.add(new ItemStack(i));
            }
        }
        TileEntityChest bau = (TileEntityChest) t;
        for (ItemStack s : itens) {
            int vaga = r.nextInt(27);
            while (!bau.getStackInSlot(vaga).isEmpty()) vaga = (vaga + 1) % 27;
            bau.setInventorySlotContents(vaga, s);
        }
    }

    /** Um ponto livre com parede em dois lados (canto), dentro do chunk. */
    private BlockPos canto(int cx, int cz, Random r) {
        List<BlockPos> cantos = new ArrayList<>();
        for (int x = cx * 16 + 1; x < cx * 16 + 15; x++) {
            for (int z = cz * 16 + 1; z < cz * 16 + 15; z++) {
                if (Math.abs(x) <= 7 && Math.abs(z) <= 7) continue;
                if (!parede(x, z) && !mundo.isAirBlock(new BlockPos(x, 64, z)) && (parede(x - 1, z) || parede(x + 1, z)) && (parede(x, z - 1) || parede(x, z + 1))) {
                    cantos.add(new BlockPos(x, 65, z));
                }
            }
        }
        return cantos.isEmpty() ? null : cantos.get(r.nextInt(cantos.size()));
    }

    private void bau(BlockPos p, Random r) {
        mundo.setBlockState(p, Blocks.CHEST.getDefaultState(), 2);
        TileEntity t = mundo.getTileEntity(p);
        if (t instanceof TileEntityChest) {
            TileEntityChest bau = (TileEntityChest) t;
            bau.setInventorySlotContents(11, new ItemStack(Items.IRON_NUGGET, 2 + r.nextInt(3)));
            bau.setInventorySlotContents(13, new ItemStack(Items.STICK, 2 + r.nextInt(5)));
            bau.setInventorySlotContents(15, new ItemStack(Blocks.CRAFTING_TABLE));
        }
    }

    @Override public boolean generateStructures(Chunk c, int x, int z) { return false; }
    @Override public List<Biome.SpawnListEntry> getPossibleCreatures(EnumCreatureType t, BlockPos p) { return Registro.BIOMA.getSpawnableList(t); }
    @Override public BlockPos getNearestStructurePos(World w, String nome, BlockPos p, boolean b) { return null; }
    @Override public void recreateStructures(Chunk c, int x, int z) {}
    @Override public boolean isInsideStructure(World w, String nome, BlockPos p) { return false; }
}
