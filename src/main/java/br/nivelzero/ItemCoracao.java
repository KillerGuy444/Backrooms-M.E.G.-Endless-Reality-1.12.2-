package br.nivelzero;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class ItemCoracao extends ItemFood {
    public ItemCoracao() {
        super(4, 0.6F, false);
        setRegistryName(NivelZero.ID, "coracao_bacteria");
        setTranslationKey(NivelZero.ID + ".coracao_bacteria");
        setCreativeTab(CreativeTabs.FOOD);
        setAlwaysEdible();
    }

    @Override
    protected void onFoodEaten(ItemStack s, World w, EntityPlayer p) {
        if (w.isRemote) return;
        p.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 100, 0));
        p.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 200, 1));
    }
}
