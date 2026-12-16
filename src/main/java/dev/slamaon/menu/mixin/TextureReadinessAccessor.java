package dev.slamaon.menu.mixin;

import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.renderer.texture.AbstractTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractTexture.class)
public interface TextureReadinessAccessor {
    @Accessor("textureView")
    GpuTextureView slamaon$getTextureViewIfInitialized();
}
