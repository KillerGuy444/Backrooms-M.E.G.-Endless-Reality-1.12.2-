package br.nivelzero;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

/** Porta de correr do elevador: estagio 0 fechada, 5 aberta. */
public class BlocoPorta extends BlocoBase {
    public static final PropertyInteger ESTAGIO = PropertyInteger.create("estagio", 0, 5);

    public BlocoPorta(String nome) {
        super(nome, Material.IRON, SoundType.METAL);
        setDefaultState(blockState.getBaseState().withProperty(ESTAGIO, 0));
    }

    @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, new IProperty[]{ESTAGIO}); }
    @Override public IBlockState getStateFromMeta(int meta) { return getDefaultState().withProperty(ESTAGIO, Math.min(5, meta)); }
    @Override public int getMetaFromState(IBlockState s) { return s.getValue(ESTAGIO); }
    @Override public boolean isOpaqueCube(IBlockState s) { return false; }
    @Override public boolean isFullCube(IBlockState s) { return false; }
    @Override public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) { return new AxisAlignedBB(0, 0, 0.375, 1, 1, 0.625); }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) {
        return s.getValue(ESTAGIO) >= 5 ? NULL_AABB : getBoundingBox(s, w, p);
    }
}
