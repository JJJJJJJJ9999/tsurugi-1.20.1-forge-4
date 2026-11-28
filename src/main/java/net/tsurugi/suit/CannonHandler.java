package net.tsurugi.suit;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Arm cannons: auto-firing energy rounds (hitscan). Ammo is free; the cost is hunger, paid per shot on top
 * of everything else the suit already drains. Fires alternately from the right and left arm.
 */
public final class CannonHandler {
    /** Ticks between shots (5 = 4 shots per second). */
    public static final int INTERVAL = 5;
    public static final double RANGE = 64.0;
    public static final float DAMAGE = 6.0F;
    /** Exhaustion per shot: continuous fire is about 0.75 exhaustion/s, roughly 11 extra hunger points per minute. */
    public static final float SHOT_DRAIN = 0.15F;

    private CannonHandler() {}

    public static void fire(ServerPlayer p, boolean rightArm) {
        ServerLevel level = p.serverLevel();
        Vec3 eye = p.getEyePosition();
        Vec3 look = p.getLookAngle();
        Vec3 end = eye.add(look.scale(RANGE));

        BlockHitResult bh = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, p));
        Vec3 stop = bh.getType() == HitResult.Type.MISS ? end : bh.getLocation();

        EntityHitResult eh = ProjectileUtil.getEntityHitResult(level, p, eye, stop,
                new AABB(eye, stop).inflate(1.0),
                e -> e instanceof LivingEntity le && le.isAlive() && !le.isSpectator() && !(e instanceof ArmorStand)
                        && !e.isAlliedTo(p) && !(e instanceof TamableAnimal ta && ta.isOwnedBy(p)));
        Vec3 impact = eh != null ? eh.getLocation() : stop;

        // muzzle: out in front of the chosen arm, so the tracer visibly leaves the cannon
        float yaw = p.getYRot() * Mth.DEG_TO_RAD;
        Vec3 right = new Vec3(-Mth.cos(yaw), 0, -Mth.sin(yaw));
        double s = TsurugiSuit.MODEL_SCALE;
        Vec3 origin = eye.add(look.scale(0.9)).add(right.scale((rightArm ? 0.5 : -0.5) * s)).add(0, -0.45 * s, 0);

        if (eh != null && eh.getEntity() instanceof LivingEntity target) {
            target.invulnerableTime = 0; // rapid fire shouldn't be eaten by damage immunity frames
            target.hurt(level.damageSources().playerAttack(p), DAMAGE);
        }

        // tracer + flash + sound
        Vec3 beam = impact.subtract(origin);
        double len = beam.length();
        if (len > 0.1) {
            Vec3 dir = beam.scale(1.0 / len);
            for (double d = 0.0; d < len; d += 2.0) {
                Vec3 pt = origin.add(dir.scale(d));
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pt.x, pt.y, pt.z, 1, 0, 0, 0, 0);
            }
        }
        level.sendParticles(ParticleTypes.FLAME, origin.x, origin.y, origin.z, 2, 0.04, 0.04, 0.04, 0.01);
        level.sendParticles(eh != null ? ParticleTypes.CRIT : ParticleTypes.SMOKE,
                impact.x, impact.y, impact.z, 3, 0.1, 0.1, 0.1, 0.02);
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.FIREWORK_ROCKET_BLAST,
                SoundSource.PLAYERS, 0.5F, 1.7F);

        TsurugiSuit.drain(p, SHOT_DRAIN);
    }
}
