package io.github.alexlacy.darktorch.endgame;

import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The geometry of Abaddon's three wheels ("a wheel within a wheel, their rims full of eyes"), shared by
 * the renderer and the client-side embers so sparks fly from where the rims actually are.
 *
 * Each wheel is a circle in its own plane. The plane precesses slowly about the vertical and is tilted
 * by its own angle; the rim turns within the plane, carrying the eyes with it. "Align" folds every wheel
 * flat into one disc (the dive); "spin" is accumulated on the client so speed changes stay smooth.
 */
public final class OphanimWheels {
    private OphanimWheels() {}

    public static final int COUNT = 3;
    public static final float[] RADIUS = {2.2f, 3.0f, 3.8f};
    public static final int[] EYES = {8, 12, 16};
    /** Rim turn per unit of spin, in radians; alternating directions. */
    private static final float[] TURN = {0.055f, -0.038f, 0.027f};
    /** Precession of each plane about the vertical, per unit of spin. */
    private static final float[] PRECESS = {0.011f, -0.017f, 0.007f};
    private static final float[] TILT_X = {1.15f, 0.45f, -0.75f};
    private static final float[] TILT_Z = {0.25f, -1.05f, 0.55f};
    private static final float[] OFFSET = {0f, 2.1f, 4.2f};

    /** The orientation of wheel i's plane. */
    public static Quaternionf plane(int i, float spin, float align, float wobble) {
        float w = wobble * (float) Math.sin(spin * 0.09f + i * 1.7f) * 0.35f;
        return new Quaternionf().rotateY(OFFSET[i] + spin * PRECESS[i])
                .rotateX((TILT_X[i] + w) * (1 - align))
                .rotateZ((TILT_Z[i] - w) * (1 - align));
    }

    /** How far wheel i's rim has turned within its plane. */
    public static float turn(int i, float spin) {
        return spin * TURN[i];
    }

    /** A point on wheel i's rim at the given angle (radians, already including the turn), relative to the centre. */
    public static Vector3f rim(Quaternionf plane, float radius, float angle) {
        return plane.transform(new Vector3f(radius * (float) Math.cos(angle), 0, radius * (float) Math.sin(angle)));
    }
}
