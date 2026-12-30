package br.nivelzero;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class RenderVermezinho extends RenderLiving<EntidadeVermezinho> {
    private static final ResourceLocation TEXTURA = new ResourceLocation(NivelZero.ID, "textures/entity/vermezinho.png");

    public RenderVermezinho(RenderManager m) {
        super(m, new ModeloVermezinho(), 0.8F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntidadeVermezinho e) {
        return TEXTURA;
    }
}
