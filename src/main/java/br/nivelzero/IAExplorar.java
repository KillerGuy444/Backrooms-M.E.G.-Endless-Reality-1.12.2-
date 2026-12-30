package br.nivelzero;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;

/** Faz o mob andar sem parar pelo mapa enquanto nao persegue ninguem. */
public class IAExplorar extends EntityAIBase {
    private final EntityLiving mob;

    public IAExplorar(EntityLiving mob) {
        this.mob = mob;
        setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        return mob.getAttackTarget() == null && mob.getNavigator().noPath() && mob.getRNG().nextInt(10) == 0;
    }

    @Override
    public void startExecuting() {
        double x = mob.posX + mob.getRNG().nextInt(33) - 16;
        double z = mob.posZ + mob.getRNG().nextInt(33) - 16;
        mob.getNavigator().tryMoveToXYZ(x, mob.posY, z, 0.8D);
    }
}
