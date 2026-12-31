package br.nivelzero;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.DimensionType;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.biome.BiomeProviderSingle;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ProvedorNivelZero extends WorldProvider {
    @Override protected void init() { biomeProvider = new BiomeProviderSingle(Registro.BIOMA); }
    @Override public DimensionType getDimensionType() { return NivelZero.TIPO; }
    @Override public IChunkGenerator createChunkGenerator() { return new GeradorNivelZero(world); }
    @Override public boolean isSurfaceWorld() { return false; }
    @Override public boolean canRespawnHere() { return true; }
    @Override public WorldSleepResult canSleepAt(EntityPlayer p, BlockPos pos) { return WorldSleepResult.DENY; }
    @Override public float calculateCelestialAngle(long t, float parcial) { return 0.5F; }

    @Override
    protected void generateLightBrightnessTable() {
        for (int i = 0; i <= 15; i++) lightBrightnessTable[i] = 0.55F + 0.45F * i / 15F;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Vec3d getFogColor(float a, float b) { return new Vec3d(0.02, 0.018, 0.005); }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean doesXZShowFog(int x, int z) { return false; }
}
