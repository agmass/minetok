package org.agmas.minetok.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.agmas.minetok.client.render.Phone;
import org.agmas.minetok.client.render.PhoneTextureRenderer;
import org.spongepowered.asm.mixin.Mixin;

//? if >1.21.1 {
//? if <26.3
//import com.mojang.blaze3d.systems.RenderPass;
//? if >=26.3
import com.mojang.renderpearl.api.commands.RenderPass;
import net.minecraft.client.gui.render.GuiRenderer;
//? if >=26.1
import net.minecraft.client.renderer.Projection;
//? if <26.3
//import com.mojang.blaze3d.buffers.GpuBufferSlice;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuiRenderer.class)
public class GuiRendererMixin {

    //? if <26.1 {
    /*@WrapOperation(method = "draw", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ProjectionMatrixBuffer;getBuffer(FF)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"))
    public GpuBufferSlice override(ProjectionMatrixBuffer instance, float f, float g, Operation<GpuBufferSlice> original) {
        if (PhoneTextureRenderer.overrideColorBuffer != null) {
            return original.call(instance,720f,1280f);
        }
        return original.call(instance,f,g);
    }
    *///? } else {
    @WrapOperation(method = "draw", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Projection;setupOrtho(FFFFZ)V"))
    public void override(Projection instance, float zNear, float zFar, float width, float height, boolean invertY, Operation<Void> original) {
        if (PhoneTextureRenderer.overrideColorBuffer != null) {
            original.call(instance,zNear,zFar,720f,1280f,invertY);
            return;
        }
        original.call(instance,zNear,zFar,width,height,invertY);
    }
    //? }

    //? if <26.4 {
    /*@WrapMethod(method = "enableScissor")
    public void iDontCareAboutTheWindow(ScreenRectangle rectangle, RenderPass renderPass, Operation<Void> original) {
    *///?} else {
    @WrapMethod(method = "tryEnableScissor")
    public boolean iDontCareAboutTheWindow(ScreenRectangle rectangle, RenderPass renderPass, Operation<Boolean> original) {
    //? }
        if (PhoneTextureRenderer.overrideColorBuffer != null) {
            double left = rectangle.left();
            double top = rectangle.top();
            double right = Math.min(rectangle.right(), Phone.SCREEN_WIDTH);
            double bottom = Math.min(rectangle.bottom() , Phone.SCREEN_HEIGHT);
            renderPass.enableScissor((int)left, Phone.SCREEN_HEIGHT - (int)bottom, Math.max(0, (int)(right - left)), Math.max(0, (int)(bottom - top)));
            //? if >=26.4
            return true;
        }
        //? if >=26.4
        return
        original.call(rectangle,renderPass);

    }

}
//? } else {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
@Mixin(GuiGraphicsExtractor.class)
public class GuiRendererMixin {
    @WrapMethod(method = "applyScissor")
    public void iDontCareAboutTheWindow(ScreenRectangle screenRectangle, Operation<Void> original) {
        if (PhoneTextureRenderer.overriding) {
            int i = Phone.SCREEN_HEIGHT;
            double e = screenRectangle.left();
            double f = (double)i - (double)screenRectangle.bottom();
            double g = screenRectangle.width();
            double h = screenRectangle.height();
            RenderSystem.enableScissor((int)e, (int)f, Math.max(0, (int)g), Math.max(0, (int)h));
            return;
        }
        original.call(screenRectangle);
    }
}
*///? }