package br.nivelzero;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/** Forma real: corpulento, um olho so e mandibula caida. */
public class ModeloLadrao extends ModelBase {
    private final ModelRenderer cabeca, mandibula, corpo, bracoD, bracoE, pernaD, pernaE;

    public ModeloLadrao() {
        textureWidth = 64;
        textureHeight = 64;
        corpo = parte(0, -8, 0);
        corpo.addBox(-8F, 0F, -5F, 16, 12, 10);
        corpo.addBox(-6F, 12F, -4F, 12, 6, 8);
        cabeca = parte(0, -8, -2);
        cabeca.addBox(-4F, -8F, -4F, 8, 7, 8);
        cabeca.setTextureOffset(48, 48).addBox(0.5F, -6F, -4.5F, 2, 2, 1);
        cabeca.setTextureOffset(56, 48).addBox(1F, -5.5F, -4.8F, 1, 1, 1);
        cabeca.setTextureOffset(48, 56).addBox(-3F, -2F, -4.2F, 6, 3, 1);
        mandibula = parte(0, -7, -4);
        mandibula.addBox(-3F, 0F, -2F, 6, 3, 4);
        mandibula.rotateAngleX = 0.45F;
        bracoD = parte(-10, -6, 0);
        bracoD.addBox(-3F, -2F, -3F, 5, 24, 6);
        bracoE = parte(10, -6, 0);
        bracoE.addBox(-2F, -2F, -3F, 5, 24, 6);
        pernaD = parte(-4, 10, 0);
        pernaD.addBox(-3F, 0F, -3F, 6, 14, 6);
        pernaE = parte(4, 10, 0);
        pernaE.addBox(-3F, 0F, -3F, 6, 14, 6);
    }

    private ModelRenderer parte(float x, float y, float z) {
        ModelRenderer r = new ModelRenderer(this, 0, 0);
        r.setRotationPoint(x, y, z);
        return r;
    }

    @Override
    public void render(Entity e, float passo, float forca, float idade, float yaw, float pitch, float escala) {
        float anda = MathHelper.cos(passo * 0.66F) * forca;
        pernaD.rotateAngleX = anda;
        pernaE.rotateAngleX = -anda;
        bracoD.rotateAngleX = -anda * 0.7F;
        bracoE.rotateAngleX = anda * 0.7F;
        cabeca.rotateAngleY = yaw * 0.017453F;
        mandibula.rotateAngleX = 0.45F + MathHelper.sin(idade * 0.12F) * 0.15F;
        for (ModelRenderer r : new ModelRenderer[]{corpo, cabeca, mandibula, bracoD, bracoE, pernaD, pernaE}) r.render(escala);
    }
}
