package br.nivelzero;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;

public class BlocoBase extends Block {
    public BlocoBase(String nome, Material m, SoundType som) {
        super(m);
        setRegistryName(NivelZero.ID, nome);
        setUnlocalizedName(NivelZero.ID + "." + nome);
        setCreativeTab(CreativeTabs.DECORATIONS);
        setHardness(1.5F);
        setSoundType(som);
    }
}
