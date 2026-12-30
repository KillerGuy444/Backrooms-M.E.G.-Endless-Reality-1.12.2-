package br.nivelzero;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockHorizontal;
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
                if (lampada(wx, wz)) c.setBlockState(x, 69, z, Registro.LAMPADA_TETO.getDefaultState());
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
            if (wx == 0 && wz == 0) c.setBlockState(x, 69, z, Registro.LAMPADA_TETO.getDefaultState());
        }
    }

    private static net.minecraft.block.state.IBlockState peca(net.minecraft.block.Block b, EnumFacing f) {
        return b.getDefaultState().withProperty(BlockHorizontal.FACING, f);
    }

    /** Chance por chunk de cada escrita, na ordem de Registro.PAREDES. */
    private static final float[] CHANCES = {0.10F / 8, 0.05F / 8, 0.01F / 8, 0.015F / 8, 0.005F / 8, 0.001F / 8, 0.001F / 8, 0.0001F / 12};
    private static final float CHANCE_SETA = 0.10F / 8;

    /** Cola um desenho numa parede do chunk. tipo -1 = seta para X=0 Z=0. */
    private void escrever(int cx, int cz, Random r, int tipo) {
        boolean largo = tipo >= 0;
        for (int tentativa = 0; tentativa < 80; tentativa++) {
            BlockPos p = new BlockPos(cx * 16 + 2 + r.nextInt(12), 66, cz * 16 + 2 + r.nextInt(12));
            EnumFacing f = EnumFacing.byHorizontalIndex(r.nextInt(4));
            EnumFacing direita = f.getOpposite().rotateY();
            if (!livreComParede(p, f) || (largo && !livreComParede(p.offset(direita), f))) continue;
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
        return !parede(p.getX(), p.getZ()) && parede(atras.getX(), atras.getZ()) && mundo.isAirBlock(p);
    }

    @Override
    public void populate(int cx, int cz) {
        Random r = sorteio(cx, cz, 2);
        Random escritas = sorteio(cx, cz, 4);
        for (int i = 0; i < CHANCES.length; i++) {
            if (escritas.nextFloat() < CHANCES[i] * 1.2F) escrever(cx, cz, escritas, i);
        }
        if (escritas.nextFloat() < CHANCE_SETA) escrever(cx, cz, escritas, -1);
        // Sangue no chao: em media uma mancha a cada 6 chunks
        if (r.nextInt(6) == 0) {
            BlockPos mancha = new BlockPos(cx * 16 + 2 + r.nextInt(12), 65, cz * 16 + 2 + r.nextInt(12));
            if (!parede(mancha.getX(), mancha.getZ()) && mundo.isAirBlock(mancha)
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
                if (!parede(x, z) && (parede(x - 1, z) || parede(x + 1, z)) && (parede(x, z - 1) || parede(x, z + 1))) {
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
