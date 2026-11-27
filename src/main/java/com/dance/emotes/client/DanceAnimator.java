package com.dance.emotes.client;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.util.math.MathHelper;

/** Procedural dance animations. t = ticks since the dance started (20 ticks = 1 second). */
public final class DanceAnimator {
    private static final float PI = (float) Math.PI;

    public static void apply(BipedEntityModel<?> m, int dance, float t) {
        ModelPart head = m.head, body = m.body, ra = m.rightArm, la = m.leftArm, rl = m.rightLeg, ll = m.leftLeg;
        float bob = 0f;

        // Reset limbs so walking/holding animations don't fight the dance.
        for (ModelPart p : new ModelPart[]{head, body, ra, la, rl, ll}) {
            p.pitch = 0; p.yaw = 0; p.roll = 0;
        }

        switch (dance) {
            case 0 -> { // Groove: arms swing up alternately, bounce
                float s = t * 0.35f;
                ra.pitch = -1.6f + MathHelper.sin(s) * 1.3f;
                la.pitch = -1.6f - MathHelper.sin(s) * 1.3f;
                ra.roll = 0.3f; la.roll = -0.3f;
                body.yaw = MathHelper.sin(s) * 0.25f;
                head.yaw = MathHelper.sin(s) * 0.35f;
                head.pitch = MathHelper.sin(s * 2) * 0.15f;
                rl.pitch = Math.max(0, MathHelper.sin(s)) * -0.5f;
                ll.pitch = Math.max(0, -MathHelper.sin(s)) * -0.5f;
                bob = Math.abs(MathHelper.sin(s)) * 1.5f;
            }
            case 1 -> { // Floss: arms swing across body, hips opposite
                float s = t * 0.45f;
                float sw = MathHelper.sin(s);
                boolean front = MathHelper.cos(s * 0.5f) > 0;
                ra.roll = 0.15f + sw * 0.6f; la.roll = -0.15f + sw * 0.6f;
                ra.pitch = front ? -0.3f : 0.3f; la.pitch = front ? 0.3f : -0.3f;
                body.roll = -sw * 0.12f;
                rl.roll = -sw * 0.15f; ll.roll = -sw * 0.15f;
                head.roll = sw * 0.1f;
                bob = Math.abs(sw) * 0.5f;
            }
            case 2 -> { // Wave
                float s = t * 0.5f;
                ra.pitch = -2.8f;
                ra.roll = -0.2f + MathHelper.sin(s) * 0.45f;
                la.roll = -0.1f;
                head.yaw = 0.2f; head.roll = MathHelper.sin(s * 0.5f) * 0.08f;
            }
            case 3 -> { // Disco: point up then down across
                float s = (t % 30f) / 30f;
                boolean up = s < 0.5f;
                ra.pitch = up ? -2.6f : -0.6f;
                ra.yaw = up ? 0.0f : 0.6f;
                ra.roll = up ? 0.4f : -0.3f;
                la.roll = -0.4f; la.pitch = -0.2f;
                body.yaw = up ? -0.2f : 0.25f;
                head.pitch = up ? -0.4f : 0.3f;
                head.yaw = up ? -0.3f : 0.3f;
                rl.roll = 0.15f; ll.roll = -0.1f;
                bob = up ? 0f : 1f;
            }
            case 4 -> { // Robot: stepped, jerky motion
                float step = (float) Math.floor(t / 8f);
                float a = (step % 4f);
                float[] arm = {-1.57f, -0.8f, -1.57f, 0f};
                ra.pitch = arm[(int) a]; la.pitch = arm[(int) ((a + 2) % 4)];
                ra.yaw = 0; la.yaw = 0;
                head.yaw = (a < 2 ? 1 : -1) * 0.5f;
                body.yaw = (a < 2 ? 1 : -1) * 0.15f;
                rl.pitch = a == 1 ? -0.4f : 0f; ll.pitch = a == 3 ? -0.4f : 0f;
            }
            case 5 -> { // Clap
                float s = t * 0.6f;
                float c = (MathHelper.sin(s) + 1f) * 0.5f;
                ra.pitch = -1.3f; la.pitch = -1.3f;
                ra.yaw = -0.2f - c * 0.5f; la.yaw = 0.2f + c * 0.5f;
                head.pitch = MathHelper.sin(s) * 0.1f;
                bob = c * 0.4f;
            }
            case 6 -> { // Hype: jump with fists pumping
                float s = t * 0.4f;
                float j = Math.abs(MathHelper.sin(s));
                ra.pitch = -2.9f + j * 0.5f; la.pitch = -2.9f + (1 - j) * 0.5f;
                ra.roll = 0.35f; la.roll = -0.35f;
                head.pitch = -0.3f;
                rl.roll = 0.1f + j * 0.15f; ll.roll = -0.1f - j * 0.15f;
                bob = -j * 3f;
            }
            case 7 -> { // Shuffle: legs kick, arms swing
                float s = t * 0.55f;
                float sw = MathHelper.sin(s);
                rl.pitch = sw * 0.7f; ll.pitch = -sw * 0.7f;
                rl.roll = Math.max(0, sw) * 0.3f; ll.roll = Math.min(0, sw) * 0.3f;
                ra.pitch = -sw * 0.9f; la.pitch = sw * 0.9f;
                ra.roll = 0.2f; la.roll = -0.2f;
                body.yaw = sw * 0.15f;
                head.yaw = -sw * 0.15f;
                bob = Math.abs(MathHelper.cos(s)) * 0.8f;
            }
            default -> {}
        }

        if (bob != 0f) {
            for (ModelPart p : new ModelPart[]{head, body, ra, la, rl, ll}) p.originY += bob;
        }
    }

    private DanceAnimator() {}
}
