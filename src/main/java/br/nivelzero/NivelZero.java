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

@Mod(modid = NivelZero.ID, name = "Backrooms | M.E.G. Endless Reality", version = "2.4.0", acceptedMinecraftVersions = "[1.12.2]")
public class NivelZero {
    public static final String ID = "backroomsmeg";
    public static final int DIM = 144;
    public static DimensionType TIPO;
    public static SimpleNetworkWrapper REDE;

    @Config(modid = ID)
    public static class Opcoes {
        @Config.Comment("Desligue para esconder as cenas de trauma (a nausea continua).")
        public static boolean cenasDeTrauma = true;

        @Config.Comment("Falhas na tela nas Backrooms. Desligue em caso de desconforto visual.")
        public static boolean falhasNaTela = true;
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        TIPO = DimensionType.register("backroomsmeg", "_backroomsmeg", DIM, ProvedorNivelZero.class, false);
        DimensionManager.registerDimension(DIM, TIPO);
        REDE = NetworkRegistry.INSTANCE.newSimpleChannel(ID);
        REDE.registerMessage(PacoteIlusao.Receptor.class, PacoteIlusao.class, 0, Side.CLIENT);
        REDE.registerMessage(PacoteConquista.Receptor.class, PacoteConquista.class, 1, Side.CLIENT);
        REDE.registerMessage(PacoteCena.Receptor.class, PacoteCena.class, 2, Side.CLIENT);
        GameRegistry.registerWorldGenerator(new GeradorOverworld(), 10);
        GameRegistry.registerTileEntity(TileBoneca.class, new ResourceLocation(ID, "boneca"));
    }

    @Mod.EventHandler
    public void servidor(FMLServerStartingEvent e) {
        e.registerServerCommand(new ComandoBackrooms());
    }
}
