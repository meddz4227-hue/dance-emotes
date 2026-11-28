package com.dance.emotes.client.mixin;

import com.dance.emotes.client.DanceRenderData;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public class LivingEntityRenderStateMixin implements DanceRenderData {
    @Unique private int danceemotes$dance = -1;
    @Unique private float danceemotes$time = 0f;

    @Override public int danceemotes$getDance() { return danceemotes$dance; }
    @Override public float danceemotes$getTime() { return danceemotes$time; }
    @Override public void danceemotes$set(int dance, float time) {
        this.danceemotes$dance = dance;
        this.danceemotes$time = time;
    }
}
