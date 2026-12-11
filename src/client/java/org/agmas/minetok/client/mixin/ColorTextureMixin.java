package org.agmas.minetok.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.pipeline.RenderTarget;

//? if >1.21.1 {
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
//? }
import org.agmas.minetok.client.render.PhoneTextureRenderer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(RenderTarget.class)
public class ColorTextureMixin {

    //? if >1.21.1 {
    @WrapMethod(method = "getColorTexture")
    public GpuTexture override(Operation<GpuTexture> original) {
        if (PhoneTextureRenderer.overrideColorBuffer != null) {
            return PhoneTextureRenderer.overrideColorBuffer;
        }
        return original.call();
    }

    @WrapMethod(method = "getColorTextureView")
    public GpuTextureView overrideView(Operation<GpuTextureView> original) {
        if (PhoneTextureRenderer.overrideColorViewBuffer != null) {
            return PhoneTextureRenderer.overrideColorViewBuffer;
        }
        return original.call();
    }

    //? }
}
