package br.nivelzero;

import net.minecraft.entity.monster.EntityMob;
import net.minecraft.world.World;

/** So existe no cliente: a cabeca que espia nas quinas. */
public class EntidadeEspiao extends EntityMob {
    public EntidadeEspiao(World w) {
        super(w);
        setSize(0.5F, 2.4F);
        noClip = true;
    }
}
