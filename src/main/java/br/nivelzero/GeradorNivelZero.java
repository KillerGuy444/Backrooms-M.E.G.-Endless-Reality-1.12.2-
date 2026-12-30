package br.nivelzero;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.IChunkGenerator;

/** Celulas de 8x8. Toda parede tem passagem, entao nenhuma sala fica fechada. */
public class GeradorNivelZero implements IChunkGenerator {
    private final World mundo;

    public GeradorNivelZero(World w) { mundo = w; }

    private Random sorteio(int a, int b, int sal) {
        Random r = new Random(mundo.getSeed() + a * 341873128712L + b * 132897987541L + sal);
        r.nextInt();
        return r;
    }

    private void parede(ChunkPrimer c, int x0, int z0, boolean eixoX, Random r) {
        if (r.nextFloat() < 0.35F) return;
        int vao = 2 + r.nextInt(3);
        for (int i = 0; i < 8; i++) {
            if (i >= vao && i < vao + 3) continue;
            for (int y = 65; y <= 68; y++) {
                Block b = r.nextFloat() < 0.08F ? Registro.DESCASCADO : Registro.PAPEL;
                c.setBlockState(x0 + (eixoX ? i : 0), y, z0 + (eixoX ? 0 : i), b.getDefaultState());
            }
        }
    }

    @Override
    public Chunk generateChunk(int cx, int cz) {
        ChunkPrimer c = new ChunkPrimer();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                c.setBlockState(x, 63, z, Blocks.BEDROCK.getDefaultState());
                c.setBlockState(x, 64, z, Registro.CARPETE.getDefaultState());
                c.setBlockState(x, 69, z, Registro.TETO.getDefaultState());
            }
        }
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                Random r = sorteio(cx * 2 + i, cz * 2 + j, 1);
                int x = i * 8;
                int z = j * 8;
                parede(c, x, z, true, r);
                parede(c, x, z, false, r);
                if (r.nextFloat() >= 0.03F) {
                    c.setBlockState(x + 3, 69, z + 4, Registro.LAMPADA.getDefaultState());
                    c.setBlockState(x + 4, 69, z + 4, Registro.LAMPADA.getDefaultState());
                }
                if (r.nextFloat() < 0.06F) {
                    for (int y = 65; y <= 68; y++) {
                        c.setBlockState(x + 2, y, z + 2, Registro.PAPEL.getDefaultState());
                        c.setBlockState(x + 6, y, z + 6, Registro.PAPEL.getDefaultState());
                    }
                }
            }
        }
        Chunk chunk = new Chunk(mundo, c, cx, cz);
        Arrays.fill(chunk.getBiomeArray(), (byte) Biome.getIdForBiome(Registro.BIOMA));
        chunk.generateSkylightMap();
        return chunk;
    }

    @Override
    public void populate(int cx, int cz) {
        Random r = sorteio(cx, cz, 2);
        for (int x = 3; x < 16; x += 8) {
            for (int z = 4; z < 16; z += 8) {
                mundo.checkLight(new BlockPos(cx * 16 + x, 69, cz * 16 + z));
            }
        }
        if (r.nextInt(12) == 0) {
            IBlockState boneca = Registro.BONECA.getStateFromMeta(r.nextInt(4));
            mundo.setBlockState(new BlockPos(cx * 16 + 1, 65, cz * 16 + 1), boneca, 2);
        }
        if (r.nextInt(20) == 0) {
            BlockPos p = new BlockPos(cx * 16 + 9, 65, cz * 16 + 9);
            mundo.setBlockState(p, Blocks.CHEST.getDefaultState(), 2);
            TileEntity t = mundo.getTileEntity(p);
            if (t instanceof TileEntityChest) {
                TileEntityChest bau = (TileEntityChest) t;
                bau.setInventorySlotContents(11, new ItemStack(Items.IRON_NUGGET, 2 + r.nextInt(3)));
                bau.setInventorySlotContents(13, new ItemStack(Items.STICK, 2 + r.nextInt(5)));
                bau.setInventorySlotContents(15, new ItemStack(Blocks.CRAFTING_TABLE));
            }
            mundo.setBlockState(p.offset(EnumFacing.EAST), Registro.BONECA.getStateFromMeta(0), 2);
        }
    }

    @Override public boolean generateStructures(Chunk c, int x, int z) { return false; }
    @Override public List<Biome.SpawnListEntry> getPossibleCreatures(EnumCreatureType t, BlockPos p) { return Registro.BIOMA.getSpawnableList(t); }
    @Override public BlockPos getNearestStructurePos(World w, String nome, BlockPos p, boolean b) { return null; }
    @Override public void recreateStructures(Chunk c, int x, int z) {}
    @Override public boolean isInsideStructure(World w, String nome, BlockPos p) { return false; }
}
