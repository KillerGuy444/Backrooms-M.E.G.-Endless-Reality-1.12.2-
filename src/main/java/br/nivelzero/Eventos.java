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
        Missao.tick(p);
        net.minecraft.potion.PotionEffect loucura = p.getActivePotionEffect(Registro.LOUCURA);
        if (loucura != null && loucura.getAmplifier() >= 4) {
            int falta = p.getEntityData().getInteger("nz_cego") - 1;
            if (falta <= 0) {
                if (falta == 0) {
                    p.addPotionEffect(new net.minecraft.potion.PotionEffect(net.minecraft.init.MobEffects.BLINDNESS, 20, 255, false, false));
                }
                falta = 20 + p.getRNG().nextInt(280); // entre 1 e 15 segundos
            }
            p.getEntityData().setInteger("nz_cego", falta);
        }
        if (p.ticksExisted % 10 == 0 && p.dimension == NivelZero.DIM && Registro.MANTO == p.getItemStackFromSlot(net.minecraft.inventory.EntityEquipmentSlot.CHEST).getItem()
                && !p.world.getEntitiesWithinAABB(EntidadeLadrao.class, p.getEntityBoundingBox().grow(12)).isEmpty()) {
            Conquistas.dar(p, "feitico");
        }
        if (p.ticksExisted % 5 == 0 && p.world.getBlockState(new BlockPos(p.posX, p.posY + 0.01, p.posZ)).getBlock() == Registro.SANGUE) {
            Conquistas.dar(p, "sangue");
        }
        int mortes = p.getEntityData().getInteger("nz_mortes");
        if (mortes > 0 && p.dimension == NivelZero.DIM && p.ticksExisted % 20 == 0 && p.isEntityAlive()) {
            p.addPotionEffect(new net.minecraft.potion.PotionEffect(Registro.LOUCURA, 60, Math.min(mortes, 8) - 1, false, false));
        }
        if (p.dimension == NivelZero.DIM) {
            if ((p.posY < 40 || p.world.getBlockState(new BlockPos(p.posX, p.posY, p.posZ)).getBlock() == Registro.VAZIO) && !p.capabilities.disableDamage) p.attackEntityFrom(DamageSource.OUT_OF_WORLD, 1000F);
            if (p.ticksExisted % 20 == 0) {
                Conquistas.dar(p, "level0");
            }
        }
        if (p.ticksExisted % 20 == 0 && p.inventory.hasItemStack(new net.minecraft.item.ItemStack(Registro.BONECA))) {
            Conquistas.dar(p, "boneca");
        }
        if (p.getItemStackFromSlot(net.minecraft.inventory.EntityEquipmentSlot.CHEST).getItem() != Registro.MANTO) {
            p.getEntityData().setBoolean("nz_manto", false);
        }
        if (p.dimension == NivelZero.DIM && p.ticksExisted % 40 == 0) povoar(p);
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

    private static final java.util.Map<Long, Long> SORTEADOS = new java.util.HashMap<>();
    private static GeradorNivelZero consultas;
    private static net.minecraft.world.World mundoDaConsulta;

    private static GeradorNivelZero consulta(net.minecraft.world.World w) {
        if (mundoDaConsulta != w) {
            mundoDaConsulta = w;
            consultas = new GeradorNivelZero(w);
        }
        return consultas;
    }

    private static final long ESPERA = 6000; // um chunk so e sorteado de novo depois de 5 minutos

    /** Cada chunk perto do jogador: Vermezinho 65% a cada 6 chunks, Bacteria 35% a cada 10. */
    private static void povoar(EntityPlayerMP p) {
        if (p.world.getDifficulty() == net.minecraft.world.EnumDifficulty.PEACEFUL) return;
        long agora = p.world.getTotalWorldTime();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int cx = (p.getPosition().getX() >> 4) + dx;
                int cz = (p.getPosition().getZ() >> 4) + dz;
                BlockPos b = new BlockPos(cx * 16 + 4 + p.getRNG().nextInt(2) * 8, 65, cz * 16 + 4 + p.getRNG().nextInt(2) * 8);
                if (!p.world.isBlockLoaded(b) || p.getDistanceSq(b) < 256) continue;
                long chave = ((long) cx << 32) ^ (cz & 0xFFFFFFFFL);
                Long antes = SORTEADOS.get(chave);
                if (antes != null && agora >= antes && agora - antes < ESPERA) continue;
                SORTEADOS.put(chave, agora);
                float bonus = consulta(p.world).sala(cx, cz) != 0 ? 2F : 1F;
                if (consulta(p.world).sala(cx, cz) == 9) continue;
                // um sorteio por chunk; depois 60% Verme, 20% Ladrao, 20% Bacteria
                if (p.getRNG().nextFloat() >= bonus * 0.18F) continue;
                int sorte = p.getRNG().nextInt(100);
                int tipo = sorte < 60 ? 0 : sorte < 80 ? 1 : 2;
                BlockPos onde = consulta(p.world).lugar(cx, cz, tipo, p.getRNG());
                if (onde == null || p.getDistanceSq(onde) < 256 || (Math.abs(onde.getX()) < 16 && Math.abs(onde.getZ()) < 16)
                        || !p.world.isAirBlock(onde) || p.world.isAirBlock(onde.down())) continue;
                if (tipo == 0 && quantos(p, EntidadeVermezinho.class) < 12) soltar(p, new EntidadeVermezinho(p.world), onde);
                if (tipo == 1 && quantos(p, EntidadeLadrao.class) < 5) soltar(p, new EntidadeLadrao(p.world), onde);
                if (tipo == 2 && quantos(p, EntidadeBacteria.class) < 5) soltar(p, new EntidadeBacteria(p.world), onde);
            }
        }
    }

    private static int quantos(EntityPlayerMP p, Class<? extends net.minecraft.entity.Entity> tipo) {
        return p.world.getEntitiesWithinAABB(tipo, p.getEntityBoundingBox().grow(64)).size();
    }

    private static void soltar(EntityPlayerMP p, net.minecraft.entity.EntityLiving m, BlockPos b) {
        m.setLocationAndAngles(b.getX() + 0.5, b.getY(), b.getZ() + 0.5, p.getRNG().nextFloat() * 360F, 0);
        p.world.spawnEntity(m);
    }

    /** Nenhum mob hostil entra no elevador. */
    @SubscribeEvent
    public static void protegerElevador(net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent e) {
        net.minecraft.entity.EntityLivingBase m = e.getEntityLiving();
        if (m.world.isRemote || m.dimension != NivelZero.DIM || !(m instanceof net.minecraft.entity.monster.IMob)) return;
        if (m.posY < 63.5) {
            m.setDead(); // nenhum mob hostil no andar de baixo
            return;
        }
        if (!Viagem.noElevador(m.posX, m.posZ)) return;
        double x = m.prevPosX;
        double z = m.prevPosZ;
        if (Viagem.noElevador(x, z)) {
            x = m.posX;
            z = 6.5;
        }
        m.setPositionAndUpdate(x, m.posY, z);
        m.motionX = 0;
        m.motionZ = 0;
        if (m instanceof net.minecraft.entity.EntityLiving) ((net.minecraft.entity.EntityLiving) m).getNavigator().clearPath();
    }

    @SubscribeEvent
    public static void localizar(net.minecraftforge.event.CommandEvent e) {
        String[] a = e.getParameters();
        if (!e.getCommand().getName().equals("locate") || a.length < 1) return;
        int tipo;
        if (a[0].equals("structure_backrooms")) tipo = 1;
        else if (a[0].equals("passage_backrooms")) tipo = 2;
        else if (a[0].equals("backrooms")) tipo = 0;
        else return;
        e.setCanceled(true);
        net.minecraft.command.ICommandSender s = e.getSender();
        if (!s.canUseCommand(2, "locate")) return;
        net.minecraft.util.text.ITextComponent msg;
        if (tipo == 0 ? a.length != 2 || !a[1].equals("no_clip") : a.length != 1) {
            msg = new net.minecraft.util.text.TextComponentTranslation("backroomsmeg.locate.uso");
        } else if (s.getEntityWorld().provider.getDimension() != 0) {
            msg = new net.minecraft.util.text.TextComponentTranslation("backroomsmeg.locate.overworld");
        } else {
            BlockPos b = GeradorOverworld.localizar(s.getEntityWorld(), s.getPosition(), tipo);
            msg = b == null ? new net.minecraft.util.text.TextComponentTranslation("backroomsmeg.locate.nada")
                    : new net.minecraft.util.text.TextComponentTranslation("backroomsmeg.locate.achou", b.getX(), b.getZ());
        }
        s.sendMessage(msg);
    }

    @SubscribeEvent
    public static void leite(net.minecraftforge.event.entity.living.LivingEntityUseItemEvent.Finish e) {
        if (!(e.getEntityLiving() instanceof EntityPlayerMP) || e.getItem().getItem() != net.minecraft.init.Items.MILK_BUCKET) return;
        e.getEntityLiving().getEntityData().setInteger("nz_mortes", 0);
        e.getEntityLiving().removePotionEffect(Registro.LOUCURA);
    }

    @SubscribeEvent
    public static void voltou(net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.fromDim == NivelZero.DIM) {
            e.player.removePotionEffect(Registro.LOUCURA);
        }
    }

    @SubscribeEvent
    public static void clonar(PlayerEvent.Clone e) {
        NBTTagCompound antes = e.getOriginal().getEntityData();
        NBTTagCompound depois = e.getEntityPlayer().getEntityData();
        for (String k : new String[]{"nz_voltaDim", "nz_voltaPos", "nz_memoria", "nz_vez", "nz_mortes"}) {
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
