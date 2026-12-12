package com.skniro.industrial_elixir.api.renderer.chunk;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;

public final class ChunkTextureCache {

    private static final Map<ChunkPos, CachedTexture> CACHE = new HashMap<>();

    private static final String TEXTURE_PREFIX =
            "chunk_map/";

    private ChunkTextureCache() {
    }

    private record CachedTexture(Identifier id, TextureResources resources) {
    }


    /**
     * 获取 Chunk 的地图纹理
     */
    public static Identifier getTexture(
            Level level,
            ChunkPos chunkPos
    ) {

        CachedTexture cached = CACHE.get(chunkPos);

        if (cached != null) {
            return cached.id();
        }


        CachedTexture created = createTexture(
                level,
                chunkPos
        );


        CACHE.put(
                chunkPos,
                created
        );


        return created.id();
    }



    /**
     * 创建并上传 GPU 纹理
     */
    private static CachedTexture createTexture(
            Level level,
            ChunkPos chunkPos
    ) {

        Minecraft minecraft = Minecraft.getInstance();

        TextureManager textureManager =
                minecraft.getTextureManager();


        Identifier id = Identifier.fromNamespaceAndPath(
                "industrialelixir",
                TEXTURE_PREFIX
                        + chunkPos.x()
                        + "_"
                        + chunkPos.z()
        );


        TextureResources texture;
        try (NativeImage image = ChunkTextureGenerator.generate(level, chunkPos)) {
            texture = TextureResources.from2dImage(
                    () -> "chunk_map_" + chunkPos.x() + "_" + chunkPos.z(),
                    image
            );
        }


        textureManager.registerProvider(id, new ExternalTextureProvider(texture));

        return new CachedTexture(id, texture);
    }



    /**
     * 删除一个 Chunk 的缓存
     */
    public static void invalidate(
            ChunkPos pos
    ) {

        CachedTexture removed = CACHE.remove(pos);

        if (removed != null) {
            Minecraft.getInstance().getTextureManager().release(removed.id());
            removed.resources().close();
        }
    }



    /**
     * 清空全部纹理
     *
     * GUI关闭或世界切换时调用
     */
    public static void clear() {

        if (CACHE.isEmpty()) {
            return;
        }

        Minecraft minecraft =
                Minecraft.getInstance();


        TextureManager manager =
                minecraft.getTextureManager();


        for (CachedTexture entry : CACHE.values()) {

            manager.release(entry.id());
            entry.resources().close();
        }


        CACHE.clear();
    }
}