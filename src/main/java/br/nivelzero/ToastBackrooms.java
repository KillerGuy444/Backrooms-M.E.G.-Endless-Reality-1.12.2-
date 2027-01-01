package br.nivelzero;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.toasts.GuiToast;
import net.minecraft.client.gui.toasts.IToast;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Aviso de conquista com o quadriculado amarelo e borda mais escura. */
@SideOnly(Side.CLIENT)
public class ToastBackrooms implements IToast {
    private static final ResourceLocation FUNDO = new ResourceLocation(NivelZero.ID, "textures/gui/conquista_fundo.png");
    private static final ResourceLocation BORDA = new ResourceLocation(NivelZero.ID, "textures/gui/conquista_borda.png");
    private final String nome;

    private ToastBackrooms(String nome) { this.nome = nome; }

    public static void mostrar(final String nome) {
        Minecraft.getMinecraft().addScheduledTask(() -> Minecraft.getMinecraft().getToastGui().add(new ToastBackrooms(nome)));
    }

    @Override
    public IToast.Visibility draw(GuiToast gui, long tempo) {
        Minecraft mc = Minecraft.getMinecraft();
        GlStateManager.color(1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bindTexture(BORDA);
        Gui.drawModalRectWithCustomSizedTexture(0, 0, 0, 0, 160, 32, 32, 32);
        mc.getTextureManager().bindTexture(FUNDO);
        Gui.drawModalRectWithCustomSizedTexture(3, 3, 3, 3, 154, 26, 32, 32);
        mc.fontRenderer.drawStringWithShadow("Backrooms", 30, 6, 0xFFF25A);
        String titulo = I18n.format("backroomsmeg.conquista." + nome);
        int largura = mc.fontRenderer.getStringWidth(titulo);
        float escala = largura > 125 ? 125F / largura : 1F;
        GlStateManager.pushMatrix();
        GlStateManager.translate(30, 18, 0);
        GlStateManager.scale(escala, escala, 1F);
        mc.fontRenderer.drawStringWithShadow(titulo, 0, 0, 0xFFFFFF);
        GlStateManager.popMatrix();
        RenderHelper.enableGUIStandardItemLighting();
        mc.getRenderItem().renderItemAndEffectIntoGUI((EntityLivingBase) null, new ItemStack(Registro.PAPEL), 8, 8);
        RenderHelper.disableStandardItemLighting();
        return tempo >= 5000L ? IToast.Visibility.HIDE : IToast.Visibility.SHOW;
    }
}
