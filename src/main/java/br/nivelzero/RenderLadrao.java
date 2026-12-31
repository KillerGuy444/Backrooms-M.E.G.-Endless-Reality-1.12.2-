package br.nivelzero;

import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

public class RenderLadrao extends RenderLiving<EntidadeLadrao> {
    private static final ResourceLocation ARGILA = new ResourceLocation(NivelZero.ID, "textures/entity/ladrao.png");
    private final ModeloLadrao monstro = new ModeloLadrao();
    private final ModelPlayer dupe;

    public RenderLadrao(RenderManager m) {
        super(m, new ModelPlayer(0.0F, false), 0.5F);
        dupe = new ModelPlayer(0.0F, false) {
            @Override
            public void setRotationAngles(float a, float b, float c, float d, float e, float f, Entity entidade) {
                super.setRotationAngles(a, b, c, d, e, f, entidade);
                float inclina = ((EntidadeLadrao) entidade).fase() == 2 ? 0.7F : 0.0F;
                bipedHead.rotateAngleZ = inclina;
                bipedHeadwear.rotateAngleZ = inclina;
            }
        };
    }

    @Override
    public void doRender(EntidadeLadrao e, double x, double y, double z, float yaw, float parcial) {
        if (e.fase() == 3) {
            mainModel = monstro;
        } else {
            dupe.isSneak = e.isSneaking();
            mainModel = dupe;
        }
        super.doRender(e, x, y, z, yaw, parcial);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntidadeLadrao e) {
        if (e.fase() == 3) return ARGILA;
        if (!e.peleDe().isEmpty() && Minecraft.getMinecraft().getConnection() != null) {
            NetworkPlayerInfo info = Minecraft.getMinecraft().getConnection().getPlayerInfo(UUID.fromString(e.peleDe()));
            if (info != null) return info.getLocationSkin();
        }
        return DefaultPlayerSkin.getDefaultSkinLegacy();
    }
}
