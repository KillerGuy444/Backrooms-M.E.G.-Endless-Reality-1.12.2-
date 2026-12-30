package br.nivelzero;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = NivelZero.ID, value = Side.CLIENT)
public class Cliente {
    private static int ticks;
    private static int tipo;
    private static int idade;

    public static void receber(final int t, final int novoTipo) {
        Minecraft.getMinecraft().addScheduledTask(() -> {
            if (ticks <= 0) idade = 0;
            ticks = t;
            tipo = novoTipo;
        });
    }

    @SubscribeEvent
    public static void modelos(ModelRegistryEvent e) {
        for (Block b : new Block[]{Registro.CARPETE, Registro.PAPEL, Registro.DESCASCADO, Registro.TETO, Registro.LAMPADA, Registro.BONECA}) {
            modelo(Item.getItemFromBlock(b));
        }
        modelo(Registro.CANO);
        RenderingRegistry.registerEntityRenderingHandler(EntidadeVermezinho.class, RenderVermezinho::new);
    }

    private static void modelo(Item i) {
        ModelLoader.setCustomModelResourceLocation(i, 0, new ModelResourceLocation(i.getRegistryName(), "inventory"));
    }

    @SubscribeEvent
    public static void musica(PlaySoundEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player != null && mc.player.dimension == NivelZero.DIM && e.getSound().getCategory() == SoundCategory.MUSIC) {
            e.setResultSound(null);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (e.phase != TickEvent.Phase.END || mc.isGamePaused()) return;
        if (mc.player == null) { ticks = 0; return; }
        if (ticks <= 0) return;
        ticks--;
        idade++;
        if (tipo == 0) {
            if (idade == 30) mc.player.playSound(SoundEvents.BLOCK_WOODEN_DOOR_CLOSE, 1.0F, 0.6F);
            if (idade == 100) mc.player.playSound(SoundEvents.BLOCK_GLASS_BREAK, 0.8F, 0.7F);
        } else {
            if (idade == 50) mc.player.playSound(SoundEvents.BLOCK_WOODEN_DOOR_OPEN, 1.0F, 0.7F);
            if (idade > 60 && idade % 12 == 0) mc.player.playSound(SoundEvents.BLOCK_NOTE_BASEDRUM, 1.0F, 0.5F);
        }
    }

    @SubscribeEvent
    public static void desenhar(RenderGameOverlayEvent.Post e) {
        if (ticks <= 0 || e.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        int w = e.getResolution().getScaledWidth();
        int h = e.getResolution().getScaledHeight();
        int cx = w / 2;
        int tremor = idade % 4 < 2 ? 1 : -1;
        Gui.drawRect(0, 0, w, h, 0xEE0B0908);
        if (tipo == 0) {
            // Cozinha apagada: sombra que cresce, mesa e cadeira vazia. Nenhuma agressao e mostrada.
            int altura = Math.min(h - 40, 40 + idade);
            Gui.drawRect(cx - 30 + tremor, h - altura, cx + 30 + tremor, h, 0xFF000000);
            Gui.drawRect(cx - 16 + tremor, h - altura - 24, cx + 16 + tremor, h - altura, 0xFF000000);
            Gui.drawRect(cx - 110, h - 70, cx - 40, h - 62, 0xFF4A3525);
            Gui.drawRect(cx - 104, h - 62, cx - 98, h - 20, 0xFF4A3525);
            Gui.drawRect(cx - 52, h - 62, cx - 46, h - 20, 0xFF4A3525);
            Gui.drawRect(cx + 70, h - 90, cx + 76, h - 20, 0xFF3A2A1E);
            Gui.drawRect(cx + 70, h - 52, cx + 104, h - 46, 0xFF3A2A1E);
            if (ticks < 50) {
                Gui.drawRect(cx - 82, h - 34, cx - 66, h - 14, 0xFFC9788A);
                Gui.drawRect(cx - 80, h - 48, cx - 68, h - 34, 0xFFD9C3A0);
                texto("nivelzero.louise.boneca", cx, h / 3, 0xFFD0DA);
            } else {
                if (idade % 40 < 3) Gui.drawRect(0, 0, w, h, 0xFF000000);
                if (idade > 40) texto("nivelzero.louise.pai", cx + tremor * 2, h / 4, 0xAA3333);
            }
        } else {
            // Quarto escuro: o monitor esta de costas; so existe a luz. Depois a porta abre.
            Gui.drawRect(cx - 120, h - 90, cx - 56, h - 46, 0x55FFFFFF);
            Gui.drawRect(cx - 112, h - 86, cx - 64, h - 52, 0xFF202226);
            Gui.drawRect(cx - 92, h - 52, cx - 84, h - 34, 0xFF202226);
            int fresta = Math.max(0, Math.min(50, (idade - 50) * 2));
            Gui.drawRect(cx + 30, h - 160, cx + 30 + fresta, h - 20, 0xFFE8D9A0);
            if (fresta >= 40) {
                Gui.drawRect(cx + 44, h - 120, cx + 66, h - 20, 0xFF000000);
                Gui.drawRect(cx + 48, h - 140, cx + 62, h - 120, 0xFF000000);
                texto("nivelzero.julius.mae", cx, h / 4, 0xEEEEEE);
            }
            if (idade > 100) {
                for (int i = 1; i <= 2; i++) {
                    Gui.drawRect(cx + 30 + i * 80, h - 150, cx + 60 + i * 80, h - 20, 0x66E8D9A0);
                }
            }
        }
    }

    private static void texto(String chave, int cx, int y, int cor) {
        Minecraft mc = Minecraft.getMinecraft();
        String s = I18n.format(chave);
        mc.fontRenderer.drawStringWithShadow(s, cx - mc.fontRenderer.getStringWidth(s) / 2, y, cor);
    }
}
