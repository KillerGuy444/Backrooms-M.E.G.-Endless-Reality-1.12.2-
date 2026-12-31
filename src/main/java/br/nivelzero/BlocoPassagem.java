package br.nivelzero;

import java.util.Random;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

/** Fenda fina e escura: atravesse para entrar no Nivel 0. */
public class BlocoPassagem extends BlocoBase {
    public BlocoPassagem() {
        super("passagem", Material.CLOTH, SoundType.CLOTH);
        setLightLevel(0.6F);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState s, World w, BlockPos p, Random r) {
        for (int i = 0; i < 2; i++) {
            // em particulas de redstone, os tres ultimos valores sao a cor
            w.spawnParticle(EnumParticleTypes.REDSTONE, p.getX() + r.nextDouble(), p.getY() + r.nextDouble(),
                    p.getZ() + 0.2 + r.nextDouble() * 0.6, 1.0D, 0.85D, 0.05D);
        }
        if (r.nextInt(3) == 0) {
            w.playSound(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, Registro.FALHA, SoundCategory.BLOCKS, 0.7F, 0.8F + r.nextFloat() * 0.4F, false);
        }
    }

    @Override public boolean isOpaqueCube(IBlockState s) { return false; }
    @Override public boolean isFullCube(IBlockState s) { return false; }
    @Override public BlockFaceShape getBlockFaceShape(IBlockAccess w, IBlockState s, BlockPos p, EnumFacing f) { return BlockFaceShape.UNDEFINED; }
    @Override public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) { return new AxisAlignedBB(0, 0, 0.4375, 1, 1, 0.5625); }
    @Override public AxisAlignedBB getCollisionBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) { return NULL_AABB; }
}
