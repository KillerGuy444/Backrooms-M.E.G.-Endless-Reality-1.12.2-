package br.nivelzero;

import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

/** Fases: 0 = Dupe vagando, 1 = Dupe seguindo, 2 = inclina a cabeca, 3 = forma real. */
public class EntidadeLadrao extends EntityMob {
    private static final DataParameter<Integer> FASE = EntityDataManager.createKey(EntidadeLadrao.class, DataSerializers.VARINT);
    private static final DataParameter<String> PELE_DE = EntityDataManager.createKey(EntidadeLadrao.class, DataSerializers.STRING);
    private static final double CORRENDO = 1.14D;
    private int perto;
    private int tempo;
    private int recarga;

    public EntidadeLadrao(World w) {
        super(w);
        setSize(0.8F, 2.5F);
        experienceValue = 10;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(FASE, 0);
        dataManager.register(PELE_DE, "");
    }

    public int fase() { return dataManager.get(FASE); }
    public String peleDe() { return dataManager.get(PELE_DE); }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(25.0D);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(5.0D);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.317D);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(32.0D);
    }

    @Override
    protected void initEntityAI() {}

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (world.isRemote || !isEntityAlive()) return;
        if (recarga > 0) recarga--;
        EntityPlayer p = world.getClosestPlayer(posX, posY, posZ, 32, false);
        if (p == null || p.capabilities.disableDamage || !p.isEntityAlive() || Ilusoes.ativa(p) || Viagem.noElevador(p.posX, p.posZ) || Ilusoes.oculto(p)) {
            // sem vitimas: corre pelo mapa na forma Dupe
            if (fase() != 0) voltarADupe();
            if (getNavigator().noPath()) {
                getNavigator().tryMoveToXYZ(posX + rand.nextInt(33) - 16, posY, posZ + rand.nextInt(33) - 16, CORRENDO);
            }
            return;
        }
        if (fase() == 0) {
            if (!canEntityBeSeen(p)) {
                if (getNavigator().noPath()) {
                    getNavigator().tryMoveToXYZ(posX + rand.nextInt(33) - 16, posY, posZ + rand.nextInt(33) - 16, CORRENDO);
                }
                return;
            }
            disfarcar(p);
        }
        getLookHelper().setLookPositionWithEntity(p, 30F, 30F);
        if (fase() == 1) seguir(p);
        else if (fase() == 2) {
            getNavigator().clearPath();
            if (--tempo <= 0) transformar();
        } else {
            setSneaking(false);
            if (ticksExisted % 10 == 0) getNavigator().tryMoveToEntityLiving(p, CORRENDO);
            if (recarga == 0 && getDistanceSq(p) < 4.0D && canEntityBeSeen(p)) {
                recarga = 25;
                swingArm(EnumHand.MAIN_HAND);
                attackEntityAsMob(p);
            }
        }
    }

    private void seguir(EntityPlayer p) {
        double dist = getDistanceSq(p);
        if (ticksExisted % 10 == 0) {
            if (dist > 9) getNavigator().tryMoveToEntityLiving(p, dist > 64 ? CORRENDO : 1.0D);
            else getNavigator().clearPath();
        }
        if (dist < 36) perto++;
        if (ticksExisted % 25 == 0 && dist < 36) emote();
        if (perto == 40 || perto == 160 || perto == 260) falar(p);
        if (perto > 340) {
            dataManager.set(FASE, 2);
            tempo = 40;
            setSneaking(false);
        }
    }

    private void emote() {
        int e = rand.nextInt(3);
        if (e == 0) setSneaking(!isSneaking());
        else if (e == 1) swingArm(EnumHand.MAIN_HAND);
        else getJumpHelper().setJumping();
    }

    private void falar(EntityPlayer p) {
        if (!(p instanceof EntityPlayerMP)) return;
        String nome = hasCustomName() ? getCustomNameTag() : "???";
        p.sendMessage(new TextComponentString("<" + nome + "> ")
                .appendSibling(new TextComponentTranslation("backroomsmeg.dupe." + (1 + rand.nextInt(6)))));
    }

    /** Copia a skin de quem esta sendo seguido. */
    private void disfarcar(EntityPlayer alvo) {
        EntityPlayer modelo = alvo;
        UUID id = modelo.getUniqueID();
        dataManager.set(PELE_DE, id.toString());
        dataManager.set(FASE, 1);
        setCustomNameTag(modelo.getName());
        setAlwaysRenderNameTag(true);
        perto = 0;
    }

    private void voltarADupe() {
        dataManager.set(FASE, 0);
        setSneaking(false);
        perto = 0;
    }

    private void transformar() {
        dataManager.set(FASE, 3);
        setCustomNameTag("");
        setAlwaysRenderNameTag(false);
        setSneaking(false);
        playSound(Registro.BERRO, 0.8F, 1.0F);
    }

    @Override
    public boolean attackEntityFrom(DamageSource origem, float quanto) {
        boolean ok = super.attackEntityFrom(origem, quanto);
        if (ok && !world.isRemote && fase() != 3 && origem.getTrueSource() instanceof EntityPlayer) transformar();
        return ok;
    }

    @Override
    public boolean attackEntityAsMob(Entity alvo) {
        return fase() == 3 && super.attackEntityAsMob(alvo);
    }

    @Override
    protected void dropFewItems(boolean atingido, int saque) {
        if (rand.nextBoolean()) dropItem(Registro.PELE, 1);
        if (rand.nextInt(4) == 0) dropItem(Registro.CEREBRO, 1); // 25%
    }

    @Override public float getBlockPathWeight(BlockPos p) { return 0.0F; }
    @Override protected SoundEvent getHurtSound(DamageSource d) { return Registro.ESTALO; }
    @Override protected SoundEvent getDeathSound() { return Registro.RUGIDO; }

    @Override protected float getSoundVolume() { return 0.3F; }
    @Override public int getTalkInterval() { return 240; }
}
