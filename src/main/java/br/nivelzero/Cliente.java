package br.nivelzero;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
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
    private static int golpe;

    public static void receber(final int t, final int novoTipo) {
        Minecraft.getMinecraft().addScheduledTask(() -> {
            if (ticks <= 0) { idade = 0; golpe = 0; }
            ticks = t;
            tipo = novoTipo;
        });
    }

    @SubscribeEvent
    public static void modelos(ModelRegistryEvent e) {
        for (Block b : new Block[]{Registro.CARPETE, Registro.PAPEL, Registro.TETO, Registro.LAMPADA, Registro.LAMPADA_TETO, Registro.BONECA, Registro.ELEVADOR, Registro.PORTAL, Registro.PASSAGEM, Registro.SANGUE, Registro.ELEV_PAREDE, Registro.ELEV_CORRIMAO, Registro.ELEV_PAINEL, Registro.ELEV_PORTA, Registro.ELEV_LETREIRO, Registro.CARPETE_ESCURO, Registro.PAPEL_ESCURO, Registro.PAPEL_RODAPE, Registro.TETO_ESCURO}) {
            modelo(Item.getItemFromBlock(b));
        }
        modelo(Registro.CANO);
        modelo(Registro.CARNE);
        modelo(Registro.CORACAO);
        modelo(Registro.FIO);
        modelo(Registro.GARRA);
        modelo(Registro.PELE);
        modelo(Registro.MANTO);
        RenderingRegistry.registerEntityRenderingHandler(EntidadeLadrao.class, RenderLadrao::new);
        RenderingRegistry.registerEntityRenderingHandler(EntidadeVermezinho.class, RenderVermezinho::new);
        RenderingRegistry.registerEntityRenderingHandler(EntidadeBacteria.class, RenderBacteria::new);
        RenderingRegistry.registerEntityRenderingHandler(EntidadePai.class, m -> new RenderFigura<EntidadePai>(m, "pai", 1.25F));
        RenderingRegistry.registerEntityRenderingHandler(EntidadeMae.class, m -> new RenderFigura<EntidadeMae>(m, "mae", 1.05F));
    }

    private static void modelo(Item i) {
        ModelLoader.setCustomModelResourceLocation(i, 0, new ModelResourceLocation(i.getRegistryName(), "inventory"));
    }

    private static final java.util.Map<String, Long> ULTIMO = new java.util.HashMap<>();

    /** Impede que muitos sons iguais ocupem todos os canais de audio e cortem o resto do jogo. */
    @SubscribeEvent
    public static void limitar(PlaySoundEvent e) {
        net.minecraft.util.ResourceLocation r = e.getSound().getSoundLocation();
        if (!r.toString().startsWith(NivelZero.ID + ":") || r.toString().endsWith(":musica")) return;
        long agora = Minecraft.getSystemTime();
        Long antes = ULTIMO.get(r.toString());
        if (antes != null && agora - antes < 600L) e.setResultSound(null);
        else ULTIMO.put(r.toString(), agora);
    }

    private static int proximoSusto = 600;

    /** Sons raros atras do jogador: passos, batidas e respiracao. */
    @SubscribeEvent
    public static void sustos(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (e.phase != TickEvent.Phase.END || mc.isGamePaused() || mc.player == null || mc.player.dimension != NivelZero.DIM) return;
        if (--proximoSusto > 0) return;
        java.util.Random r = mc.player.getRNG();
        proximoSusto = 600 + r.nextInt(1200);
        net.minecraft.util.SoundEvent[] sons = {Registro.PASSOS, Registro.BATIDA, Registro.RESPIRO};
        double rad = mc.player.rotationYaw * Math.PI / 180;
        double d = 4 + r.nextInt(6);
        mc.world.playSound(mc.player.posX + Math.sin(rad) * d, mc.player.posY + 1, mc.player.posZ - Math.cos(rad) * d,
                sons[r.nextInt(3)], SoundCategory.AMBIENT, 0.8F, 1.0F, false);
    }

    @SubscribeEvent
    public static void corrompida(net.minecraftforge.client.event.GuiScreenEvent.DrawScreenEvent.Post e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!(e.getGui() instanceof net.minecraft.client.gui.GuiGameOver) || mc.player == null || mc.player.dimension != NivelZero.DIM) return;
        // muda o desenho a cada 120 ms
        java.util.Random r = new java.util.Random(Minecraft.getSystemTime() / 120L);
        int w = e.getGui().width;
        int h = e.getGui().height;
        int[] cores = {0x88C9B458, 0x88000000, 0x55FF0040, 0x5500FFE0, 0xAA8A7A2E};
        for (int i = 0; i < 14; i++) {
            int y = r.nextInt(h);
            int x = r.nextInt(w) - 40;
            Gui.drawRect(x, y, x + 20 + r.nextInt(w / 2), y + 1 + r.nextInt(6), cores[r.nextInt(cores.length)]);
        }
        String[] lixo = {"N0_CL1P", "L3V3L 0 ??", "ERR0R SSAM404", "#### ###", "Y0U D13D", "n\u00e3o \u00e9 r3al"};
        for (int i = 0; i < 4; i++) {
            mc.fontRenderer.drawString(lixo[r.nextInt(lixo.length)], r.nextInt(Math.max(1, w - 60)), r.nextInt(h - 10), 0xD8C860);
        }
    }

    @SubscribeEvent
    public static void musica(PlaySoundEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player != null && mc.player.dimension == NivelZero.DIM && e.getSound().getCategory() == SoundCategory.MUSIC) {
            e.setResultSound(null);
        }
    }

    private static EntityMob figura;
    private static final int ID_FIGURA = -73001;

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (e.phase != TickEvent.Phase.END || mc.isGamePaused()) return;
        if (mc.player == null || mc.world == null) { ticks = 0; figura = null; return; }
        if (mc.player.getHealth() <= 0) ticks = 0;
        if (ticks <= 0) { remover(mc); return; }
        ticks--;
        idade++;
        if (figura == null || figura.world != mc.world) aparecer(mc);
        double dx = figura.posX - mc.player.posX;
        double dz = figura.posZ - mc.player.posZ;
        double dist = Math.sqrt(dx * dx + dz * dz);
        if (tipo == 0 && dist > 1.4) {
            // o pai avanca devagar
            figura.setPosition(figura.posX - dx / dist * 0.06, mc.player.posY, figura.posZ - dz / dist * 0.06);
        }
        float giro = (float) (Math.atan2(dz, dx) * 180 / Math.PI) - 90F;
        figura.rotationYaw = figura.rotationYawHead = figura.renderYawOffset = giro + 180F;
        // camera presa em quem apareceu
        double altura = figura.posY + figura.getEyeHeight() - (mc.player.posY + mc.player.getEyeHeight());
        mc.player.rotationYaw = giro;
        mc.player.rotationPitch = (float) -(Math.atan2(altura, Math.max(dist, 0.5)) * 180 / Math.PI);
        if (tipo == 0) {
            if (idade == 5) mc.player.playSound(SoundEvents.BLOCK_WOODEN_DOOR_CLOSE, 1.0F, 0.6F);
            if (idade > 40 && idade % 25 == 0) {
                figura.swingArm(EnumHand.MAIN_HAND);
                mc.player.playSound(SoundEvents.ENTITY_PLAYER_HURT, 1.0F, 0.8F);
                golpe = 8;
            }
            if (idade == 120) mc.player.playSound(SoundEvents.BLOCK_GLASS_BREAK, 0.8F, 0.7F);
        } else {
            if (idade == 2) mc.player.playSound(SoundEvents.BLOCK_WOODEN_DOOR_OPEN, 1.0F, 0.7F);
            if (idade == 40) mc.player.playSound(Registro.GRITO, 1.0F, 1.0F);
            if (idade > 60 && idade % 12 == 0) mc.player.playSound(SoundEvents.BLOCK_NOTE_BASEDRUM, 1.0F, 0.5F);
        }
        if (golpe > 0) golpe--;
    }

    private static void aparecer(Minecraft mc) {
        figura = tipo == 0 ? new EntidadePai(mc.world) : new EntidadeMae(mc.world);
        double rad = mc.player.rotationYaw * Math.PI / 180;
        double alcance = tipo == 0 ? 4.0 : 3.0;
        double livre = 1.2;
        for (double d = 1.2; d <= alcance; d += 0.4) {
            BlockPos b = new BlockPos(mc.player.posX - Math.sin(rad) * d, mc.player.posY + 0.5, mc.player.posZ + Math.cos(rad) * d);
            if (!mc.world.isAirBlock(b) || !mc.world.isAirBlock(b.up())) break;
            livre = d;
        }
        figura.setPosition(mc.player.posX - Math.sin(rad) * livre, mc.player.posY, mc.player.posZ + Math.cos(rad) * livre);
        mc.world.addEntityToWorld(ID_FIGURA, figura);
    }

    private static void remover(Minecraft mc) {
        if (figura != null) {
            mc.world.removeEntityFromWorld(ID_FIGURA);
            figura = null;
            golpe = 0;
        }
    }

    @SubscribeEvent
    public static void esconder(RenderGameOverlayEvent.Pre e) {
        if (ticks <= 0) return;
        switch (e.getType()) {
            case HOTBAR: case HEALTH: case ARMOR: case FOOD: case EXPERIENCE: case AIR:
                e.setCanceled(true);
                break;
            default:
        }
    }

    private static MusicaNivelZero musica;
    private static int esperaMusica;

    @SubscribeEvent
    public static void tocar(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (e.phase != TickEvent.Phase.END || mc.player == null || mc.player.dimension != NivelZero.DIM) return;
        if (esperaMusica > 0) { esperaMusica--; return; }
        esperaMusica = 40;
        if (musica == null || !mc.getSoundHandler().isSoundPlaying(musica)) {
            musica = new MusicaNivelZero();
            mc.getSoundHandler().playSound(musica);
        }
    }

    @SubscribeEvent
    public static void desenhar(RenderGameOverlayEvent.Post e) {
        if (ticks <= 0 || e.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        int w = e.getResolution().getScaledWidth();
        int h = e.getResolution().getScaledHeight();
        // faixas de "lembranca" em cima e embaixo, sem tapar a figura
        Gui.drawRect(0, 0, w, h / 8, 0xFF000000);
        Gui.drawRect(0, h - h / 8, w, h, 0xFF000000);
        Gui.drawRect(0, h / 8, w, h - h / 8, tipo == 0 ? 0x33300000 : 0x22101830);
        if (golpe > 0) Gui.drawRect(0, 0, w, h, golpe > 5 ? 0xCC000000 : 0x66800000);
        int y = h - h / 8 - 16;
        if (tipo == 0) {
            texto(ticks < 60 ? "nivelzero.louise.boneca" : idade < 100 ? "nivelzero.louise.pai" : "nivelzero.louise.pai2", w / 2, y, 0xFFFFFF);
        } else if (idade >= 40) {
            texto(idade < 100 ? "nivelzero.julius.mae" : "nivelzero.julius.mae2", w / 2, y, 0xFFFFFF);
        }
    }

    private static void texto(String chave, int cx, int y, int cor) {
        Minecraft mc = Minecraft.getMinecraft();
        String s = I18n.format(chave);
        mc.fontRenderer.drawStringWithShadow(s, cx - mc.fontRenderer.getStringWidth(s) / 2, y, cor);
    }
}
