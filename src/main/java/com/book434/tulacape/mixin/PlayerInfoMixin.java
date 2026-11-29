package com.book434.tulacape.mixin;

import com.mojang.authlib.GameProfile;
import com.book434.tulacape.cape.CapeTextureHelper;
import net.minecraft.client.multiplayer.PlayerInfo;
//? if >=1.21.11 {
import net.minecraft.world.entity.player.PlayerSkin;
//?} else {
/*import net.minecraft.client.resources.PlayerSkin;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// hook tab-list entries so other players in multiplayer/LAN get the clan cape
@Mixin(PlayerInfo.class)
public abstract class PlayerInfoMixin {
    @Shadow
    public abstract GameProfile getProfile();

    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void tulacape$applyClanCape(CallbackInfoReturnable<PlayerSkin> cir) {
        GameProfile profile = getProfile();
        if (profile == null) {
            return;
        }
        //? if >=1.21.11 {
        String username = profile.name();
        //?} else {
        /*String username = profile.getName();
        *///?}
        cir.setReturnValue(CapeTextureHelper.applyCapeIfEligible(username, cir.getReturnValue()));
    }
}