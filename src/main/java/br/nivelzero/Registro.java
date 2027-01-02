package br.nivelzero;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;

@Mod.EventBusSubscriber(modid = NivelZero.ID)
public class Registro {
    public static final Block CARPETE = new BlocoBase("carpete_umido", Material.CLOTH, SoundType.CLOTH);
    public static final Block PAPEL = new BlocoBase("papel_amarelo", Material.WOOD, SoundType.WOOD);
    public static final Block ELEVADOR = new BlocoBase("piso_elevador", Material.IRON, SoundType.METAL).setBlockUnbreakable();
    public static final Block PORTAL = new BlocoBase("carpete_instavel", Material.CLOTH, SoundType.CLOTH).setLightLevel(1.0F);
    public static final Block TETO = new BlocoBase("placa_teto", Material.ROCK, SoundType.STONE).setBlockUnbreakable();
    public static final Block LAMPADA = new BlocoLampada();
    public static final Block BONECA = new BlocoBoneca();
    public static final Block PASSAGEM = new BlocoPassagem();
    public static final BlocoParede[] PAREDES = {new BlocoParede("msg_see"), new BlocoParede("msg_died"), new BlocoParede("msg_real"), new BlocoParede("msg_who"), new BlocoParede("msg_reality"), new BlocoParede("msg_ssam"), new BlocoParede("msg_yuriosu"), new BlocoParede("msg_jerry"), new BlocoParede("seta_direita"), new BlocoParede("seta_esquerda"), new BlocoParede("seta_cima"), new BlocoParede("seta_baixo"), new BlocoParede("msg_level1"), new BlocoParede("msg_smilers"), new BlocoParede("lampada_vermelha"), new BlocoParede("msg_soon")};
    public static final Item FIO = new ItemFio();
    public static final Item GARRA = new ItemGarra();
    public static final Block SANGUE = new BlocoSangue();
    public static final Block ELEV_PAREDE = new BlocoElevadorPeca("elevador_parede");
    public static final Block ELEV_CORRIMAO = new BlocoElevadorPeca("elevador_corrimao");
    public static final Block ELEV_PAINEL = new BlocoElevadorPeca("elevador_painel");
    public static final Block ELEV_PORTA = new BlocoElevadorPeca("elevador_porta");
    public static final Block ELEV_LETREIRO = new BlocoElevadorPeca("elevador_letreiro");
    public static final Block CARPETE_ESCURO = new BlocoBase("carpete_escuro", Material.CLOTH, SoundType.CLOTH);
    public static final Block PAPEL_ESCURO = new BlocoBase("papel_escuro", Material.WOOD, SoundType.WOOD);
    public static final Block PAPEL_RODAPE = new BlocoBase("papel_rodape", Material.WOOD, SoundType.WOOD);
    public static final Block TETO_ESCURO = new BlocoBase("teto_escuro", Material.ROCK, SoundType.STONE).setBlockUnbreakable();
    public static final BlocoParede PLACA = new BlocoParede("placa_dead_end");
    public static final Item PELE = new ItemPele();
    public static final Item MANTO = new ItemManto();
    public static final Block VAZIO = new BlocoVazio();
    public static final Block CARPETE_S1 = new BlocoBase("carpete_sombra1", Material.CLOTH, SoundType.CLOTH);
    public static final Block CARPETE_S2 = new BlocoBase("carpete_sombra2", Material.CLOTH, SoundType.CLOTH);
    public static final Block PAPEL_S1 = new BlocoBase("papel_sombra1", Material.WOOD, SoundType.WOOD);
    public static final Block PAPEL_S2 = new BlocoBase("papel_sombra2", Material.WOOD, SoundType.WOOD);
    public static final Block TETO_S1 = new BlocoBase("teto_sombra1", Material.ROCK, SoundType.STONE);
    public static final Block TETO_S2 = new BlocoBase("teto_sombra2", Material.ROCK, SoundType.STONE);
    public static final net.minecraft.potion.Potion LOUCURA = new EfeitoLoucura();
    public static final Item CEREBRO = new ItemCerebro();
    public static final Block PORTA_ESQ = new BlocoPorta("porta_esq");
    public static final Block PORTA_MEIO = new BlocoPorta("porta_meio");
    public static final Block PORTA_DIR = new BlocoPorta("porta_dir");
    public static final Block METAL_PRETO = new BlocoBase("metal_preto", Material.IRON, SoundType.METAL);
    public static final Block BREU = new BlocoBase("breu", Material.ROCK, SoundType.STONE);
    public static final Block GRADE = new BlocoGrade("grade_preta");
    public static final Block APOIO = new BlocoGrade("apoio_preto");
    public static final Block PILAR = new BlocoPilar("pilar_preto");
    public static final Block PILAR_TOPO = new BlocoPilar("pilar_topo");
    public static final Block ESCADA = new BlocoEscada("escada_preta", METAL_PRETO.getDefaultState());
    public static final Block PAPEL_BREU = new BlocoBase("papel_breu", Material.WOOD, SoundType.WOOD);
    public static final Item CANO = new ItemCano();
    public static final Item CARNE = new ItemCarne();
    public static final Item CORACAO = new ItemCoracao();
    public static final Biome BIOMA = new BiomaNivelZero().setRegistryName(NivelZero.ID, "nivel_zero");
    private static final Block[] BLOCOS = {CARPETE, PAPEL, TETO, LAMPADA, BONECA, ELEVADOR, PORTAL, PASSAGEM, SANGUE, ELEV_PAREDE, ELEV_CORRIMAO, ELEV_PAINEL, ELEV_PORTA, ELEV_LETREIRO, PAPEL_BREU, METAL_PRETO, BREU, GRADE, APOIO, PILAR, PILAR_TOPO, ESCADA, PORTA_ESQ, PORTA_MEIO, PORTA_DIR, VAZIO, CARPETE_S1, CARPETE_S2, PAPEL_S1, PAPEL_S2, TETO_S1, TETO_S2, CARPETE_ESCURO, PAPEL_ESCURO, PAPEL_RODAPE, TETO_ESCURO};

