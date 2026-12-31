package br.nivelzero;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/** Forma real: cinza, ensanguentada, boca vertical do rosto a barriga e olhos brancos. */
public class ModeloLadrao extends ModelBase {
    private final boolean soCabeca;
    private final ModelRenderer cabeca, olhos, peito, barriga, bracoD, bracoE, pernaD, pernaE;

    public ModeloLadrao() {
        this(false);
    }

    public ModeloLadrao(boolean soCabeca) {
        this.soCabeca = soCabeca;
        textureWidth = 128;
        textureHeight = 64;
        cabeca = caixa(0, 0, 0, -16, -1);
        cabeca.addBox(-4F, -9F, -4F, 8, 10, 8);
        olhos = caixa(104, 20, 0, -16, -1);
        olhos.addBox(-3F, -7F, -4.4F, 2, 1, 1);
        olhos.addBox(1F, -7F, -4.4F, 2, 1, 1);
        peito = caixa(32, 0, 0, -16, 0);
        peito.addBox(-7F, 0F, -3.5F, 14, 10, 7);
        barriga = caixa(74, 0, 0, -6, 0);
        barriga.addBox(-4.5F, 0F, -2.5F, 9, 8, 5);
        bracoD = braco(-9);
        bracoE = braco(9);
        pernaD = perna(-3);
        pernaE = perna(3);
    }

    private ModelRenderer caixa(int u, int v, float x, float y, float z) {
        ModelRenderer r = new ModelRenderer(this, u, v);
        r.setRotationPoint(x, y, z);
        return r;
    }

    private ModelRenderer braco(float x) {
        ModelRenderer b = caixa(0, 20, x, -14, 0);
        b.addBox(-2F, -2F, -2F, 4, 14, 4);
        b.setTextureOffset(16, 20).addBox(-1.5F, 12F, -1.5F, 3, 13, 3);
        for (int i = -1; i <= 1; i++) b.setTextureOffset(28, 20).addBox(i * 1.3F - 0.5F, 25F, -1F, 1, 4, 1);
        return b;
    }

    private ModelRenderer perna(float x) {
        ModelRenderer p = caixa(36, 20, x, 2, 0);
        p.addBox(-2.5F, 0F, -2.5F, 5, 11, 5);
        p.setTextureOffset(56, 20).addBox(-2F, 11F, -2F, 4, 11, 4);
        return p;
    }

    @Override
    public void render(Entity e, float passo, float forca, float idade, float yaw, float pitch, float escala) {
        float anda = MathHelper.cos(passo * 0.66F) * forca;
        pernaD.rotateAngleX = anda;
        pernaE.rotateAngleX = -anda;
        bracoD.rotateAngleX = -0.2F - anda * 0.7F;
        bracoE.rotateAngleX = -0.2F + anda * 0.7F;
        bracoD.rotateAngleZ = 0.12F + MathHelper.sin(idade * 0.11F) * 0.04F;
        bracoE.rotateAngleZ = -bracoD.rotateAngleZ;
        cabeca.rotateAngleY = olhos.rotateAngleY = yaw * 0.017453F;
        cabeca.render(escala);
        if (!soCabeca) {
            for (ModelRenderer r : new ModelRenderer[]{peito, barriga, bracoD, bracoE, pernaD, pernaE}) r.render(escala);
        }
        // olhos sempre acesos
        int luz = e.getBrightnessForRender();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);
        olhos.render(escala);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, luz % 65536, luz / 65536);
    }
}
