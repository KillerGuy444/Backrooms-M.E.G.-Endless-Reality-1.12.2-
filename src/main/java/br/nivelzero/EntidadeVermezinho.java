package br.nivelzero;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EntidadeVermezinho extends EntityMob {
    private int atordoado;

    public EntidadeVermezinho(World w) {
        super(w);
        setSize(1.2F, 0.9F);
        experienceValue = 5;
    }

    @Override
    protected void initEntityAI() {
        tasks.addTask(2, new EntityAIAttackMelee(this, 1.4D, true));
        tasks.addTask(5, new IAExplorar(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(5.0D);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(2.0D);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.25D);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(32.0D);
    }

    @Override
    public void setAttackTarget(EntityLivingBase alvo) {
        if (!world.isRemote && alvo != null && getAttackTarget() == null) {
            playSound(Registro.GUINCHO, 1.0F, 1.0F);
        }
        super.setAttackTarget(alvo);
    }

    public void atordoar(int ticks) {
        atordoado = Math.max(atordoado, ticks);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (world.isRemote) return;
        if (atordoado > 0) {
            atordoado--;
            getNavigator().clearPath();
            motionX = 0;
            motionZ = 0;
        }
    }

    @Override
    public boolean attackEntityAsMob(Entity alvo) {
        if (atordoado > 0) return false;
        boolean acertou = super.attackEntityAsMob(alvo);
        if (acertou && alvo instanceof EntityPlayerMP) {
            playSound(Registro.MORDIDA, 1.0F, 1.0F);
            Ilusoes.iniciar((EntityPlayerMP) alvo);
        }
        return acertou;
    }

    @Override public float getBlockPathWeight(BlockPos p) { return 0.0F; }
    @Override public int getMaxSpawnedInChunk() { return 1; }
    @Override protected SoundEvent getAmbientSound() { return Registro.ESTALO; }
    @Override protected SoundEvent getHurtSound(DamageSource d) { return Registro.ESTALO; }
    @Override protected SoundEvent getDeathSound() { return Registro.ESTALO; }
    @Override protected void playStepSound(BlockPos p, Block b) { playSound(Registro.RASTEJO, 0.3F, 1.0F); }
}
