package br.nivelzero;

import java.util.Random;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class BlocoLampada extends BlocoBase {
    public BlocoLampada() {
        this("lampada_fluorescente", 1.0F);
    }

    public BlocoLampada(String nome, float luz) {
        super(nome, Material.GLASS, SoundType.GLASS);
        setLightLevel(luz);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState s, World w, BlockPos p, Random r) {
        if (r.nextInt(60) == 0) {
            w.playSound(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, Registro.ZUMBIDO, SoundCategory.BLOCKS, 0.25F, 1.0F, false);
        }
    }
}