    public static final SoundEvent SUSSURRO = som("sussurro");
    public static final SoundEvent ZUMBIDO = som("zumbido");
    public static final SoundEvent GUINCHO = som("guincho");
    public static final SoundEvent ESTALO = som("estalo");
    public static final SoundEvent RASTEJO = som("rastejo");
    public static final SoundEvent MORDIDA = som("mordida");
    public static final SoundEvent TINIDO = som("tinido");
    public static final SoundEvent GRITO = som("grito");
    public static final SoundEvent SINO = som("sino");
    public static final SoundEvent FALHA = som("falha");
    public static final SoundEvent RUGIDO = som("rugido");
    public static final SoundEvent MUSICA = som("musica");
    public static final SoundEvent BERRO = som("berro");
    public static final SoundEvent PASSOS = som("passos");
    public static final SoundEvent BATIDA = som("batida");
    public static final SoundEvent RESPIRO = som("respiro");
    public static final SoundEvent GOSMA = som("gosma");
    public static final SoundEvent MORTE_VERME = som("morte_verme");
    public static final SoundEvent MORTE_BACTERIA = som("morte_bacteria");
    public static final SoundEvent MORTE_LADRAO = som("morte_ladrao");
    public static final SoundEvent TEMA = som("tema");
    public static final SoundEvent ELEVADOR_MUSICA = som("elevador");

    private static SoundEvent som(String n) {
        ResourceLocation r = new ResourceLocation(NivelZero.ID, n);
        return new SoundEvent(r).setRegistryName(r);
    }

    /** Blocos de cenario: nao quebram e nao explodem (a Boneca e o sangue continuam coletaveis). */
    private static void blindar() {
        for (Block b : BLOCOS) {
            if (b != BONECA && b != SANGUE) b.setBlockUnbreakable().setResistance(6000000.0F);
        }
        for (Block b : PAREDES) b.setBlockUnbreakable().setResistance(6000000.0F);
        PLACA.setBlockUnbreakable().setResistance(6000000.0F);
    }

    @SubscribeEvent
    public static void blocos(RegistryEvent.Register<Block> e) {
        blindar();
        e.getRegistry().registerAll(BLOCOS);
        e.getRegistry().registerAll(PAREDES);
        e.getRegistry().register(PLACA);
    }

    @SubscribeEvent
    public static void itens(RegistryEvent.Register<Item> e) {
        for (Block b : BLOCOS) e.getRegistry().register(new ItemBlock(b).setRegistryName(b.getRegistryName()));
        e.getRegistry().registerAll(CANO, CARNE, CORACAO, FIO, GARRA, PELE, MANTO, CEREBRO);
    }

    @SubscribeEvent
    public static void efeitos(RegistryEvent.Register<net.minecraft.potion.Potion> e) {
        e.getRegistry().register(LOUCURA);
    }

    @SubscribeEvent
    public static void sons(RegistryEvent.Register<SoundEvent> e) {
        e.getRegistry().registerAll(SUSSURRO, ZUMBIDO, GUINCHO, ESTALO, RASTEJO, MORDIDA, TINIDO, GRITO, SINO, FALHA, RUGIDO, MUSICA, BERRO, PASSOS, BATIDA, RESPIRO, GOSMA, MORTE_VERME, MORTE_BACTERIA, MORTE_LADRAO, TEMA, ELEVADOR_MUSICA);
    }

    @SubscribeEvent
    public static void biomas(RegistryEvent.Register<Biome> e) {
        e.getRegistry().register(BIOMA);
    }

    @SubscribeEvent
    public static void entidades(RegistryEvent.Register<EntityEntry> e) {
        e.getRegistry().register(EntityEntryBuilder.create()
                .entity(EntidadeVermezinho.class)
                .id(new ResourceLocation(NivelZero.ID, "vermezinho"), 0)
                .name("backroomsmeg.vermezinho")
                .tracker(64, 3, true)
                .egg(0x9C6B6E, 0x3D0A0E)
                .build());
        e.getRegistry().register(EntityEntryBuilder.create()
                .entity(EntidadeBacteria.class)
                .id(new ResourceLocation(NivelZero.ID, "bacteria"), 1)
                .name("backroomsmeg.bacteria")
                .tracker(64, 3, true)
                .egg(0x080808, 0xC9B458)
                .build());
        e.getRegistry().register(EntityEntryBuilder.create()
                .entity(EntidadeLadrao.class)
                .id(new ResourceLocation(NivelZero.ID, "ladrao_pele"), 2)
                .name("backroomsmeg.ladrao_pele")
                .tracker(64, 3, true)
                .egg(0x8C7F55, 0x30100C)
                .build());
    }
}
