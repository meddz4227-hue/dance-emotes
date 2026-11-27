package com.dance.emotes.client.mixin;

import com.dance.emotes.client.DanceRenderData;
import com.dance.emotes.client.DanceState;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
    @Inject(method = "updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL"))
    private void danceemotes$copyDance(LivingEntity entity, LivingEntityRenderState state, float tickDelta, CallbackInfo ci) {
        DanceRenderData data = (DanceRenderData) state;
        if (entity instanceof PlayerEntity player) {
            DanceState.Entry e = DanceState.get(player.getUuid());
            if (e != null && net.minecraft.client.MinecraftClient.getInstance().world != null) {
                float t = (net.minecraft.client.MinecraftClient.getInstance().world.getTime() - e.startTick()) + tickDelta;
                data.danceemotes$set(e.dance(), t);
                return;
            }
        }
        data.danceemotes$set(-1, 0f);
    }
}
