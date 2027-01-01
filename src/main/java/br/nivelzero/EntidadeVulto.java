package br.nivelzero;

import net.minecraft.entity.monster.EntityMob;
import net.minecraft.world.World;

/** So existe no cliente: uma silhueta que some quando se chega perto. */
public class EntidadeVulto extends EntityMob {
    public EntidadeVulto(World w) {
        super(w);
        setSize(0.6F, 1.95F);
    }
}
