package br.nivelzero;

import net.minecraft.advancements.Advancement;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

@Mod.EventBusSubscriber(modid = NivelZero.ID)
public class Conquistas {
    public static void dar(EntityPlayerMP p, String nome) {
        Advancement a = p.getServer().getAdvancementManager().getAdvancement(new ResourceLocation(NivelZero.ID, nome));
        if (a == null || p.getAdvancements().getProgress(a).isDone()) return;
        p.getAdvancements().grantCriterion(a, "c");
        NivelZero.REDE.sendTo(new PacoteConquista(nome), p);
    }

    @SubscribeEvent
    public static void morreu(LivingDeathEvent e) {
        if (e.getEntityLiving() instanceof EntityPlayerMP && e.getEntityLiving().dimension == NivelZero.DIM) {
            dar((EntityPlayerMP) e.getEntityLiving(), "morte");
        }
        boolean entidade = e.getEntityLiving() instanceof EntidadeVermezinho || e.getEntityLiving() instanceof EntidadeBacteria
                || e.getEntityLiving() instanceof EntidadeLadrao;
        if (entidade && e.getSource().getTrueSource() instanceof EntityPlayerMP) {
            dar((EntityPlayerMP) e.getSource().getTrueSource(), "cacador");
        }
    }

    @SubscribeEvent
    public static void fabricou(PlayerEvent.ItemCraftedEvent e) {
        EntityPlayer p = e.player;
        if (p instanceof EntityPlayerMP && e.crafting.getItem() == Registro.GARRA) {
            dar((EntityPlayerMP) p, "garras");
        }
    }
}
