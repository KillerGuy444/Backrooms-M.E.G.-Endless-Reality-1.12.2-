package br.nivelzero;

import com.google.common.collect.Multimap;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** 6 de dano e velocidade de ataque 3. */
public class ItemGarra extends Item {
    public ItemGarra() {
        setRegistryName(NivelZero.ID, "garra_bacteria");
        setTranslationKey(NivelZero.ID + ".garra_bacteria");
        setCreativeTab(CreativeTabs.COMBAT);
        setMaxStackSize(1);
        setMaxDamage(250);
        setFull3D();
    }

    @Override
    public Multimap<String, AttributeModifier> getItemAttributeModifiers(EntityEquipmentSlot slot) {
        Multimap<String, AttributeModifier> m = super.getItemAttributeModifiers(slot);
        if (slot == EntityEquipmentSlot.MAINHAND) {
            m.put(SharedMonsterAttributes.ATTACK_DAMAGE.getName(), new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "Garra", 5.0, 0));
            m.put(SharedMonsterAttributes.ATTACK_SPEED.getName(), new AttributeModifier(ATTACK_SPEED_MODIFIER, "Garra", -1.0, 0));
        }
        return m;
    }

    @Override
    public boolean hitEntity(ItemStack s, EntityLivingBase alvo, EntityLivingBase quem) {
        s.damageItem(1, quem);
        return true;
    }

    @Override
    public boolean getIsRepairable(ItemStack s, ItemStack material) {
        return material.getItem() == Registro.FIO;
    }
}
