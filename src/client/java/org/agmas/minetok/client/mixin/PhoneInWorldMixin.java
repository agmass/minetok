package org.agmas.minetok.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
//? if >=26.3 {
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
//? }
//? if >1.21.1 {
import net.minecraft.util.EasingType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
//? } else {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
*///? }
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.agmas.minetok.client.MinetokClient;
import org.agmas.minetok.init.ModItems;
import org.agmas.minetok.item.PhoneItem;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class PhoneInWorldMixin {


    //? if >1.21.1 {
    //? if <26.3 {
    /*@Shadow
    protected abstract void renderPlayerArm(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int i, float f, float g, HumanoidArm humanoidArm);
    @Shadow
    @Final
    private ItemModelResolver itemModelResolver;
    *///? } else <26.4 {
    /*@Shadow
    protected abstract void renderPlayerArm(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, float inverseArmHeight, float attackValue, HumanoidArm arm, PlayerRenderState playerState);
    *///? } else {
    @Shadow
    protected abstract void submitPlayerArm(PoseStack par1, SubmitNodeCollector par2, int par3, float par4, float par5, InteractionHand par6, HumanoidArm par7, PlayerRenderState par8);
    //? }
    //? } else {
    /*@Shadow
    protected abstract void renderPlayerArm(PoseStack par1, MultiBufferSource par2, int par3, float par4, float par5, HumanoidArm par6);


    @Shadow
    @Final
    private ItemRenderer itemRenderer;

    *///? }


    //? if <26.3 {
    /*//? if <26.2
    //@WrapMethod(method = "renderArmWithItem")
    //? if >=26.2
    @WrapMethod(method = "submitArmWithItem")
    //? if >1.21.1
    public void disableWhenWatchingCams(AbstractClientPlayer abstractClientPlayer, float f, float g, InteractionHand interactionHand, float h, ItemStack itemStack, float i, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int j, Operation<Void> original) {
    //? if <=1.21.1
    //public void disableWhenWatchingCams(AbstractClientPlayer abstractClientPlayer, float f, float g, InteractionHand interactionHand, float h, ItemStack itemStack, float i, PoseStack poseStack, MultiBufferSource submitNodeCollector, int j, Operation<Void> original) {
        if (abstractClientPlayer.isUsingItem() && abstractClientPlayer.getActiveItem().getItem() instanceof PhoneItem) {
            if (abstractClientPlayer.getUsedItemHand().equals(interactionHand) {
                poseStack.pushPose();
                poseStack.translate(0.15f,0,0);
                poseStack.pushPose();
                renderPlayerArm(poseStack,submitNodeCollector,j,i,abstractClientPlayer.getMainArm().equals(HumanoidArm.LEFT) ? h : 0,HumanoidArm.LEFT);
                poseStack.popPose();
                poseStack.popPose();

                poseStack.pushPose();
                poseStack.translate(-0.15f,0,0);
                renderPlayerArm(poseStack,submitNodeCollector,j,i,abstractClientPlayer.getMainArm().equals(HumanoidArm.RIGHT) ? h : 0,HumanoidArm.RIGHT);
                poseStack.popPose();

                //? if >1.21.1 {
                ItemStackRenderState itemStackRenderState = new ItemStackRenderState();
                itemModelResolver.updateForTopItem(itemStackRenderState, itemStack, ItemDisplayContext.NONE, abstractClientPlayer.level(), abstractClientPlayer, abstractClientPlayer.getId());
                MinetokClient.phone.renderInHand(poseStack, submitNodeCollector, itemStackRenderState,j,abstractClientPlayer.getTicksUsingItem(f));
                //? } else {

                /^poseStack.pushPose();
                poseStack.translate(-0.1f,0.0f,-13.5f);
                poseStack.scale(20,20,20);
                itemRenderer.render(itemStack, ItemDisplayContext.NONE, false, poseStack, submitNodeCollector, j, OverlayTexture.NO_OVERLAY,
                        itemRenderer.getModel(itemStack, abstractClientPlayer.level(),abstractClientPlayer,0));
                poseStack.popPose();
                MinetokClient.phone.renderInHand(poseStack,submitNodeCollector,j,abstractClientPlayer.getTicksUsingItem());
                ^///? }
            }
            return;
        }
        original.call(abstractClientPlayer,f,g,interactionHand,h,itemStack,i,poseStack,submitNodeCollector,j);
    }
     *///? } else if >=26.3 {
    @WrapMethod(method = "submitArmWithItem")
    public void disableWhenWatchingCams(PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState state, float partialTicks, float xRot, InteractionHand hand, float attack, ItemStack itemStack, float inverseArmHeight, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, Operation<Void> original) {
        //~ !identify
        if (playerState.avatarRenderState.isUsingItem && playerState.avatarRenderState.getUseItemStackForArm(playerState.avatarRenderState.useItemHand.asArm(playerState.avatarRenderState.mainArm)).getItem() instanceof PhoneItem) {
            if (hand.equals(playerState.avatarRenderState.useItemHand)) {
                poseStack.pushPose();
                poseStack.translate(0.15f, 0, 0);
                //? if <26.4
                //renderPlayerArm(poseStack, submitNodeCollector, lightCoords, inverseArmHeight, 0, HumanoidArm.LEFT, playerState);
                poseStack.popPose();
                poseStack.pushPose();
                poseStack.translate(-0.15f, 0, 0);
                //? if <26.4
                //renderPlayerArm(poseStack, submitNodeCollector, lightCoords, inverseArmHeight, attack, HumanoidArm.RIGHT, playerState);
                //? if >=26.4
                submitPlayerArm(poseStack, submitNodeCollector, lightCoords, inverseArmHeight, attack, playerState.avatarRenderState.mainArm == HumanoidArm.RIGHT ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND, HumanoidArm.RIGHT, playerState);
                poseStack.popPose();

                ItemStackRenderState itemStackRenderState = new ItemStackRenderState();
                Minecraft.getInstance().getItemModelResolver().updateForTopItem(itemStackRenderState, itemStack, ItemDisplayContext.NONE, null, null, 0);
                MinetokClient.phone.renderInHand(poseStack, submitNodeCollector, itemStackRenderState, lightCoords, playerState.avatarRenderState.useItemHand == InteractionHand.MAIN_HAND ? state.mainHandUseDuration : state.offHandUseDuration);
            }
            return;
        }
        original.call(playerState, state, partialTicks, xRot, hand, attack, itemStack, inverseArmHeight, poseStack, submitNodeCollector, lightCoords);
    }
    //? }
}
