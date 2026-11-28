package net.tsurugi.suit;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;

/** Flame + smoke out of the four back-mounted boosters (positions match the client booster model). */
public final class BoosterFx {
    /** {sideways model px, px below the shoulder line, px behind the body center} */
    private static final double[][] NOZZLES = {
            {-3, 2.5, 9.8}, {3, 2.5, 9.8},
            {-3, 7.5, 8.8}, {3, 7.5, 8.8},
    };

    private BoosterFx() {}

    public static void emit(ServerLevel level, ServerPlayer p) {
        float yaw = p.yBodyRot * Mth.DEG_TO_RAD;
        double bx = Mth.sin(yaw);     // backwards (opposite of facing)
        double bz = -Mth.cos(yaw);
        double rx = -Mth.cos(yaw);    // sideways
        double rz = -Mth.sin(yaw);
        double unit = 0.9375 / 16.0 * TsurugiSuit.MODEL_SCALE;
        double shoulder = p.getY() + 24.0 * unit - (p.isCrouching() ? 0.3 : 0.0);

        for (double[] n : NOZZLES) {
            double x = p.getX() + rx * n[0] * unit + bx * n[2] * unit;
            double y = shoulder - n[1] * unit;
            double z = p.getZ() + rz * n[0] * unit + bz * n[2] * unit;
            // count = 0 -> the offset is used as the particle's velocity direction
            level.sendParticles(ParticleTypes.FLAME, x, y, z, 0, bx, -0.15, bz, 0.12);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 0, bx, 0.0, bz, 0.22);
        }
    }
}
