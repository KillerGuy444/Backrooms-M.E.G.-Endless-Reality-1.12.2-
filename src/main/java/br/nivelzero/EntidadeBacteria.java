package br.nivelzero;

import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EntidadeBacteria extends EntityMob {
    private int recarga;
    private int recargaRugido;

    public EntidadeBacteria(World w) {
        super(w);
        setSize(0.9F, 2.9F);
        experienceValue = 8;
    }

    @Override
    protected void initEntityAI() {
        tasks.addTask(5, new IAExplorar(this));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(30.0D);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(5.0D);
        // 0.317 em um mob equivale ao jogador andando (cerca de 4,3 blocos por segundo)
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.317D);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(32.0D);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (world.isRemote || !isEntityAlive()) return;
        if (recarga > 0) recarga--;
        if (recargaRugido > 0) recargaRugido--;
        EntityPlayer p = world.getClosestPlayer(posX, posY, posZ, 32, false);
        if (p == null || p.capabilities.disableDamage || !p.isEntityAlive() || Viagem.noElevador(p.posX, p.posZ) || Ilusoes.oculto(p) || Ilusoes.ativa(p)) {
            setAttackTarget(null);
            return;
        }
        if (getAttackTarget() != p) {
            if (ticksExisted % 5 != 0 || !canEntityBeSeen(p)) return;
            setAttackTarget(p);
            if (recargaRugido == 0) {
                playSound(Registro.RUGIDO, 0.7F, 1.0F);
                p.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, 100, 4));
                p.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 100, 2));
                recargaRugido = 600;
            }
        }
        getLookHelper().setLookPositionWithEntity(p, 30F, 30F);
        if (ticksExisted % 10 == 0) getNavigator().tryMoveToEntityLiving(p, 1.0D);
        if (recarga == 0 && getDistanceSq(p) < 3.5D && canEntityBeSeen(p)) {
            swingArm(net.minecraft.util.EnumHand.MAIN_HAND);
            attackEntityAsMob(p);
        }
    }

    @Override
    public boolean attackEntityAsMob(Entity alvo) {
        recarga = 25;
        return super.attackEntityAsMob(alvo);
    }

    @Override
    protected void dropFewItems(boolean atingido, int saque) {
        if (rand.nextInt(4) == 0) dropItem(Registro.CORACAO, 1); // 25%
        if (rand.nextInt(4) != 0) dropItem(Registro.FIO, 1); // 75%
    }

    @Override public float getBlockPathWeight(BlockPos p) { return 0.0F; }
    @Override protected SoundEvent getAmbientSound() { return Registro.FALHA; }
    @Override protected SoundEvent getHurtSound(DamageSource d) { return Registro.ESTALO; }
    @Override protected SoundEvent getDeathSound() { return Registro.RUGIDO; }

    @Override protected float getSoundVolume() { return 0.3F; }
    @Override public int getTalkInterval() { return 240; }
}
