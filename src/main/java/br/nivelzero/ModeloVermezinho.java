package br.nivelzero;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

public class ModeloVermezinho extends ModelBase {
    private final ModelRenderer[] corpo = new ModelRenderer[5];
    private final ModelRenderer[] abas = new ModelRenderer[4];

    public ModeloVermezinho() {
        textureWidth = 128;
        textureHeight = 64;
        for (int i = 0; i < corpo.length; i++) {
            int lado = 14 - i * 2;
            corpo[i] = new ModelRenderer(this, 0, 0);
            corpo[i].addBox(-lado / 2F, -lado / 2F, -3.5F, lado, lado, 7);
            corpo[i].setRotationPoint(0, 24 - lado / 2F, -11 + i * 5.5F);
        }
        // Quatro abas em volta da boca, com dentes
        float[][] pos = {{0, -7}, {0, 7}, {-7, 0}, {7, 0}};
        for (int i = 0; i < 4; i++) {
            boolean horizontal = i < 2;
            abas[i] = new ModelRenderer(this, 48, 0);
            abas[i].addBox(horizontal ? -5 : -1, horizontal ? -1 : -5, -7, horizontal ? 10 : 2, horizontal ? 2 : 10, 7);
            abas[i].setRotationPoint(pos[i][0], pos[i][1], -3.5F);
            for (int d = -1; d <= -1; d++) {
                ModelRenderer dente = new ModelRenderer(this, 0, 32);
                float x = horizontal ? d : (i == 2 ? 1 : -2);
                float y = horizontal ? (i == 0 ? 1 : -2) : d;
                dente.addBox(x, y, -6, 1, 1, 1);
                abas[i].addChild(dente);
            }
            corpo[0].addChild(abas[i]);
        }
    }

    @Override
    public void render(Entity e, float passo, float forca, float idade, float yaw, float pitch, float escala) {
        for (int i = 0; i < corpo.length; i++) {
            corpo[i].rotationPointX = MathHelper.sin(idade * 0.25F - i * 0.9F) * (0.5F + forca * 2F);
        }
        float abre = 0.35F + MathHelper.sin(idade * 0.3F) * 0.15F + forca * 0.3F;
        abas[0].rotateAngleX = abre;
        abas[1].rotateAngleX = -abre;
        abas[2].rotateAngleY = -abre;
        abas[3].rotateAngleY = abre;
        for (ModelRenderer r : corpo) r.render(escala);
    }
}
