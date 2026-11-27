package com.skin.changer.mixin;

import com.skin.changer.SkinManager;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public class AbstractClientPlayerEntityMixin {
    @Inject(method = "getSkin", at = @At("HEAD"), cancellable = true)
    private void skinchanger$override(CallbackInfoReturnable<SkinTextures> cir) {
        SkinTextures o = SkinManager.getOverride();
        if (o != null && SkinManager.isLocal(((AbstractClientPlayerEntity) (Object) this).getUuid())) {
            cir.setReturnValue(o);
        }
    }
}
