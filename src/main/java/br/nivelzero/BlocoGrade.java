package br.nivelzero;

import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

/** Grade ou apoio preto encostado no lado FACING do bloco. */
public class BlocoGrade extends BlocoBase {
    public BlocoGrade(String nome) {
        super(nome, Material.IRON, SoundType.METAL);
        setDefaultState(blockState.getBaseState().withProperty(BlockHorizontal.FACING, EnumFacing.NORTH));
    }

    @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, new IProperty[]{BlockHorizontal.FACING}); }
    @Override public IBlockState getStateFromMeta(int meta) { return getDefaultState().withProperty(BlockHorizontal.FACING, EnumFacing.byHorizontalIndex(meta & 3)); }
    @Override public int getMetaFromState(IBlockState s) { return s.getValue(BlockHorizontal.FACING).getHorizontalIndex(); }
    @Override public boolean isOpaqueCube(IBlockState s) { return false; }
    @Override public boolean isFullCube(IBlockState s) { return false; }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) {
        EnumFacing f = s.getValue(BlockHorizontal.FACING);
        if (f == EnumFacing.NORTH) return new AxisAlignedBB(0, 0, 0, 1, 1, 0.1875);
        if (f == EnumFacing.SOUTH) return new AxisAlignedBB(0, 0, 0.8125, 1, 1, 1);
        if (f == EnumFacing.WEST) return new AxisAlignedBB(0, 0, 0, 0.1875, 1, 1);
        return new AxisAlignedBB(0.8125, 0, 0, 1, 1, 1);
    }
}
