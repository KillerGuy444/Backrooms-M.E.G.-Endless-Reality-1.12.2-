package br.nivelzero;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

public class ItemFio extends Item {
    public ItemFio() {
        setRegistryName(NivelZero.ID, "fio_bacteria");
        setTranslationKey(NivelZero.ID + ".fio_bacteria");
        setCreativeTab(CreativeTabs.MATERIALS);
    }
}
