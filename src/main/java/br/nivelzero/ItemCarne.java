package br.nivelzero;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class ItemCarne extends ItemFood {
    public ItemCarne() {
        super(3, 0.3F, false);
        setRegistryName(NivelZero.ID, "carne_vermezinho");
        setTranslationKey(NivelZero.ID + ".carne_vermezinho");
        setCreativeTab(CreativeTabs.FOOD);
    }

    @Override
    protected void onFoodEaten(ItemStack s, World w, EntityPlayer p) {
        if (w.isRemote) return;
        p.addPotionEffect(new PotionEffect(MobEffects.HUNGER, 200, 1));
        p.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, 300, 3));
    }
}
