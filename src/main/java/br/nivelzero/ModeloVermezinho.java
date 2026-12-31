package br.nivelzero;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/** Verme da Memoria: corpo em arco, boca redonda com quatro presas negras, olhos e espinhos. */
public class ModeloVermezinho extends ModelBase {
    private final ModelRenderer[] corpo = new ModelRenderer[6];
    private final ModelRenderer[] presas = new ModelRenderer[4];

    public ModeloVermezinho() {
        textureWidth = 128;
        textureHeight = 64;
        int[] lados = {12, 11, 10, 10, 8, 6};
        float[] altura = {8, 6, 2, 0, 0, 0};
        for (int i = 0; i < corpo.length; i++) {
            int s = lados[i];
            float m = s / 2F;
            corpo[i] = new ModelRenderer(this, 0, i == 0 ? 0 : 20);
            corpo[i].addBox(-m, -m, -3F, s, s, 6);
            corpo[i].setRotationPoint(0, 24 - m - altura[i], -12 + i * 5F);
            if (i > 0 && i < 5) {
                corpo[i].setTextureOffset(100, 0).addBox(i % 2 == 0 ? m - 1F : -m - 1F, -2F, -1F, 2, 2, 2);
                corpo[i].setTextureOffset(64, 0).addBox(-0.5F, -m - 3F, 0F, 1, 3, 1);
            }
        }
        float[][] cantos = {{-5, -5}, {5, -5}, {-5, 5}, {5, 5}};
        for (int i = 0; i < 4; i++) {
            presas[i] = new ModelRenderer(this, 64, 0);
            presas[i].setRotationPoint(cantos[i][0], cantos[i][1], -3F);
            presas[i].addBox(-1.5F, -1.5F, -4F, 3, 3, 4);
            float dx = cantos[i][0] < 0 ? 0.7F : -1.7F;
            float dy = cantos[i][1] < 0 ? 0.7F : -1.7F;
            presas[i].addBox(dx, dy, -7F, 1, 1, 3);
            presas[i].setTextureOffset(100, 8).addBox(cantos[i][0] < 0 ? 2F : -3F, cantos[i][1] < 0 ? 2F : -3F, -1F, 1, 1, 1);
            corpo[0].addChild(presas[i]);
        }
    }

    @Override
    public void render(Entity e, float passo, float forca, float idade, float yaw, float pitch, float escala) {
        for (int i = 0; i < corpo.length; i++) {
            corpo[i].rotationPointX = MathHelper.sin(idade * 0.3F - i * 0.9F) * (0.6F + forca * 2.5F);
        }
        float morde = MathHelper.sin(idade * 0.35F) * 0.18F + forca * 0.25F;
        for (int i = 0; i < 4; i++) {
            presas[i].rotateAngleY = (i % 2 == 0 ? 1 : -1) * morde;
            presas[i].rotateAngleX = (i < 2 ? -1 : 1) * morde;
        }
        for (ModelRenderer r : corpo) r.render(escala);
    }
}
