package br.nivelzero;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class RenderBacteria extends RenderLiving<EntidadeBacteria> {
    private static final ResourceLocation TEXTURA = new ResourceLocation(NivelZero.ID, "textures/entity/bacteria.png");

    public RenderBacteria(RenderManager m) {
        super(m, new ModeloBacteria(), 0.5F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntidadeBacteria e) {
        return TEXTURA;
    }
}
