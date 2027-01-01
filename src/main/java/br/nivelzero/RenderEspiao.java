package br.nivelzero;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class RenderEspiao extends RenderLiving<EntidadeEspiao> {
    private static final ResourceLocation TEXTURA = new ResourceLocation(NivelZero.ID, "textures/entity/ladrao.png");

    public RenderEspiao(RenderManager m) {
        super(m, new ModeloLadrao(true), 0.0F);
    }

    @Override
    protected void preRenderCallback(EntidadeEspiao e, float parcial) {
        net.minecraft.client.renderer.GlStateManager.scale(0.82F, 0.82F, 0.82F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntidadeEspiao e) {
        return TEXTURA;
    }
}
