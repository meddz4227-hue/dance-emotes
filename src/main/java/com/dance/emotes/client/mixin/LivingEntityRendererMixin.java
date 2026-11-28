package com.dance.emotes.client.mixin;

import com.dance.emotes.client.DanceRenderData;
import com.dance.emotes.client.DanceState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL"))
    private void danceemotes$copyDance(LivingEntity entity, LivingEntityRenderState state, float partialTick, CallbackInfo ci) {
        DanceRenderData data = (DanceRenderData) state;
        Minecraft mc = Minecraft.getInstance();
        if (entity instanceof Player player && mc.level != null) {
            DanceState.Entry e = DanceState.get(player.getUUID());
            if (e != null) {
                data.danceemotes$set(e.dance(), (mc.level.getGameTime() - e.startTick()) + partialTick);
                return;
            }
        }
        data.danceemotes$set(-1, 0f);
    }
}
