package br.nivelzero;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

public class ItemPele extends Item {
    public ItemPele() {
        setRegistryName(NivelZero.ID, "pele_ladrao");
        setTranslationKey(NivelZero.ID + ".pele_ladrao");
        setCreativeTab(CreativeTabs.MATERIALS);
    }
}
