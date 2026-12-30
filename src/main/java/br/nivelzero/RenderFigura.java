package br.nivelzero;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;

public class RenderFigura<T extends EntityLiving> extends RenderBiped<T> {
    private final ResourceLocation textura;
    private final float tamanho;

    public RenderFigura(RenderManager m, String nome, float tamanho) {
        super(m, new ModelBiped(0.0F, 0.0F, 64, 32), 0.5F);
        this.textura = new ResourceLocation(NivelZero.ID, "textures/entity/" + nome + ".png");
        this.tamanho = tamanho;
    }

    @Override
    protected ResourceLocation getEntityTexture(T e) {
        return textura;
    }

    @Override
    protected void preRenderCallback(T e, float parcial) {
        GlStateManager.scale(tamanho, tamanho, tamanho);
    }
}
