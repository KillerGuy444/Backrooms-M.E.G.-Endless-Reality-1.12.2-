package br.nivelzero;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EntidadeVermezinho extends EntityMob {
    private int atordoado;
    private int recarga;

    public EntidadeVermezinho(World w) {
        super(w);
        setSize(1.8F, 0.9F);
        experienceValue = 5;
    }

    @Override
    protected void initEntityAI() {
        tasks.addTask(5, new IAExplorar(this));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(5.0D);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(2.0D);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.25D);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(32.0D);
    }

    public void atordoar(int ticks) {
        atordoado = Math.max(atordoado, ticks);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (world.isRemote || !isEntityAlive()) return;
        if (recarga > 0) recarga--;
        if (atordoado > 0) {
            atordoado--;
            getNavigator().clearPath();
            motionX = 0;
            motionZ = 0;
            return;
        }
        EntityPlayer p = world.getClosestPlayer(posX, posY, posZ, 32, false);
        if (p == null || p.capabilities.disableDamage || !p.isEntityAlive() || Viagem.noElevador(p.posX, p.posZ) || Ilusoes.oculto(p) || Ilusoes.protegido(p)) {
            setAttackTarget(null);
            return;
        }
        if (getAttackTarget() != p) {
            if (ticksExisted % 5 != 0 || !canEntityBeSeen(p)) return;
            playSound(Registro.GUINCHO, 0.35F, 1.0F);
            setAttackTarget(p);
        }
        getLookHelper().setLookPositionWithEntity(p, 30F, 30F);
        if (ticksExisted % 10 == 0) getNavigator().tryMoveToEntityLiving(p, 1.4D);
        if (recarga == 0 && getDistanceSq(p) < 4.0D && canEntityBeSeen(p)) attackEntityAsMob(p);
    }

    @Override
    public boolean attackEntityAsMob(Entity alvo) {
        if (alvo instanceof EntityPlayer && Ilusoes.protegido((EntityPlayer) alvo)) return false;
        recarga = 30;
        boolean acertou = super.attackEntityAsMob(alvo);
        if (acertou && alvo instanceof EntityPlayerMP) {
            playSound(Registro.MORDIDA, 0.35F, 1.0F);
            String chave = "trauma_" + alvo.getUniqueID();
            if (!getEntityData().getBoolean(chave)) {
                getEntityData().setBoolean(chave, true);
                Ilusoes.iniciar((EntityPlayerMP) alvo);
            }
        }
        return acertou;
    }

    @Override
    protected void dropFewItems(boolean atingido, int saque) {
        dropItem(Registro.CARNE, 1);
    }

    @Override public float getBlockPathWeight(BlockPos p) { return 0.0F; }
    @Override public int getMaxSpawnedInChunk() { return 1; }
    @Override protected SoundEvent getAmbientSound() { return Registro.ESTALO; }
    @Override protected SoundEvent getHurtSound(DamageSource d) { return Registro.ESTALO; }
    @Override protected SoundEvent getDeathSound() { return Registro.ESTALO; }
    @Override protected void playStepSound(BlockPos p, Block b) { playSound(Registro.RASTEJO, 0.1F, 1.0F); }

    @Override protected float getSoundVolume() { return 0.3F; }
    @Override public int getTalkInterval() { return 240; }
}
