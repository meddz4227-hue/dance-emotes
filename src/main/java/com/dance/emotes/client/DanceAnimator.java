package com.dance.emotes.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.util.Mth;

/** Procedural dance animations. t = ticks since the dance started (20 ticks = 1 second). */
public final class DanceAnimator {
    private static final float PI = (float) Math.PI;

    public static void apply(HumanoidModel<?> m, int dance, float t) {
        ModelPart head = m.head, body = m.body, ra = m.rightArm, la = m.leftArm, rl = m.rightLeg, ll = m.leftLeg;
        float bob = 0f;

        // Reset limbs so walking/holding animations don't fight the dance.
        for (ModelPart p : new ModelPart[]{head, body, ra, la, rl, ll}) {
            p.xRot = 0; p.yRot = 0; p.zRot = 0;
        }

        switch (dance) {
            case 0 -> { // Groove: arms swing up alternately, bounce
                float s = t * 0.35f;
                ra.xRot = -1.6f + Mth.sin(s) * 1.3f;
                la.xRot = -1.6f - Mth.sin(s) * 1.3f;
                ra.zRot = 0.3f; la.zRot = -0.3f;
                body.yRot = Mth.sin(s) * 0.25f;
                head.yRot = Mth.sin(s) * 0.35f;
                head.xRot = Mth.sin(s * 2) * 0.15f;
                rl.xRot = Math.max(0, Mth.sin(s)) * -0.5f;
                ll.xRot = Math.max(0, -Mth.sin(s)) * -0.5f;
                bob = Math.abs(Mth.sin(s)) * 1.5f;
            }
            case 1 -> { // Floss: arms swing across body, hips opposite
                float s = t * 0.45f;
                float sw = Mth.sin(s);
                boolean front = Mth.cos(s * 0.5f) > 0;
                ra.zRot = 0.15f + sw * 0.6f; la.zRot = -0.15f + sw * 0.6f;
                ra.xRot = front ? -0.3f : 0.3f; la.xRot = front ? 0.3f : -0.3f;
                body.zRot = -sw * 0.12f;
                rl.zRot = -sw * 0.15f; ll.zRot = -sw * 0.15f;
                head.zRot = sw * 0.1f;
                bob = Math.abs(sw) * 0.5f;
            }
            case 2 -> { // Wave
                float s = t * 0.5f;
                ra.xRot = -2.8f;
                ra.zRot = -0.2f + Mth.sin(s) * 0.45f;
                la.zRot = -0.1f;
                head.yRot = 0.2f; head.zRot = Mth.sin(s * 0.5f) * 0.08f;
            }
            case 3 -> { // Disco: point up then down across
                float s = (t % 30f) / 30f;
                boolean up = s < 0.5f;
                ra.xRot = up ? -2.6f : -0.6f;
                ra.yRot = up ? 0.0f : 0.6f;
                ra.zRot = up ? 0.4f : -0.3f;
                la.zRot = -0.4f; la.xRot = -0.2f;
                body.yRot = up ? -0.2f : 0.25f;
                head.xRot = up ? -0.4f : 0.3f;
                head.yRot = up ? -0.3f : 0.3f;
                rl.zRot = 0.15f; ll.zRot = -0.1f;
                bob = up ? 0f : 1f;
            }
            case 4 -> { // Robot: stepped, jerky motion
                float step = (float) Math.floor(t / 8f);
                float a = (step % 4f);
                float[] arm = {-1.57f, -0.8f, -1.57f, 0f};
                ra.xRot = arm[(int) a]; la.xRot = arm[(int) ((a + 2) % 4)];
                ra.yRot = 0; la.yRot = 0;
                head.yRot = (a < 2 ? 1 : -1) * 0.5f;
                body.yRot = (a < 2 ? 1 : -1) * 0.15f;
                rl.xRot = a == 1 ? -0.4f : 0f; ll.xRot = a == 3 ? -0.4f : 0f;
            }
            case 5 -> { // Clap
                float s = t * 0.6f;
                float c = (Mth.sin(s) + 1f) * 0.5f;
                ra.xRot = -1.3f; la.xRot = -1.3f;
                ra.yRot = -0.2f - c * 0.5f; la.yRot = 0.2f + c * 0.5f;
                head.xRot = Mth.sin(s) * 0.1f;
                bob = c * 0.4f;
            }
            case 6 -> { // Hype: jump with fists pumping
                float s = t * 0.4f;
                float j = Math.abs(Mth.sin(s));
                ra.xRot = -2.9f + j * 0.5f; la.xRot = -2.9f + (1 - j) * 0.5f;
                ra.zRot = 0.35f; la.zRot = -0.35f;
                head.xRot = -0.3f;
                rl.zRot = 0.1f + j * 0.15f; ll.zRot = -0.1f - j * 0.15f;
                bob = -j * 3f;
            }
            case 7 -> { // Shuffle: legs kick, arms swing
                float s = t * 0.55f;
                float sw = Mth.sin(s);
                rl.xRot = sw * 0.7f; ll.xRot = -sw * 0.7f;
                rl.zRot = Math.max(0, sw) * 0.3f; ll.zRot = Math.min(0, sw) * 0.3f;
                ra.xRot = -sw * 0.9f; la.xRot = sw * 0.9f;
                ra.zRot = 0.2f; la.zRot = -0.2f;
                body.yRot = sw * 0.15f;
                head.yRot = -sw * 0.15f;
                bob = Math.abs(Mth.cos(s)) * 0.8f;
            }
            default -> {}
        }

        if (bob != 0f) {
            for (ModelPart p : new ModelPart[]{head, body, ra, la, rl, ll}) p.y += bob;
        }
    }

    private DanceAnimator() {}
}
