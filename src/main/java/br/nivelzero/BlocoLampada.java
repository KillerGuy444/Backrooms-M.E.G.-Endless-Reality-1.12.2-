package br.nivelzero;

import java.util.Random;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Lampada quadrada embutida no teto. */
public class BlocoLampada extends BlocoBase {
    public BlocoLampada() {
        super("lampada_quadrada", Material.GLASS, SoundType.GLASS);
    }

    @Override public boolean isOpaqueCube(IBlockState s) { return false; }
    @Override public boolean isFullCube(IBlockState s) { return false; }

    /** No Nivel 0 a claridade ja vem da dimensao; fora dele a lampada ilumina. */
    @Override
    public int getLightValue(IBlockState s, IBlockAccess w, BlockPos p) {
        return w instanceof World && ((World) w).provider.getDimension() != NivelZero.DIM ? 14 : 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState s, World w, BlockPos p, Random r) {
        if (r.nextInt(60) == 0) {
            w.playSound(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, Registro.ZUMBIDO, SoundCategory.BLOCKS, 0.25F, 1.0F, false);
        }
    }
}
