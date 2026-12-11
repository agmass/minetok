package org.agmas.minetok.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.WindowRenderState;
import org.agmas.minetok.client.MinetokClient;
import org.agmas.minetok.client.render.Phone;
import org.agmas.minetok.client.render.PhoneTextureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuiGraphicsExtractor.class)
public class ReplaceScissorStackMixin {

    //? if >=26.2 <26.4 {
    /*@WrapOperation(method = "<init>(Lnet/minecraft/client/Minecraft;Lorg/joml/Matrix3x2fStack;Lnet/minecraft/client/renderer/state/gui/GuiRenderState;II)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;guiWidth()I"))
    public int x(GuiGraphicsExtractor instance, Operation<Integer> original) {
        if (MinetokClient.currentlyRendering_phone != null) {
            return Phone.SCREEN_HEIGHT;
        }
        return original.call(instance);
    }
    @WrapOperation(method = "<init>(Lnet/minecraft/client/Minecraft;Lorg/joml/Matrix3x2fStack;Lnet/minecraft/client/renderer/state/gui/GuiRenderState;II)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;guiHeight()I"))
    public int y(GuiGraphicsExtractor instance, Operation<Integer> original) {
        if (MinetokClient.currentlyRendering_phone != null) {
            return Phone.SCREEN_HEIGHT;
        }
        return original.call(instance);
    }*/
    //? } <=26.4 {
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;guiHeight()I"))
    public int y(GuiGraphicsExtractor instance, Operation<Integer> original) {
        if (MinetokClient.currentlyRendering_phone != null) {
            return Phone.SCREEN_HEIGHT;
        }
        return original.call(instance);
    }
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;guiWidth()I"))
    public int x(GuiGraphicsExtractor instance, Operation<Integer> original) {
        if (MinetokClient.currentlyRendering_phone != null) {
            return Phone.SCREEN_HEIGHT;
        }
        return original.call(instance);
    }
    //? }

}