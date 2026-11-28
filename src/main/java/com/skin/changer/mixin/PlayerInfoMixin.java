package com.skin.changer.mixin;

import com.mojang.authlib.GameProfile;
import com.skin.changer.SkinManager;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tab list head + anything else that reads skins from the player list. */
@Mixin(PlayerInfo.class)
public class PlayerInfoMixin {
    @Shadow @Final private GameProfile profile;

    @Inject(method = "getSkin", at = @At("HEAD"), cancellable = true)
    private void skinchanger$override(CallbackInfoReturnable<PlayerSkin> cir) {
        PlayerSkin o = SkinManager.getOverride();
        if (o != null && SkinManager.isLocal(profile.id())) cir.setReturnValue(o);
    }
}
