package pl.visuals.mod;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.random.Random;

/** FAJERWERK: z miejsca smierci wystrzeliwuje rakieta i wybucha wysoko kulista kula iskier. */
public class FireworkAnimation extends KillAnimation {
    private static final int DURATION = 30;
    private static final int BURST_TICK = 14;
    private static final double CLIMB_PER_TICK = 0.55;

    private final double x, y, z;
    private int age = 0;

    public FireworkAnimation(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public boolean finished() {
        return age >= DURATION;
    }

    @Override
    public void tick(ClientWorld world) {
        age++;
        Random r = world.random;

        if (age == 1) {
            world.playSound(x, y, z, SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH, SoundCategory.PLAYERS,
                    1.5f, 1.0f, false);
        }

        if (age < BURST_TICK) {
            double py = y + age * CLIMB_PER_TICK;
            world.addParticle(ParticleTypes.FIREWORK, x, py, z, 0.0, 0.02, 0.0);
            world.addParticle(ParticleTypes.END_ROD, x, py, z, 0.0, -0.05, 0.0);
        }

        if (age == BURST_TICK) {
            double cy = y + BURST_TICK * CLIMB_PER_TICK;
            // Kula iskier: losowe kierunki na sferze.
            for (int i = 0; i < 90; i++) {
                double dx = r.nextGaussian();
                double dy = r.nextGaussian();
                double dz = r.nextGaussian();
                double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (len < 1.0e-3) {
                    continue;
                }
                double sp = 0.45 / len;
                world.addParticle(ParticleTypes.FIREWORK, x, cy, z, dx * sp, dy * sp, dz * sp);
            }
            for (int i = 0; i < 30; i++) {
                double dx = r.nextGaussian();
                double dy = r.nextGaussian();
                double dz = r.nextGaussian();
                double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (len < 1.0e-3) {
                    continue;
                }
                double sp = 0.25 / len;
                world.addParticle(ParticleTypes.END_ROD, x, cy, z, dx * sp, dy * sp, dz * sp);
            }
            world.playSound(x, cy, z, SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, SoundCategory.PLAYERS,
                    2.0f, 1.0f, false);
            world.playSound(x, cy, z, SoundEvents.ENTITY_FIREWORK_ROCKET_TWINKLE, SoundCategory.PLAYERS,
                    2.0f, 1.0f, false);
        }
    }
}
