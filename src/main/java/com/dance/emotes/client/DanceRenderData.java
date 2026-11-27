package com.dance.emotes.client;

/** Duck interface mixed into LivingEntityRenderState. */
public interface DanceRenderData {
    int danceemotes$getDance();
    float danceemotes$getTime();
    void danceemotes$set(int dance, float time);
}
