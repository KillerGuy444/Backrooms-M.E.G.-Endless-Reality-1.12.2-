package br.nivelzero;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

public class BlocoPilar extends BlocoBase {
    public BlocoPilar(String nome) {
        super(nome, Material.IRON, SoundType.METAL);
    }

    @Override public boolean isOpaqueCube(IBlockState s) { return false; }
    @Override public boolean isFullCube(IBlockState s) { return false; }
    @Override public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) { return new AxisAlignedBB(0.3125, 0, 0.3125, 0.6875, 1, 0.6875); }
}
