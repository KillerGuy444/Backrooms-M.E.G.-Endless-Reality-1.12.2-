package br.nivelzero;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class ItemCerebro extends ItemFood {
    public ItemCerebro() {
        super(2, 0.2F, false);
        setRegistryName(NivelZero.ID, "cerebro_ladrao");
        setTranslationKey(NivelZero.ID + ".cerebro_ladrao");
        setCreativeTab(CreativeTabs.FOOD);
        setAlwaysEdible();
    }

    @Override
    protected void onFoodEaten(ItemStack s, World w, EntityPlayer p) {
        if (w.isRemote) return;
        p.addPotionEffect(new PotionEffect(Registro.LOUCURA, 100, 4));
        p.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, 100, 19));
    }
}
