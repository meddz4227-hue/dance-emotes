package com.skin.changer.mixin;

import com.skin.changer.SkinManager;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public class AbstractClientPlayerMixin {
    @Inject(method = "getSkin", at = @At("HEAD"), cancellable = true)
    private void skinchanger$override(CallbackInfoReturnable<PlayerSkin> cir) {
        PlayerSkin o = SkinManager.getOverride();
        if (o != null && SkinManager.isLocal(((AbstractClientPlayer) (Object) this).getUUID())) cir.setReturnValue(o);
    }
}
