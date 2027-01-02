package br.nivelzero;

import net.minecraft.block.BlockStairs;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;

public class BlocoEscada extends BlockStairs {
    public BlocoEscada(String nome, IBlockState base) {
        super(base);
        setRegistryName(NivelZero.ID, nome);
        setTranslationKey(NivelZero.ID + "." + nome);
        setCreativeTab(CreativeTabs.DECORATIONS);
        useNeighborBrightness = true;
    }
}
