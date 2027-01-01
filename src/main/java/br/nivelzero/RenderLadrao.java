package br.nivelzero;

import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

public class RenderLadrao extends RenderLiving<EntidadeLadrao> {
    private static final ResourceLocation ARGILA = new ResourceLocation(NivelZero.ID, "textures/entity/ladrao.png");
    private final ModeloLadrao monstro = new ModeloLadrao();
    private final ModelPlayer normal = dupe(false);
    private final ModelPlayer fino = dupe(true);

    public RenderLadrao(RenderManager m) {
        super(m, new ModelPlayer(0.0F, false), 0.5F);
    }

    private static ModelPlayer dupe(boolean bracosFinos) {
        return new ModelPlayer(0.0F, bracosFinos) {
            @Override
            public void setRotationAngles(float a, float b, float c, float d, float e, float f, Entity entidade) {
                super.setRotationAngles(a, b, c, d, e, f, entidade);
                float inclina = ((EntidadeLadrao) entidade).fase() == 2 ? 0.7F : 0.0F;
                bipedHead.rotateAngleZ = inclina;
                bipedHeadwear.rotateAngleZ = inclina;
            }
        };
    }

    /** O jogador copiado, como o cliente o desenha (assim vale a mesma skin, inclusive de mods de skin). */
    private static AbstractClientPlayer copiado(EntidadeLadrao e) {
        if (e.peleDe().isEmpty()) return null;
        EntityPlayer p = e.world.getPlayerEntityByUUID(UUID.fromString(e.peleDe()));
        return p instanceof AbstractClientPlayer ? (AbstractClientPlayer) p : null;
    }

    @Override
    protected void preRenderCallback(EntidadeLadrao e, float parcial) {
        if (e.fase() == 3) net.minecraft.client.renderer.GlStateManager.scale(0.82F, 0.82F, 0.82F); // 2,5 blocos
    }

    @Override
    public void doRender(EntidadeLadrao e, double x, double y, double z, float yaw, float parcial) {
        if (e.fase() == 3) {
            mainModel = monstro;
        } else {
            AbstractClientPlayer p = copiado(e);
            ModelPlayer modelo = p != null && "slim".equals(p.getSkinType()) ? fino : normal;
            modelo.isSneak = e.isSneaking();
            mainModel = modelo;
        }
        super.doRender(e, x, y, z, yaw, parcial);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntidadeLadrao e) {
        if (e.fase() == 3) return ARGILA;
        AbstractClientPlayer p = copiado(e);
        if (p != null) return p.getLocationSkin();
        if (!e.peleDe().isEmpty() && Minecraft.getMinecraft().getConnection() != null) {
            NetworkPlayerInfo info = Minecraft.getMinecraft().getConnection().getPlayerInfo(UUID.fromString(e.peleDe()));
            if (info != null) return info.getLocationSkin();
        }
        return DefaultPlayerSkin.getDefaultSkinLegacy();
    }
}
