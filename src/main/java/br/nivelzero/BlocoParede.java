package br.nivelzero;

import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** Desenho preto colado na parede. Herda de BlockBush para ter fundo transparente e nao ter colisao. */
public class BlocoParede extends BlockBush {
    public BlocoParede(String nome) {
        super(Material.CIRCUITS);
        setRegistryName(NivelZero.ID, nome);
        setTranslationKey(NivelZero.ID + "." + nome);
        setDefaultState(blockState.getBaseState().withProperty(BlockHorizontal.FACING, EnumFacing.NORTH));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, new IProperty[]{BlockHorizontal.FACING});
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(BlockHorizontal.FACING, EnumFacing.byHorizontalIndex(meta & 3));
    }

    @Override
    public int getMetaFromState(IBlockState s) {
        return s.getValue(BlockHorizontal.FACING).getHorizontalIndex();
    }

    public boolean canBlockStay(World w, BlockPos p, IBlockState s) {
        return true;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) {
        EnumFacing f = s.getValue(BlockHorizontal.FACING);
        if (f == EnumFacing.NORTH) return new AxisAlignedBB(0, 0, 0.95, 1, 1, 1);
        if (f == EnumFacing.SOUTH) return new AxisAlignedBB(0, 0, 0, 1, 1, 0.05);
        if (f == EnumFacing.WEST) return new AxisAlignedBB(0.95, 0, 0, 1, 1, 1);
        return new AxisAlignedBB(0, 0, 0, 0.05, 1, 1);
    }
}
