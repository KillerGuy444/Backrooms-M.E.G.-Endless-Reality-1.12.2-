package br.nivelzero;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import net.minecraftforge.common.util.EnumHelper;

/** Peitoral de pele: ao ser vestido, da 5 segundos de invisibilidade. */
public class ItemManto extends ItemArmor {
    private static final ArmorMaterial PELE = EnumHelper.addArmorMaterial("backroomsmeg_pele", "backroomsmeg:pele", 12,
            new int[]{1, 3, 4, 1}, 12, SoundEvents.ITEM_ARMOR_EQUIP_LEATHER, 0.0F);

    public ItemManto() {
        super(PELE, 0, EntityEquipmentSlot.CHEST);
        setRegistryName(NivelZero.ID, "manto_pele");
        setTranslationKey(NivelZero.ID + ".manto_pele");
        setCreativeTab(CreativeTabs.COMBAT);
    }

    @Override
    public void onArmorTick(World w, EntityPlayer p, ItemStack s) {
        if (!w.isRemote && !p.getEntityData().getBoolean("nz_manto")) {
            p.getEntityData().setBoolean("nz_manto", true);
            p.addPotionEffect(new PotionEffect(MobEffects.INVISIBILITY, 100, 0));
            if (p instanceof net.minecraft.entity.player.EntityPlayerMP) Conquistas.dar((net.minecraft.entity.player.EntityPlayerMP) p, "onde");
        }
    }
}
