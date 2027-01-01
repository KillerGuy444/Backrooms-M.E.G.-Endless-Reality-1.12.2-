package br.nivelzero;

import net.minecraft.advancements.Advancement;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

@Mod.EventBusSubscriber(modid = NivelZero.ID)
public class Conquistas {
    public static void dar(EntityPlayerMP p, String nome) {
        // a raiz da o nome "Backrooms" a aba
        Advancement raiz = p.getServer().getAdvancementManager().getAdvancement(new ResourceLocation(NivelZero.ID, "raiz"));
        if (raiz != null && !p.getAdvancements().getProgress(raiz).isDone()) p.getAdvancements().grantCriterion(raiz, "c");
        Advancement a = p.getServer().getAdvancementManager().getAdvancement(new ResourceLocation(NivelZero.ID, nome));
        if (a == null || p.getAdvancements().getProgress(a).isDone()) return;
        p.getAdvancements().grantCriterion(a, "c");
        NivelZero.REDE.sendTo(new PacoteConquista(nome), p);
        anunciar(p, nome);
        if (!nome.equals("tudo")) verificarTudo(p);
    }

    /** Mensagem no chat com o nome em amarelo escuro (o chat so aceita as 16 cores do jogo). */
    private static void anunciar(EntityPlayerMP p, String nome) {
        if (!p.world.getGameRules().getBoolean("announceAdvancements")) return;
        ITextComponent titulo = new TextComponentString("[")
                .appendSibling(new TextComponentTranslation("backroomsmeg.conquista." + nome))
                .appendText("]");
        titulo.getStyle().setColor(TextFormatting.GOLD);
        p.getServer().getPlayerList().sendMessage(new TextComponentTranslation("chat.type.advancement.task", p.getDisplayName(), titulo));
    }

    private static final String[] TODAS = {"level0", "cacador", "garras", "boneca", "louise", "julius", "saida", "morte", "cano", "onde", "cama", "amigo", "sangue", "medo", "veneno", "feitico"};

    private static void verificarTudo(EntityPlayerMP p) {
        for (String n : TODAS) {
            Advancement a = p.getServer().getAdvancementManager().getAdvancement(new ResourceLocation(NivelZero.ID, n));
            if (a == null || !p.getAdvancements().getProgress(a).isDone()) return;
        }
        dar(p, "tudo");
    }

    @SubscribeEvent
    public static void morreu(LivingDeathEvent e) {
        if (e.getEntityLiving() instanceof EntityPlayerMP && e.getEntityLiving().dimension == NivelZero.DIM) {
            net.minecraft.nbt.NBTTagCompound d = e.getEntityLiving().getEntityData();
            d.setInteger("nz_mortes", d.getInteger("nz_mortes") + 1);
            dar((EntityPlayerMP) e.getEntityLiving(), "morte");
        }
        net.minecraft.entity.Entity autor = e.getSource().getTrueSource();
        if (e.getEntityLiving() instanceof EntityPlayerMP) {
            net.minecraft.util.SoundEvent som = autor instanceof EntidadeBacteria ? Registro.MORTE_BACTERIA
                    : autor instanceof EntidadeLadrao ? Registro.MORTE_LADRAO
                    : autor instanceof EntidadeVermezinho ? Registro.MORTE_VERME : null;
            if (som != null) {
                e.getEntityLiving().world.playSound(null, e.getEntityLiving().getPosition(), som,
                        net.minecraft.util.SoundCategory.HOSTILE, 0.9F, 1.0F);
            }
        }
        if (e.getEntityLiving() instanceof EntidadeLadrao && autor instanceof EntityPlayerMP) {
            dar((EntityPlayerMP) autor, "amigo");
        }
        if (e.getEntityLiving() instanceof EntidadeBacteria && autor instanceof EntityPlayerMP
                && ((EntityPlayerMP) autor).getHeldItemMainhand().getItem() == Registro.GARRA) {
            dar((EntityPlayerMP) autor, "veneno");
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
        if (p instanceof EntityPlayerMP && e.crafting.getItem() == Registro.CANO) {
            dar((EntityPlayerMP) p, "cano");
        }
    }
}
