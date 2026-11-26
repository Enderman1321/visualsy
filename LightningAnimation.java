package pl.visuals.mod;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.random.Random;

/** PIORUN: kreta blyskawica z nieba uderza w miejsce smierci, na ziemi zostaje dym i iskry. */
public class LightningAnimation extends KillAnimation {
    private static final int DURATION = 28;
    private static final int SEGMENTS = 30;
    private static final double SEGMENT_LEN = 0.5;

    private static final DustParticleEffect GLOW = new DustParticleEffect(0xFFF27A, 1.4f);

    private final double x, y, z;
    /** Odchylenia kolejnych odcinkow blyskawicy (zbiegaja sie do zera przy ziemi). */
    private final double[] offX = new double[SEGMENTS + 1];
    private final double[] offZ = new double[SEGMENTS + 1];
    private int age = 0;

    public LightningAnimation(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
        java.util.Random rnd = new java.util.Random();
        double wx = 0.0;
        double wz = 0.0;
        for (int i = SEGMENTS; i >= 0; i--) {
            wx += (rnd.nextDouble() - 0.5) * 0.9;
            wz += (rnd.nextDouble() - 0.5) * 0.9;
            double scale = i / (double) SEGMENTS;
            offX[i] = wx * scale;
            offZ[i] = wz * scale;
        }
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
            world.playSound(x, y, z, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.WEATHER,
                    2.0f, 1.0f, false);
            world.playSound(x, y, z, SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.WEATHER,
                    2.0f, 1.0f, false);
            world.addParticle(ParticleTypes.EXPLOSION, x, y + 0.5, z, 0.0, 0.0, 0.0);
            for (int i = 0; i < 40; i++) {
                world.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y + 0.3, z,
                        r.nextGaussian() * 0.5, r.nextDouble() * 0.5, r.nextGaussian() * 0.5);
            }
        }

        // Blyskawica widoczna przez pierwsze 6 tickow (migocze).
        if (age <= 6) {
            for (int i = 0; i <= SEGMENTS; i++) {
                double px = x + offX[i] + (age % 2 == 0 ? 0.08 : -0.08);
                double pz = z + offZ[i];
                double py = y + i * SEGMENT_LEN;
                world.addParticle(ParticleTypes.ELECTRIC_SPARK, px, py, pz, 0.0, 0.0, 0.0);
                if (i % 2 == 0) {
                    world.addParticle(ParticleTypes.END_ROD, px, py, pz, 0.0, 0.0, 0.0);
                }
                if (i % 3 == 0) {
                    world.addParticle(GLOW, px, py, pz, 0.0, 0.0, 0.0);
                }
            }
        }

        // Pierscien uderzeniowy przy ziemi.
        if (age <= 8) {
            double ring = age * 0.45;
            int points = 20;
            for (int i = 0; i < points; i++) {
                double a = Math.PI * 2.0 / points * i;
                world.addParticle(GLOW, x + Math.cos(a) * ring, y + 0.1, z + Math.sin(a) * ring,
                        0.0, 0.0, 0.0);
            }
        }

        // Dym po uderzeniu.
        if (age >= 3 && age <= DURATION - 4) {
            for (int i = 0; i < 2; i++) {
                world.addParticle(ParticleTypes.LARGE_SMOKE,
                        x + r.nextGaussian() * 0.25, y + 0.2, z + r.nextGaussian() * 0.25,
                        0.0, 0.04, 0.0);
            }
        }
    }
}
