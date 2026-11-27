package com.dance.emotes.client.mixin;

import com.dance.emotes.client.DanceAnimator;
import com.dance.emotes.client.DanceRenderData;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BipedEntityModel.class)
public class BipedEntityModelMixin {
    @Inject(method = "setAngles(Lnet/minecraft/client/render/entity/state/BipedEntityRenderState;)V",
            at = @At("TAIL"))
    private void danceemotes$dance(BipedEntityRenderState state, CallbackInfo ci) {
        DanceRenderData data = (DanceRenderData) state;
        int dance = data.danceemotes$getDance();
        if (dance >= 0) {
            DanceAnimator.apply((BipedEntityModel<?>) (Object) this, dance, data.danceemotes$getTime());
        }
    }
}
