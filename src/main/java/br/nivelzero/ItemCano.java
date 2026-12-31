package br.nivelzero;

import com.google.common.collect.Multimap;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;

public class ItemCano extends Item {
    public ItemCano() {
        setRegistryName(NivelZero.ID, "pedaco_de_cano");
        setTranslationKey(NivelZero.ID + ".pedaco_de_cano");
        setCreativeTab(CreativeTabs.COMBAT);
        setMaxStackSize(1);
        setMaxDamage(131);
        setFull3D();
    }

    @Override
    public Multimap<String, AttributeModifier> getItemAttributeModifiers(EntityEquipmentSlot slot) {
        Multimap<String, AttributeModifier> m = super.getItemAttributeModifiers(slot);
        if (slot == EntityEquipmentSlot.MAINHAND) {
            m.put(SharedMonsterAttributes.ATTACK_DAMAGE.getName(), new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "Cano", 4.5, 0));
            m.put(SharedMonsterAttributes.ATTACK_SPEED.getName(), new AttributeModifier(ATTACK_SPEED_MODIFIER, "Cano", -2.0, 0));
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
        return material.getItem() == Items.IRON_NUGGET;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World w, EntityPlayer p, EnumHand mao) {
        ItemStack s = p.getHeldItem(mao);
        if (!w.isRemote && Ilusoes.ativa(p) && !p.getCooldownTracker().hasCooldown(this)) {
            Ilusoes.encerrar(p);
            if (p instanceof net.minecraft.entity.player.EntityPlayerMP) Conquistas.dar((net.minecraft.entity.player.EntityPlayerMP) p, "medo");
            w.playSound(null, p.getPosition(), Registro.TINIDO, SoundCategory.PLAYERS, 1.0F, 1.0F);
            for (EntidadeVermezinho v : w.getEntitiesWithinAABB(EntidadeVermezinho.class, p.getEntityBoundingBox().grow(4))) {
                v.atordoar(40);
            }
            p.getCooldownTracker().setCooldown(this, 60);
            s.damageItem(10, p);
            return new ActionResult<>(EnumActionResult.SUCCESS, s);
        }
        return new ActionResult<>(EnumActionResult.PASS, s);
    }
}
