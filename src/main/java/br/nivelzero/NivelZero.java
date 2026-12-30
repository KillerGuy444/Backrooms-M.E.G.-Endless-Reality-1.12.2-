package br.nivelzero;

import net.minecraft.world.DimensionType;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraft.util.ResourceLocation;

@Mod(modid = NivelZero.ID, name = "Backrooms | M.E.G. Endless Reality", version = "1.3.0", acceptedMinecraftVersions = "[1.12.2]")
public class NivelZero {
    public static final String ID = "nivelzero";
    public static final int DIM = 144;
    public static DimensionType TIPO;
    public static SimpleNetworkWrapper REDE;

    @Config(modid = ID)
    public static class Opcoes {
        @Config.Comment("Desligue para esconder as cenas de trauma (a nausea continua).")
        public static boolean cenasDeTrauma = true;

        @Config.Comment("Entradas no Overworld: a cada quantos chunks se faz um sorteio.")
        @Config.RangeInt(min = 1, max = 1000)
        public static int entradaChunks = 15;

        @Config.Comment("Entradas no Overworld: chance (%) em cada sorteio. Use 100 para testar.")
        @Config.RangeInt(min = 0, max = 100)
        public static int entradaChance = 5;

        @Config.Comment("Passagens 1x2: em media uma a cada tantos chunks do Overworld.")
        @Config.RangeInt(min = 1, max = 5000)
        public static int passagemChunks = 80;
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        TIPO = DimensionType.register("nivelzero", "_nivelzero", DIM, ProvedorNivelZero.class, false);
        DimensionManager.registerDimension(DIM, TIPO);
        REDE = NetworkRegistry.INSTANCE.newSimpleChannel(ID);
        REDE.registerMessage(PacoteIlusao.Receptor.class, PacoteIlusao.class, 0, Side.CLIENT);
        GameRegistry.registerWorldGenerator(new GeradorOverworld(), 10);
        GameRegistry.registerTileEntity(TileBoneca.class, new ResourceLocation(ID, "boneca"));
    }

    @Mod.EventHandler
    public void servidor(FMLServerStartingEvent e) {
        e.registerServerCommand(new ComandoBackrooms());
    }
}
