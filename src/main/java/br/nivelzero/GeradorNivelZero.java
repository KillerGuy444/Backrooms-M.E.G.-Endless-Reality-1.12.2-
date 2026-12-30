package br.nivelzero;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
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

    private boolean parede(int x, int z) {
        if (Math.abs(x) <= 7 && Math.abs(z) <= 7) return false; // area do elevador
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
                c.setBlockState(x, 63, z, Blocks.BEDROCK.getDefaultState());
                c.setBlockState(x, 64, z, Registro.CARPETE.getDefaultState());
                c.setBlockState(x, 69, z, Registro.TETO.getDefaultState());
                if (lampada(wx, wz)) c.setBlockState(x, 69, z, Registro.LAMPADA.getDefaultState());
                if (parede(wx, wz)) {
                    for (int y = 65; y <= 68; y++) c.setBlockState(x, y, z, Registro.PAPEL.getDefaultState());
                }
                elevador(c, x, z, wx, wz);
            }
        }
        Chunk chunk = new Chunk(mundo, c, cx, cz);
        Arrays.fill(chunk.getBiomeArray(), (byte) Biome.getIdForBiome(Registro.BIOMA));
        chunk.generateSkylightMap();
        return chunk;
    }

    private boolean lampada(int x, int z) {
        int lx = Math.floorMod(x, 8);
        return (lx == 3 || lx == 4) && Math.floorMod(z, 8) == 4;
    }

    /** Elevador em X=0 Z=0: cabine de ferro 5x5 com a frente (sul) aberta. */
    private void elevador(ChunkPrimer c, int x, int z, int wx, int wz) {
        if (Math.abs(wx) > 2 || Math.abs(wz) > 2) return;
        boolean borda = Math.abs(wx) == 2 || wz == -2;
        if (borda) {
            for (int y = 65; y <= 68; y++) c.setBlockState(x, y, z, Blocks.IRON_BLOCK.getDefaultState());
        } else if (wz < 2) {
            c.setBlockState(x, 64, z, Registro.ELEVADOR.getDefaultState());
            if (wx == 0 && wz == 0) c.setBlockState(x, 69, z, Registro.LAMPADA.getDefaultState());
        }
    }

    @Override
    public void populate(int cx, int cz) {
        Random r = sorteio(cx, cz, 2);
        for (int x = 3; x < 16; x += 8) {
            for (int z = 4; z < 16; z += 8) {
                mundo.checkLight(new BlockPos(cx * 16 + x, 69, cz * 16 + z));
            }
        }
        // Boneca: em media uma a cada 8 chunks; um terco delas vem com bau
        if (r.nextInt(8) == 0) {
            BlockPos p = new BlockPos(cx * 16 + 12, 65, cz * 16 + 12);
            if (mundo.isAirBlock(p)) {
                mundo.setBlockState(p, Registro.BONECA.getStateFromMeta(r.nextInt(4)), 2);
                if (r.nextInt(3) == 0) bau(p.east(), r);
            }
        }
        // Vermezinho: em media um a cada 4 chunks
        if (r.nextInt(4) == 0) {
            BlockPos p = new BlockPos(cx * 16 + 4, 65, cz * 16 + 12);
            if (Math.abs(p.getX()) > 16 || Math.abs(p.getZ()) > 16) {
                EntidadeVermezinho v = new EntidadeVermezinho(mundo);
                v.setLocationAndAngles(p.getX() + 0.5, 65, p.getZ() + 0.5, r.nextFloat() * 360F, 0);
                v.enablePersistence();
                mundo.spawnEntity(v);
            }
        }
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
