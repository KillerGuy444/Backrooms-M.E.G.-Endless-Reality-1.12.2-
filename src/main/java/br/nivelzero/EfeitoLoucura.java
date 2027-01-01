package br.nivelzero;

import net.minecraft.potion.Potion;

/** Visao torta. O desenho e feito no cliente. */
public class EfeitoLoucura extends Potion {
    public EfeitoLoucura() {
        super(true, 0x5A1E1E);
        setRegistryName(NivelZero.ID, "loucura");
    }

    public String getName() {
        return "effect.backroomsmeg.loucura";
    }
}
