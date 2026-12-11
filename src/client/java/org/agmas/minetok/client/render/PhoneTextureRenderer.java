package org.agmas.minetok.client.render;

//? if >1.21.1 {
//? if <26.3 {

/*//? if >=26.2
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.systems.GpuDevice;
*///? } else {
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.GpuDevice;
//? }
import net.minecraft.client.gui.render.GuiRenderer;
import com.mojang.renderpearl.api.textures.*;
import net.minecraft.client.renderer.feature.*;
//? if <26.1 {
/*import net.minecraft.client.gui.render.state.GuiRenderState;
*///? } else {
import net.minecraft.client.renderer.state.gui.GuiRenderState;
//? }
//? } else {
/*import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.pipeline.MainTarget;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.fabricmc.loader.impl.util.log.Log;
import net.fabricmc.loader.impl.util.log.LogCategory;
import net.minecraft.client.gui.Gui;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import net.minecraft.client.renderer.texture.Dumpable;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL30;

import java.io.IOException;
import java.nio.file.Path;
import static org.lwjgl.opengl.ARBInternalformatQuery2.GL_TEXTURE_2D;
import static org.lwjgl.opengl.GL11C.GL_READ_BUFFER;
import static org.lwjgl.opengl.GL11C.glCopyTexSubImage2D;
import static org.lwjgl.opengl.GL15C.glBindBuffer;
import static org.lwjgl.opengl.GL30C.GL_READ_FRAMEBUFFER;
import static org.lwjgl.opengl.GL30C.glGenerateMipmap;
*///? }
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
//? if <26.4
//import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import org.agmas.minetok.porting.MTID;
import org.joml.Vector4f;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class PhoneTextureRenderer
    //? if <26.4
    //    extends AbstractTexture
    //? if >=26.4
    implements TextureProvider<ExternalTextureProvider.ExternalTexture, TextureResources>
{

    public static PhoneTextureRenderer INSTANCE;

    //? if >1.21.1 {

    //? if <26.2
    //public static final MultiBufferSource.BufferSource bufferSource = MultiBufferSource.immediate(new ByteBufferBuilder(1536));
    public GuiRenderer renderer;
    public GuiRenderState renderState = new GuiRenderState();

    public static GpuTexture overrideColorBuffer;
    public static GpuTextureView overrideColorViewBuffer;

    public FeatureRenderDispatcher featureRenderDispatcher;
    private static final ProjectionMatrixBuffer projectionMatrixBuffer = new ProjectionMatrixBuffer("PhoneMatrix"
            //? if <26.1
            //, 0f, 1000.0f, true
    );

    SubmitNodeStorage submitNodeCollector = new SubmitNodeStorage();

    public PhoneTextureRenderer() {
        super();
        //? if <26.4 {
        /*PhoneTextureResources textureResources  = createTexture();
        texture = textureResources.texture;
        textureView = textureResources.textureView;
        sampler = textureResources.sampler;
        *///? }

        //? if <26.2 {
        /*featureRenderDispatcher = new FeatureRenderDispatcher(submitNodeCollector,
                //? <26.1
                //Minecraft.getInstance().getBlockRenderer(),
                //? >=26.1
                Minecraft.getInstance().getModelManager(),
                bufferSource, Minecraft.getInstance().getAtlasManager(), Minecraft.getInstance().renderBuffers().outlineBufferSource(), Minecraft.getInstance().renderBuffers().crumblingBufferSource(), Minecraft.getInstance().font
                //? >=26.1
                , Minecraft.getInstance().gameRenderer.getGameRenderState()
        );
        *///? } else {
        featureRenderDispatcher = new FeatureRenderDispatcher(Minecraft.getInstance().gameRenderer.renderBuffers(), Minecraft.getInstance().getModelManager(), Minecraft.getInstance().getAtlasManager(), Minecraft.getInstance().font, Minecraft.getInstance().gameRenderer.gameRenderState());
        //? }
        renderer = new GuiRenderer(renderState
                //? if <26.2
                //, bufferSource, submitNodeCollector
                , featureRenderDispatcher, List.of());
    }

    public void render(Camera camera, Phone phone) {
        if (phone == null) return;
        //? if >=26.4 {
        if (texture == null) {
            createTexture();
        }
        //? }
        RenderSystem.backupProjectionMatrix();
        RenderSystem.getDevice().createCommandEncoder().clearColorTexture(getTexture(),
                //? if <26.2
                //0,
                //? if >=26.2
                new Vector4f(0,0,0,255));

        //? if <26.3 {
        /*RenderSystem.outputColorTextureOverride = this.textureView;
        RenderSystem.outputDepthTextureOverride = this.depthTextureView;
        *///? }

        overrideColorBuffer = getTexture();
        overrideColorViewBuffer = getTextureView();

        PoseStack poseStack = new PoseStack();

        GuiGraphicsExtractor graphics = new GuiGraphicsExtractor(Minecraft.getInstance(), renderState, 0,0);

        poseStack.pushPose();
        poseStack.rotate(camera.rotation());
        phone.render(graphics);
        //? if >=26.1 {
        Projection projection = new Projection();
        projection.setupOrtho(0,1000f,720,1280,true);
        //? }
        renderer.render(
                //? if <26.2 {
                /*this.projectionMatrixBuffer.getBuffer(
                //? if <26.1
                //720,1280
                //? if >=26.1
                projection
                )
                *///? }
        );
        poseStack.popPose();

        //? if <26.3 {
        /*RenderSystem.outputColorTextureOverride = null;
        RenderSystem.outputDepthTextureOverride = null;
        *///? }
        overrideColorBuffer = null;
        overrideColorViewBuffer = null;
        RenderSystem.restoreProjectionMatrix();
    }
    //? if >=26.4 {
    GpuTexture texture;
    GpuTextureView textureView;
    GpuSampler sampler;
    //? }

     void createTexture() {
        GpuDevice gpuDevice = RenderSystem.getDevice();

        texture = gpuDevice.createTexture("phoneTexture", 13,
                //? <26.2
                //TextureFormat.RGBA8
                //? >=26.2
                GpuFormat.RGBA8_UNORM
                , 720, 1280, 1, 1);
        textureView = gpuDevice.createTextureView(texture);

        sampler = RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR);

        gpuDevice.createCommandEncoder().clearColorTexture(texture,
                //? if <26.2
                //0,
                //? if >=26.2
                new Vector4f(0,0,0,255));
    }


    //? if <26.4 {
    /*@Override
    public GpuTextureView getTextureView() {
        return super.getTextureView();
    }

    @Override
    public GpuTexture getTexture() {
        return super.getTexture();
    }

    public void setTexture(GpuTexture texture) {
        this.texture = texture;
    }


    public void setTextureView(GpuTextureView textureView) {
        this.textureView = textureView;
    }

    @Override
    */
    //? } else {

    public GpuTextureView getTextureView() {
        return textureView;
    }

    public GpuTexture getTexture() {
        return texture;
    }

    public GpuSampler getSampler() {
        return sampler;
    }

    @Override
    public ExternalTextureProvider.ExternalTexture prepareState(ResourceManager resourceManager, Identifier identifier) {
        createTexture();
        return new ExternalTextureProvider.ExternalTexture(new TextureHandle() {
            @Override
            public GpuTextureView textureView() {
                return textureView;
            }

            @Override
            public GpuSampler sampler() {
                return sampler;
            }
        });
    }

    @Override
    public ExternalTextureProvider.ExternalTexture missingState() {
        createTexture();
        return new ExternalTextureProvider.ExternalTexture(new TextureHandle() {
            @Override
            public GpuTextureView textureView() {
                return textureView;
            }

            @Override
            public GpuSampler sampler() {
                return sampler;
            }
        });
    }

    @Override
    public TextureResources createTexture(ExternalTextureProvider.ExternalTexture state, Identifier identifier) {
        return new TextureResources(texture,textureView,sampler);
    }

    @Override
    public void dumpContents(Identifier identifier, Path outputDirectory, TextureResources texture) {}

    @Override
    public void releaseTexture(TextureResources texture) {
        close();
    }
    //? }
    public void close() {
        getTexture().close();
        getTextureView().close();
    }

    //? } else {

    /*public static boolean overriding = false;
    public RenderTarget phoneTarget;

    public PhoneTextureRenderer() {
        super();
        createTexture();
        phoneTarget = new MainTarget(Phone.SCREEN_WIDTH, Phone.SCREEN_HEIGHT);
        phoneTarget.setClearColor(0f,0f,0f,1f);
        phoneTarget.createBuffers(Phone.SCREEN_WIDTH, Phone.SCREEN_HEIGHT,false);
    }

    @Override
    public void load(ResourceManager resourceManager) throws IOException {

    }

    public void render(Phone phone) {
        if (phone == null) return;

        phoneTarget.clear(true);
        phoneTarget.bindWrite(true);
        RenderSystem.clear(256, Minecraft.ON_OSX);
        Matrix4f matrix4f = (new Matrix4f()).setOrtho(0.0F, Phone.SCREEN_WIDTH, Phone.SCREEN_HEIGHT, 0.0F, 1000.0F, 21000.0F);
        RenderSystem.setProjectionMatrix(matrix4f, VertexSorting.ORTHOGRAPHIC_Z);
        Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
        matrix4fStack.pushMatrix();
        matrix4fStack.translation(0.0F, 0.0F, -11000.0F);
        RenderSystem.applyModelViewMatrix();

        GuiGraphicsExtractor graphics = new GuiGraphicsExtractor(Minecraft.getInstance(), Minecraft.getInstance().renderBuffers().bufferSource());
        phone.render(graphics);
        graphics.flush();
        phoneTarget.unbindWrite();
        RenderSystem.bindTexture(id);

        TextureUtil.prepareImage(NativeImage.InternalGlFormat.RGBA, id, 4, Phone.SCREEN_WIDTH, Phone.SCREEN_HEIGHT);
        GlStateManager._glBindFramebuffer(GL_READ_FRAMEBUFFER, phoneTarget.frameBufferId);
        glCopyTexSubImage2D(GL30.GL_TEXTURE_2D,0,0,0,0,0,Phone.SCREEN_WIDTH,Phone.SCREEN_HEIGHT);
        Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
        matrix4fStack.popMatrix();
    }

    public void createTexture() {
        id = TextureUtil.generateTextureId();
    }
    *///? }


}
