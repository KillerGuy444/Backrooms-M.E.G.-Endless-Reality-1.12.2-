package br.nivelzero;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

public class ModeloBacteria extends ModelBase {
    private final ModelRenderer cabeca, tronco, bracoD, bracoE, pernaD, pernaE;

    public ModeloBacteria() {
        textureWidth = 64;
        textureHeight = 64;
        cabeca = new ModelRenderer(this, 0, 0);
        cabeca.setRotationPoint(0F, -17F, 0F);
        cabeca.addBox(-3F, -5F, -3F, 6, 6, 6);
        cabeca.addBox(-3F, -7F, -3F, 6, 2, 6);
        cabeca.addBox(-7F, -2F, -1F, 3, 1, 2);
        cabeca.addBox(4F, -2F, -1F, 3, 1, 2);
        cabeca.addBox(-7F, -4F, -1F, 1, 2, 2);
        cabeca.addBox(6F, -4F, -1F, 1, 2, 2);
        tronco = new ModelRenderer(this, 0, 0);
        tronco.setRotationPoint(0F, -16F, 0F);
        tronco.addBox(-7F, 0F, -1F, 14, 2, 2);
        tronco.addBox(-1F, 2F, -1F, 1, 6, 1);
        tronco.addBox(0F, 7F, -1F, 1, 6, 1);
        tronco.addBox(-1F, 12F, -1F, 1, 7, 1);
        tronco.addBox(-3F, 18F, -1F, 6, 2, 2);
        bracoD = new ModelRenderer(this, 0, 0);
        bracoD.setRotationPoint(-8F, -15F, 0F);
        bracoD.addBox(-1F, 0F, -1F, 2, 14, 2);
        bracoD.addBox(-1F, 14F, -1F, 2, 14, 2);
        bracoD.addBox(-2F, 28F, 0F, 1, 5, 1);
        bracoD.addBox(0F, 28F, 0F, 1, 6, 1);
        bracoD.addBox(-3F, 27F, 0F, 1, 4, 1);
        bracoE = new ModelRenderer(this, 0, 0);
        bracoE.setRotationPoint(8F, -15F, 0F);
        bracoE.addBox(-1F, 0F, -1F, 2, 14, 2);
        bracoE.addBox(-1F, 14F, -1F, 2, 14, 2);
        bracoE.addBox(-2F, 28F, 0F, 1, 5, 1);
        bracoE.addBox(0F, 28F, 0F, 1, 6, 1);
        bracoE.addBox(2F, 27F, 0F, 1, 4, 1);
        pernaD = new ModelRenderer(this, 0, 0);
        pernaD.setRotationPoint(-3F, 4F, 0F);
        pernaD.addBox(-1F, 0F, -1F, 2, 10, 2);
        pernaD.addBox(-1F, 10F, -1F, 1, 10, 1);
        pernaD.addBox(-2F, 19F, -2F, 3, 1, 3);
        pernaE = new ModelRenderer(this, 0, 0);
        pernaE.setRotationPoint(3F, 4F, 0F);
        pernaE.addBox(-1F, 0F, -1F, 2, 10, 2);
        pernaE.addBox(-1F, 10F, -1F, 1, 10, 1);
        pernaE.addBox(-2F, 19F, -2F, 3, 1, 3);
    }

    @Override
    public void render(Entity e, float passo, float forca, float idade, float yaw, float pitch, float escala) {
        float anda = MathHelper.cos(passo * 0.66F) * forca;
        pernaD.rotateAngleX = anda;
        pernaE.rotateAngleX = -anda;
        bracoD.rotateAngleX = -anda * 0.6F;
        bracoE.rotateAngleX = anda * 0.6F;
        bracoD.rotateAngleZ = 0.06F + MathHelper.sin(idade * 0.1F) * 0.04F;
        bracoE.rotateAngleZ = -bracoD.rotateAngleZ;
        cabeca.rotateAngleY = yaw * 0.017453F;
        tronco.rotateAngleY = MathHelper.sin(idade * 0.7F) * 0.08F;
        cabeca.render(escala);
        tronco.render(escala);
        bracoD.render(escala);
        bracoE.render(escala);
        pernaD.render(escala);
        pernaE.render(escala);
    }
}
