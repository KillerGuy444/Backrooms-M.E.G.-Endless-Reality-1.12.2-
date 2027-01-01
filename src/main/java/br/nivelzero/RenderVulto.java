package br.nivelzero;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class RenderVulto extends RenderLiving<EntidadeVulto> {
    private static final ResourceLocation TEXTURA = new ResourceLocation(NivelZero.ID, "textures/entity/vulto.png");

    public RenderVulto(RenderManager m) {
        super(m, new ModelBiped(0.0F, 0.0F, 64, 32), 0.0F);
    }

    @Override
    public void doRender(EntidadeVulto e, double x, double y, double z, float yaw, float parcial) {
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.alphaFunc(516, 0.003921569F);
        super.doRender(e, x, y, z, yaw, parcial);
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.disableBlend();
    }

    @Override
    protected ResourceLocation getEntityTexture(EntidadeVulto e) {
        return TEXTURA;
    }
}
