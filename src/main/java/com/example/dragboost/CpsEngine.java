package com.example.dragboost;

import java.util.ArrayDeque;
import java.util.Random;

/**
 * منطق المضاعفة لزر واحد (بدون أي كود من ماينكرافت).
 * لا يوجد فيه مؤقت ولا Thread: الإضافة لا تحدث إلا داخل onRealClick،
 * أي فقط في لحظة ضغطة حقيقية منك.
 */
public final class CpsEngine {
    public static final int MIN_CPS = 10;
    public static final int MAX_CPS = 100;
    private static final long WINDOW_MS = 1000;

    /** قيمة الإرجاع التي تعني: وصلنا 100، تجاهل هذه الضغطة. */
    public static final int BLOCK = -1;

    private final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private final Random random;
    private final int minClicks;
    private final long maxGapMs;

    private long lastReal = Long.MIN_VALUE / 2;
    private int streak;
    private int target;

    public CpsEngine(Random random, int minClicks, long maxGapMs) {
        this.random = random;
        this.minClicks = minClicks;
        this.maxGapMs = maxGapMs;
    }

    /** يرجع عدد الضغطات الإضافية المطلوبة، أو BLOCK. */
    public int onRealClick(long now) {
        if (cps(now) >= MAX_CPS) return BLOCK;

        if (now - lastReal > maxGapMs) { // سلسلة جديدة
            streak = 0;
            target = 0;
        }
        lastReal = now;
        streak++;
        clicks.addLast(now);

        if (streak < minClicks) return 0; // ضغطات عادية: لا تغيير

        if (target == 0) target = rollTarget(); // رقم عشوائي واحد لكل سلسلة
        int extra = Math.max(0, target - clicks.size());
        for (int i = 0; i < extra; i++) clicks.addLast(now);
        return extra;
    }

    /** عدد الضغطات خلال آخر ثانية. */
    public int cps(long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() >= WINDOW_MS) clicks.removeFirst();
        return clicks.size();
    }

    /** توزيع العشوائية. عدّل النسب من هنا. */
    int rollTarget() {
        int r = random.nextInt(100);
        if (r < 8) return MIN_CPS;                    //  8% : 10
        if (r < 15) return between(11, 39);           //  7% : 11-39
        if (r < 25) return 40;                        // 10% : 40
        if (r < 30) return between(41, 49);           //  5% : 41-49
        if (r < 62) return between(50, 76);           // 32% : 50-76
        if (r < 95) {                                 // 33% : 70 / 75 / 80
            int[] common = {70, 75, 80};
            return common[random.nextInt(common.length)];
        }
        return between(81, MAX_CPS);                  //  5% : 81-100
    }

    private int between(int min, int max) {
        return min + random.nextInt(max - min + 1);
    }
}
