package br.nivelzero;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/** Emaranhado de fios: cada trecho e uma caixa fina, seguindo o desenho de referencia. */
public class ModeloBacteria extends ModelBase {
    private final ModelRenderer cabeca, tronco, bracoD, bracoE, pernaD, pernaE;

    public ModeloBacteria() {
        textureWidth = 64;
        textureHeight = 64;
        bracoD = parte(-7.14F, -14.86F, 0F);
        fio(bracoD, 0.00F, 0.00F, 9, 0.172F);
        fio(bracoD, -1.54F, 8.86F, 3, 0.519F);
        fio(bracoD, -2.69F, 10.86F, 3, -0.261F);
        fio(bracoD, -2.00F, 13.43F, 7, 0.172F);
        fio(bracoD, -3.14F, 20.00F, 6, 0.287F);
        fio(bracoD, -4.74F, 25.43F, 7, 0.197F);
        fio(bracoD, -1.54F, 8.86F, 3, -0.000F);
        fio(bracoD, -1.54F, 11.43F, 2, 0.225F);
        fio(bracoD, -4.74F, 25.43F, 2, -0.261F);
        fio(bracoD, -4.29F, 27.14F, 2, 1.107F);
        fio(bracoD, -6.00F, 31.71F, 4, 0.675F);
        fio(bracoD, -8.29F, 34.57F, 4, 0.510F);
        fio(bracoD, -6.00F, 31.71F, 7, 0.111F);
        fio(bracoD, -6.00F, 31.71F, 6, -0.468F);
        bracoE = parte(7.43F, -16.00F, 0F);
        fio(bracoE, 0.00F, 0.00F, 6, -0.848F);
        fio(bracoE, 3.89F, 3.43F, 9, 0.103F);
        fio(bracoE, 2.97F, 12.29F, 5, -0.225F);
        fio(bracoE, 3.89F, 16.29F, 7, -0.091F);
        fio(bracoE, 4.46F, 22.57F, 11, -0.192F);
        fio(bracoE, 0.00F, 0.00F, 6, -0.095F);
        fio(bracoE, 0.57F, 6.00F, 6, -0.512F);
        fio(bracoE, 3.14F, 10.57F, 5, 0.037F);
        fio(bracoE, 2.97F, 15.14F, 3, 0.173F);
        fio(bracoE, 2.57F, 17.43F, 10, -0.274F);
        fio(bracoE, 5.14F, 26.57F, 7, -0.207F);
        fio(bracoE, 6.40F, 32.57F, 7, 0.292F);
        fio(bracoE, 6.40F, 32.57F, 7, -0.255F);
        fio(bracoE, 6.40F, 32.57F, 7, -0.678F);
        pernaD = parte(-1.71F, 4.29F, 0F);
        fio(pernaD, 0.00F, 0.00F, 4, 0.611F);
        fio(pernaD, -2.00F, 2.86F, 6, 0.493F);
        fio(pernaD, -4.46F, 7.43F, 3, 0.139F);
        fio(pernaD, -4.86F, 10.29F, 3, -0.328F);
        fio(pernaD, -3.89F, 13.14F, 3, 0.197F);
        fio(pernaD, -4.46F, 16.00F, 4, -0.197F);
        fio(pernaD, -1.43F, 2.86F, 2, -0.644F);
        fio(pernaD, -0.57F, 4.00F, 6, 0.692F);
        fio(pernaD, -3.89F, 8.00F, 3, -0.000F);
        fio(pernaD, -3.89F, 10.86F, 3, 0.245F);
        pernaE = parte(-0.29F, 4.29F, 0F);
        fio(pernaE, 0.00F, 0.00F, 4, -0.942F);
        fio(pernaE, 3.14F, 2.29F, 4, -0.699F);
        fio(pernaE, 5.54F, 5.14F, 4, -0.510F);
        fio(pernaE, 7.14F, 8.00F, 2, 0.492F);
        fio(pernaE, 6.29F, 9.60F, 3, 2.246F);
        fio(pernaE, 4.29F, 8.00F, 3, 1.052F);
        fio(pernaE, 2.29F, 9.14F, 3, -0.359F);
        fio(pernaE, 3.14F, 11.43F, 5, -0.785F);
        fio(pernaE, 6.57F, 14.86F, 4, -0.197F);
        fio(pernaE, 7.26F, 18.29F, 3, 0.908F);
        fio(pernaE, 5.43F, 19.71F, 6, 3.037F);
        fio(pernaE, 4.86F, 14.29F, 10, -3.079F);
        fio(pernaE, 0.00F, 0.00F, 7, -1.175F);
        fio(pernaE, 5.89F, 2.46F, 2, 0.934F);
        tronco = parte(0.00F, -14.86F, 0F);
        fio(tronco, 0.00F, 0.57F, 2, 0.675F);
        fio(tronco, -1.14F, 2.00F, 4, -0.033F);
        fio(tronco, -1.03F, 5.43F, 3, -0.639F);
        fio(tronco, 0.46F, 7.43F, 3, 0.522F);
        fio(tronco, -0.86F, 9.71F, 4, -0.396F);
        fio(tronco, 0.46F, 12.86F, 5, 0.470F);
        fio(tronco, -1.43F, 16.57F, 2, -0.142F);
        fio(tronco, 0.00F, 0.57F, 2, -0.833F);
        fio(tronco, 1.26F, 1.71F, 5, -0.040F);
        fio(tronco, 1.43F, 6.00F, 2, 0.785F);
        fio(tronco, 0.00F, 7.43F, 6, -0.084F);
        fio(tronco, 0.46F, 12.86F, 4, 0.261F);
        fio(tronco, -0.46F, 16.29F, 3, 0.291F);
        fio(tronco, -7.14F, 0.00F, 2, -2.159F);
        fio(tronco, -5.43F, -1.14F, 6, -1.363F);
        fio(tronco, 0.00F, 0.00F, 8, -1.834F);
        fio(tronco, 7.43F, -2.00F, 4, -1.471F);
        fio(tronco, -7.14F, 0.00F, 5, -1.438F);
        fio(tronco, -2.86F, 0.57F, 3, -1.768F);
        fio(tronco, 0.00F, 0.00F, 5, -1.831F);
        fio(tronco, 4.29F, -1.14F, 4, -1.571F);
        cabeca = parte(0F, -14.86F, 0F);
        cabeca.addBox(-1.5F, -2F, -1.5F, 3, 3, 3);
        cabeca.addBox(-5F, -6F, -2F, 4, 4, 4);
        cabeca.addBox(-1F, -5F, -1.5F, 2, 3, 3);
        cabeca.addBox(1F, -7F, -2F, 5, 5, 4);
        cabeca.addBox(2F, -9F, -1F, 3, 2, 2);
        cabeca.addBox(-7F, -3F, -0.5F, 2, 1, 1);
        cabeca.addBox(6F, -3F, -0.5F, 1, 1, 1);
    }

    private ModelRenderer parte(float x, float y, float z) {
        ModelRenderer r = new ModelRenderer(this, 0, 0);
        r.setRotationPoint(x, y, z);
        return r;
    }

    private void fio(ModelRenderer pai, float x, float y, int comprimento, float angulo) {
        ModelRenderer f = parte(x, y, 0F);
        f.addBox(-0.5F, 0F, -0.5F, 1, comprimento, 1);
        f.rotateAngleZ = angulo;
        pai.addChild(f);
    }

    @Override
    public void render(Entity e, float passo, float forca, float idade, float yaw, float pitch, float escala) {
        float anda = MathHelper.cos(passo * 0.66F) * forca;
        pernaD.rotateAngleX = anda;
        pernaE.rotateAngleX = -anda;
        bracoD.rotateAngleX = -anda * 0.6F;
        bracoE.rotateAngleX = anda * 0.6F;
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
