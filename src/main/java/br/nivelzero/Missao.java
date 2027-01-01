package br.nivelzero;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Level 0: juntar cinco Bonecas da Louise para poder usar o elevador. */
@Mod.EventBusSubscriber(modid = NivelZero.ID)
public class Missao {
    public static final int META = 5;

    public static int bonecas(EntityPlayer p) {
        Item boneca = Item.getItemFromBlock(Registro.BONECA);
        int total = 0;
        for (int i = 0; i < p.inventory.getSizeInventory(); i++) {
            ItemStack s = p.inventory.getStackInSlot(i);
            if (s.getItem() == boneca) total += s.getCount();
        }
        return total;
    }

    public static void tick(EntityPlayerMP p) {
        if (p.dimension != NivelZero.DIM) {
            p.getEntityData().setBoolean("nz_cena", false);
            return;
        }
        boolean completa = p.capabilities.isCreativeMode || bonecas(p) >= META;
        // mostra a cena da porta na primeira vez que chega ao elevador com a missao feita
        if (completa && !p.getEntityData().getBoolean("nz_cena") && p.posZ > 2.6 && p.getDistanceSq(0.5, 65, 2.5) < 36) {
            p.getEntityData().setBoolean("nz_cena", true);
            NivelZero.REDE.sendTo(new PacoteCena(), p);
        }
        // seguranca: se outro jogador abriu a porta, quem nao tem as bonecas nao fica na cabine
        boolean dentro = p.posX > -1.6 && p.posX < 2.6 && p.posZ > -1.6 && p.posZ < 2.4;
        if (dentro && !completa && !p.isSpectator()) {
            p.setPositionAndUpdate(p.posX, p.posY, 4.5);
        }
    }

    /** Abre a porta quando alguem com a missao completa chega perto; fecha quando se afasta. */
    @SubscribeEvent
    public static void porta(TickEvent.WorldTickEvent e) {
        World w = e.world;
        if (e.phase != TickEvent.Phase.END || w.isRemote || w.provider.getDimension() != NivelZero.DIM || w.getTotalWorldTime() % 8 != 0) return;
        BlockPos meio = new BlockPos(0, 65, 2);
        if (!w.isBlockLoaded(meio)) return;
        int alvo = 0;
        for (EntityPlayer p : w.playerEntities) {
            if (p.getDistanceSq(0.5, 65, 2.5) < 36 && (p.capabilities.isCreativeMode || bonecas(p) >= META)) alvo = 5;
        }
        IBlockState atual = w.getBlockState(meio);
        boolean existe = atual.getBlock() == Registro.PORTA_MEIO;
        int estagio = existe ? atual.getValue(BlocoPorta.ESTAGIO) : 0;
        if (existe && estagio == alvo) return;
        if (existe) {
            estagio += alvo > estagio ? 1 : -1;
            w.playSound(null, meio, SoundEvents.BLOCK_PISTON_EXTEND, SoundCategory.BLOCKS, 0.4F, 0.6F);
        }
        Block[] colunas = {Registro.PORTA_ESQ, Registro.PORTA_MEIO, Registro.PORTA_DIR};
        for (int x = -1; x <= 1; x++) {
            for (int y = 65; y <= 67; y++) {
                w.setBlockState(new BlockPos(x, y, 2), colunas[x + 1].getDefaultState().withProperty(BlocoPorta.ESTAGIO, estagio), 2);
            }
        }
    }
}
