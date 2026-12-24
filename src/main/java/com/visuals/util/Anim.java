package com.visuals.util;

/** Frame-rate independent smooth value that approaches its target exponentially. */
public class Anim {
    private float value;
    private float target;
    private float speed;
    private long last = System.nanoTime();

    public Anim(float initial, float speed) {
        this.value = initial;
        this.target = initial;
        this.speed = speed;
    }

    public Anim(float speed) {
        this(0f, speed);
    }

    public Anim target(float t) {
        this.target = t;
        return this;
    }

    public float target() {
        return target;
    }

    public float get() {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - last) / 1_000_000_000f);
        last = now;
        float k = 1f - (float) Math.exp(-speed * Anim.speedMul * dt);
        value += (target - value) * k;
        if (Math.abs(target - value) < 0.0005f) value = target;
        return value;
    }

    public float peek() {
        return value;
    }

    public void set(float v) {
        value = v;
        target = v;
        last = System.nanoTime();
    }

    public boolean done() {
        return Math.abs(target - value) < 0.001f;
    }

    /** Global animation speed multiplier, controlled by the ClickGUI module. */
    public static float speedMul = 1f;

    public static float easeOutBack(float t) {
        float c1 = 1.70158f, c3 = c1 + 1f;
        return 1f + c3 * (float) Math.pow(t - 1, 3) + c1 * (float) Math.pow(t - 1, 2);
    }

    public static float easeOutCubic(float t) {
        return 1f - (float) Math.pow(1 - t, 3);
    }

    public static float easeInOut(float t) {
        return t < 0.5f ? 4 * t * t * t : 1 - (float) Math.pow(-2 * t + 2, 3) / 2;
    }
}
