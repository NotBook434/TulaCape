package com.book434.tulacape.cape;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
//? if >=1.21.11 {
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
//?} else {
/*import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
*///?}
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// swaps in the clan cape and caches the PlayerSkin record so we aren't allocating every frame
// registers cape.png straight into TextureManager so we don't need Fabric API
public final class CapeTextureHelper {
    private static final Logger LOGGER = LoggerFactory.getLogger("TulaCape");
    private static final String CAPE_RESOURCE_PATH = "/assets/tulacape/textures/cape.png";

    //? if >=1.21.11 {
    private static final ClientAsset.Texture TULA_CAPE_ASSET =
            new ClientAsset.ResourceTexture(Identifier.fromNamespaceAndPath("tulacape", "cape"));
    //?} else {
    /*private static final ResourceLocation TULA_CAPE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("tulacape", "textures/cape.png");
    *///?}

    private static final Map<String, CachedSkin> SKIN_CACHE = new ConcurrentHashMap<>();
    private static volatile boolean textureRegistered = false;

    private CapeTextureHelper() {
    }

    public static PlayerSkin applyCapeIfEligible(String username, PlayerSkin original) {
        if (original == null || !CapeMemberService.isMember(username)) {
            return original;
        }

        if (!textureRegistered) {
            ensureTextureRegistered();
        }

        //? if >=1.21.11 {
        if (!CapeMemberService.shouldOverrideExistingCape() && original.cape() != null) {
            return original;
        }
        //?} else {
        /*if (!CapeMemberService.shouldOverrideExistingCape() && original.capeTexture() != null) {
            return original;
        }
        *///?}

        String key = username.trim().toLowerCase(Locale.ROOT);
        CachedSkin cached = SKIN_CACHE.get(key);
        if (cached != null && cached.original == original) {
            return cached.modified;
        }

        // null elytra makes mc fall back to the cape texture automatically
        //? if >=1.21.11 {
        PlayerSkin modified = new PlayerSkin(
                original.body(),
                TULA_CAPE_ASSET,
                null,
                original.model(),
                original.secure()
        );
        //?} else {
        /*PlayerSkin modified = new PlayerSkin(
                original.texture(),
                original.textureUrl(),
                TULA_CAPE_TEXTURE,
                null,
                original.model(),
                original.secure()
        );
        *///?}

        SKIN_CACHE.put(key, new CachedSkin(original, modified));
        return modified;
    }

    public static void ensureTextureRegistered() {
        if (textureRegistered) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        if (client == null) {
            return;
        }
        // need to be on the render thread before touching TextureManager
        if (!client.isSameThread()) {
            client.execute(CapeTextureHelper::ensureTextureRegistered);
            return;
        }

        synchronized (CapeTextureHelper.class) {
            if (textureRegistered) {
                return;
            }
            try (InputStream stream = CapeTextureHelper.class.getResourceAsStream(CAPE_RESOURCE_PATH)) {
                if (stream == null) {
                    LOGGER.error("Embedded cape texture not found at {}", CAPE_RESOURCE_PATH);
                    textureRegistered = true;
                    return;
                }
                NativeImage image = NativeImage.read(stream);
                //? if >=1.21.5 {
                DynamicTexture texture = new DynamicTexture(() -> "tulacape:cape", image);
                //?} else {
                /*DynamicTexture texture = new DynamicTexture(image);
                *///?}

                //? if >=1.21.11 {
                client.getTextureManager().register(TULA_CAPE_ASSET.texturePath(), texture);
                //?} else {
                /*client.getTextureManager().register(TULA_CAPE_TEXTURE, texture);
                *///?}
                textureRegistered = true;
            } catch (Exception e) {
                LOGGER.error("Failed to load embedded cape texture", e);
                textureRegistered = true;
            }
        }
    }

    public static void clearCache() {
        SKIN_CACHE.clear();
    }

    private record CachedSkin(PlayerSkin original, PlayerSkin modified) {
    }
}