package br.nivelzero;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod.EventBusSubscriber(modid = NivelZero.ID)
public class Eventos {
    @SubscribeEvent
    public static void dano(LivingHurtEvent e) {
        if (e.getEntityLiving() instanceof EntityPlayerMP && e.getSource() == DamageSource.IN_WALL
                && e.getEntityLiving().getRNG().nextFloat() < 0.25F) {
            e.getEntityLiving().getEntityData().setBoolean("nz_atravessar", true);
        }
        if (!(e.getSource().getImmediateSource() instanceof EntityPlayer)) return;
        EntityPlayer quem = (EntityPlayer) e.getSource().getImmediateSource();
        if (quem.getHeldItemMainhand().getItem() != Registro.CANO) return;
        if (e.getEntityLiving() instanceof EntityPlayer && Ilusoes.ativa((EntityPlayer) e.getEntityLiving())) {
            Ilusoes.encerrar((EntityPlayer) e.getEntityLiving());
            e.setAmount(1.0F);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP p = (EntityPlayerMP) e.player;
        Ilusoes.tick(p);
        if (p.dimension == NivelZero.DIM && p.ticksExisted % 400 == 0) povoar(p);
        if (p.dimension == NivelZero.DIM && p.ticksExisted % 800 == 0 && p.getRNG().nextBoolean()) povoarBacteria(p);
        NBTTagCompound d = p.getEntityData();
        net.minecraft.block.Block chao = p.world.getBlockState(new BlockPos(p.posX, p.posY - 0.5, p.posZ)).getBlock();
        boolean sobre = chao == Registro.PORTAL
                || p.world.getBlockState(new BlockPos(p.posX, p.posY + 0.5, p.posZ)).getBlock() == Registro.PASSAGEM;
        if (sobre && !d.getBoolean("nz_sobre")) d.setBoolean("nz_atravessar", true);
        d.setBoolean("nz_sobre", sobre);
        if (chao == Registro.ELEVADOR && p.dimension == NivelZero.DIM) {
            int t = d.getInteger("nz_elevador") + 1;
            d.setInteger("nz_elevador", t);
            if (t == 1) p.world.playSound(null, p.getPosition(), Registro.SINO, net.minecraft.util.SoundCategory.BLOCKS, 1.0F, 1.0F);
            if (t >= 40) {
                d.setInteger("nz_elevador", 0);
                Viagem.sairPeloElevador(p);
                return;
            }
        } else {
            d.setInteger("nz_elevador", 0);
        }
        if (p.getEntityData().getBoolean("nz_atravessar")) {
            p.getEntityData().removeTag("nz_atravessar");
            Viagem.entrar(p);
        }
    }

    /** Mantem ate 3 vermes perto do jogador, em vez de acumular pelo mapa inteiro. */
    private static void povoar(EntityPlayerMP p) {
        if (p.world.getDifficulty() == net.minecraft.world.EnumDifficulty.PEACEFUL) return;
        if (p.world.getEntitiesWithinAABB(EntidadeVermezinho.class, p.getEntityBoundingBox().grow(48)).size() >= 3) return;
        for (int i = 0; i < 1; i++) {
            double ang = p.getRNG().nextDouble() * Math.PI * 2;
            double dist = 22 + p.getRNG().nextInt(20);
            BlockPos b = Viagem.centro(p.getPosition().add(Math.cos(ang) * dist, 0, Math.sin(ang) * dist));
            if (!p.world.isBlockLoaded(b) || !p.world.isAirBlock(b) || (Math.abs(b.getX()) < 16 && Math.abs(b.getZ()) < 16)) continue;
            EntidadeVermezinho v = new EntidadeVermezinho(p.world);
            v.setLocationAndAngles(b.getX() + 0.5, b.getY(), b.getZ() + 0.5, p.getRNG().nextFloat() * 360F, 0);
            p.world.spawnEntity(v);
        }
    }

    /** No maximo uma Bacteria perto do jogador. */
    private static void povoarBacteria(EntityPlayerMP p) {
        if (p.world.getDifficulty() == net.minecraft.world.EnumDifficulty.PEACEFUL) return;
        if (!p.world.getEntitiesWithinAABB(EntidadeBacteria.class, p.getEntityBoundingBox().grow(64)).isEmpty()) return;
        double ang = p.getRNG().nextDouble() * Math.PI * 2;
        BlockPos b = Viagem.centro(p.getPosition().add(Math.cos(ang) * 32, 0, Math.sin(ang) * 32));
        if (!p.world.isBlockLoaded(b) || !p.world.isAirBlock(b) || (Math.abs(b.getX()) < 16 && Math.abs(b.getZ()) < 16)) return;
        EntidadeBacteria m = new EntidadeBacteria(p.world);
        m.setLocationAndAngles(b.getX() + 0.5, b.getY(), b.getZ() + 0.5, 0, 0);
        p.world.spawnEntity(m);
    }

    @SubscribeEvent
    public static void localizar(net.minecraftforge.event.CommandEvent e) {
        String[] a = e.getParameters();
        if (!e.getCommand().getName().equals("locate") || a.length < 1 || !a[0].equals("backrooms")) return;
        e.setCanceled(true);
        net.minecraft.command.ICommandSender s = e.getSender();
        if (!s.canUseCommand(2, "locate")) return;
        String msg;
        if (a.length != 2 || !a[1].equals("no_clip")) {
            msg = "Uso: /locate backrooms no_clip";
        } else if (s.getEntityWorld().provider.getDimension() != 0) {
            msg = "Use este comando no Overworld.";
        } else {
            BlockPos b = GeradorOverworld.localizar(s.getEntityWorld(), s.getPosition());
            msg = b == null ? "Nenhuma entrada encontrada por perto." : "Entrada das Backrooms em X=" + b.getX() + " Z=" + b.getZ();
        }
        s.sendMessage(new net.minecraft.util.text.TextComponentString(msg));
    }

    @SubscribeEvent
    public static void clonar(PlayerEvent.Clone e) {
        NBTTagCompound antes = e.getOriginal().getEntityData();
        NBTTagCompound depois = e.getEntityPlayer().getEntityData();
        for (String k : new String[]{"nz_voltaDim", "nz_voltaPos", "nz_memoria", "nz_vez"}) {
            if (antes.hasKey(k)) depois.setTag(k, antes.getTag(k).copy());
        }
    }

    @SubscribeEvent
    public static void renascer(net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent e) {
        if (e.player.dimension != NivelZero.DIM) return;
        BlockPos base = e.player.getPosition().add(e.player.getRNG().nextInt(64) - 32, 0, e.player.getRNG().nextInt(64) - 32);
        BlockPos p = Viagem.centro(base);
        e.player.setPositionAndUpdate(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
    }

    @SubscribeEvent
    public static void entrarNoJogo(net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent e) {
        e.player.getEntityData().setInteger("nz_ticks", 0);
    }
}
