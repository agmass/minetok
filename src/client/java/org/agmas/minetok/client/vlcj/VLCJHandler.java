package org.agmas.minetok.client.vlcj;

//? if <26.3 {
/*//? if >=26.2 {
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.vulkan.VulkanGpuTexture;
//? }
//? if >1.21.1 {
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
//? if <26.2
//import com.mojang.renderpearl.api.textures.TextureFormat;
//? } else {
/^import com.mojang.blaze3d.platform.GlStateManager;
^///? }
*///? }
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.fabricmc.loader.impl.util.log.Log;
import net.fabricmc.loader.impl.util.log.LogCategory;
import net.minecraft.client.Minecraft;
//? if <26.4
//import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

//? if >1.21.1
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.agmas.minetok.Minetok;
import org.agmas.minetok.client.MinetokClient;
import org.agmas.minetok.client.render.Phone;
import org.lwjgl.opengl.*;
import uk.co.caprica.vlcj.factory.MediaPlayerFactory;
import uk.co.caprica.vlcj.player.base.AudioChannel;
import uk.co.caprica.vlcj.player.base.MediaPlayer;
import uk.co.caprica.vlcj.player.embedded.EmbeddedMediaPlayer;
import uk.co.caprica.vlcj.player.embedded.videosurface.CallbackVideoSurface;
import uk.co.caprica.vlcj.player.embedded.videosurface.VideoSurfaceAdapters;
import uk.co.caprica.vlcj.player.embedded.videosurface.callback.BufferFormat;
import uk.co.caprica.vlcj.player.embedded.videosurface.callback.BufferFormatCallback;
import uk.co.caprica.vlcj.player.embedded.videosurface.callback.RenderCallback;
import uk.co.caprica.vlcj.player.embedded.videosurface.callback.format.RV32BufferFormat;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;

public class VLCJHandler {
    public Identifier textureId;
    public BufferedImage bufferedImage;
    //? if <26.4
    //public DynamicTexture texture;
    //? if >=26.4 {
    public GpuSampler sampler;
    public GpuTexture texture;
    public GpuTextureView textureView;
    //? }

    public int sourceWidth;
    public int sourceHeight;

    public EmbeddedMediaPlayer mediaPlayer;
    public boolean textureDirty = false;

    public void destroy() {
        texture.close();
        mediaPlayer.release();
    }

    public boolean updateTexture() {
        if (!MinetokClient.vlcEnabled) return false;
        if (textureDirty && bufferedImage != null && !Minecraft.getInstance().isPaused()) {
            NativeImage thisMightBeSlowButHeyItWorks = new NativeImage(bufferedImage.getWidth(), bufferedImage.getHeight(),true);
            for (int x = 0; x < bufferedImage.getWidth(); x++) {
                for (int y = 0; y < bufferedImage.getHeight(); y++) {
                    if (x > bufferedImage.getWidth()) break;
                    if (y > bufferedImage.getHeight()) continue;
                    //? if >1.21.1
                    thisMightBeSlowButHeyItWorks.setPixel(x, y, bufferedImage.getRGB(x,y));
                    //? if <=1.21.1
                    //thisMightBeSlowButHeyItWorks.setPixelRGBA(x, y, bufferedImage.getRGB(x,y));
                }
            }
            textureDirty = false;

            if (texture != null) texture.close();
            //? if <26.4 {
            /*texture = new DynamicTexture(()->textureId.toString(),thisMightBeSlowButHeyItWorks);
            Minecraft.getInstance().getTextureManager().register(textureId, texture);
            *///? } else {
            GpuDevice gpuDevice = RenderSystem.getDevice();

            texture = gpuDevice.createTexture("minetokTexture", 13,
                    //? <26.2
                    //TextureFormat.RGBA8
                    //? >=26.2
                    GpuFormat.RGBA8_UNORM
                    , thisMightBeSlowButHeyItWorks.getWidth(), thisMightBeSlowButHeyItWorks.getHeight(), 1, 1);
            textureView = gpuDevice.createTextureView(texture);
            RenderSystem.getDevice().createCommandEncoder().writeToTexture(this.texture, thisMightBeSlowButHeyItWorks.getPixelBytes(),0,0,0,0,thisMightBeSlowButHeyItWorks.getWidth(),thisMightBeSlowButHeyItWorks.getHeight());
            //? }
        }
        return false;
    }

    public float keepAliveTimeout = 0.5f;
    public boolean sizeDirty = false;

    public VLCJHandler(Identifier resourceLocation) {
        //? if <=1.21.1
        //texture = new DynamicTexture(100,100,true);
        //? if >1.21.1
        textureId = resourceLocation;
        bufferedImage = new BufferedImage(720,1280, Image.SCALE_FAST);

        if (!MinetokClient.vlcEnabled) return;
        MediaPlayerFactory factory = new MediaPlayerFactory();
        mediaPlayer = factory.mediaPlayers().newEmbeddedMediaPlayer();
        mediaPlayer.videoSurface().set(new CallbackVideoSurface(
                new BufferFormatCallback() {
                    @Override
                    public BufferFormat getBufferFormat(int sourceWidth_, int sourceHeight_) {
                        sourceWidth = sourceWidth_;
                        sourceHeight = sourceHeight_;
                        bufferedImage = new BufferedImage(sourceWidth,sourceHeight, Image.SCALE_FAST);
                        sizeDirty = true;
                        return new RV32BufferFormat(sourceWidth_,sourceHeight_);
                    }

                    @Override
                    public void newFormatSize(int bufferWidth, int bufferHeight, int displayWidth, int displayHeight) {
                        sizeDirty = true;
                        bufferedImage = new BufferedImage(bufferWidth,bufferHeight, Image.SCALE_FAST);
                    }

                    @Override
                    public void allocatedBuffers(ByteBuffer[] buffers) {
                    }
                },
                new RenderCallback() {
                    @Override
                    public void display(MediaPlayer mediaPlayer, ByteBuffer[] nativeBuffers, BufferFormat bufferFormat, int displayWidth, int displayHeight) {
                        bufferedImage.flush();
                        if (!textureDirty && !Minecraft.getInstance().isPaused()) {
                            textureDirty = true;
                            int[] rgbArray = new int[sourceWidth * sourceHeight];
                            nativeBuffers[0].asIntBuffer().get(rgbArray, 0, sourceWidth*sourceHeight);
                            bufferedImage.setRGB(0, 0, sourceWidth, sourceHeight, rgbArray, 0, sourceWidth);
                        }
                    }

                    @Override
                    public void lock(MediaPlayer mediaPlayer) {
                    }

                    @Override
                    public void unlock(MediaPlayer mediaPlayer) {
                    }
                },
                true,
                VideoSurfaceAdapters.getVideoSurfaceAdapter()
        ));
        mediaPlayer.audio().setChannel(AudioChannel.MONO);
    }

    Thread playingThread;

    public void startPlaying(String mrl) {

        mediaPlayer.media().play(mrl);
        if (playingThread != null) {
            playingThread.interrupt();
        }
        playingThread = new Thread(()->{
            while (Minecraft.getInstance().isRunning() && keepAliveTimeout > 0) {
                keepAliveTimeout -= 0.016f;
                if (keepAliveTimeout < 0.4) {
                    mediaPlayer.audio().setVolume((int) Mth.lerp(0.032f, mediaPlayer.audio().volume(), 0));
                }
                try {
                    Thread.sleep(16);
                } catch (InterruptedException e) {
                    return;
                }
            }
            mediaPlayer.controls().stop();
            mediaPlayer.release();
            bufferedImage.flush();
        });
        playingThread.start();
    }
}
