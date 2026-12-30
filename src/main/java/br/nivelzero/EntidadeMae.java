package br.nivelzero;

import net.minecraft.entity.monster.EntityMob;
import net.minecraft.world.World;

/** Existe apenas no cliente de quem esta no trauma: sem IA e sem dano real. */
public class EntidadeMae extends EntityMob {
    public EntidadeMae(World w) {
        super(w);
        setSize(0.6F, 1.95F);
    }
}
