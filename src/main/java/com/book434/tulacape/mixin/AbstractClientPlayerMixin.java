package com.book434.tulacape.mixin;

import com.mojang.authlib.GameProfile;
import com.book434.tulacape.cape.CapeTextureHelper;
import net.minecraft.client.player.AbstractClientPlayer;
//? if >=1.21.11 {
import net.minecraft.world.entity.player.PlayerSkin;
//?} else {
/*import net.minecraft.client.resources.PlayerSkin;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// hook AbstractClientPlayer too so local skin lookups pick up the cape
@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void tulacape$applySelfClanCape(CallbackInfoReturnable<PlayerSkin> cir) {
        AbstractClientPlayer self = (AbstractClientPlayer) (Object) this;
        GameProfile profile = self.getGameProfile();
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