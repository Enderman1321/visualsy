package pl.visuals.mod;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.random.Random;

/** CZARNA DZIURA: fioletowa spirala wciaga miejsce smierci do srodka, na koncu implozja. */
public class BlackHoleAnimation extends KillAnimation {
    private static final int DURATION = 44;
    private static final int IMPLODE_TICK = 32;

    private static final DustParticleEffect VIOLET = new DustParticleEffect(0x8A2BE2, 1.2f);
    private static final DustParticleEffect INDIGO = new DustParticleEffect(0x3A0A6B, 1.4f);

    private final double x, y, z;
    private int age = 0;

    public BlackHoleAnimation(double x, double y, double z) {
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
        double cy = y + 1.0;

        if (age == 1) {
            world.playSound(x, cy, z, SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS,
                    1.2f, 0.5f, false);
        }

        if (age < IMPLODE_TICK) {
            double shrink = 1.0 - age / (double) IMPLODE_TICK;
            int n = 24;
            for (int k = 0; k < n; k++) {
                double a = Math.PI * 2.0 / n * k + age * 0.5;
                double rad = 3.6 * shrink * (0.4 + 0.6 * ((k % 4) / 3.0));
                double py = cy + Math.sin(k * 1.3 + age * 0.2) * 0.4 * shrink;
                world.addParticle(k % 2 == 0 ? VIOLET : INDIGO,
                        x + Math.cos(a) * rad, py, z + Math.sin(a) * rad, 0.0, 0.0, 0.0);
            }
            // Rdzen "dziury" - portalowe czasteczki wciagane do srodka.
            for (int i = 0; i < 3; i++) {
                world.addParticle(ParticleTypes.PORTAL,
                        x + r.nextGaussian() * 0.6, cy + r.nextGaussian() * 0.6, z + r.nextGaussian() * 0.6,
                        0.0, 0.0, 0.0);
            }
            world.addParticle(ParticleTypes.REVERSE_PORTAL, x, cy, z,
                    r.nextGaussian() * 0.1, r.nextGaussian() * 0.1, r.nextGaussian() * 0.1);
        }

        if (age == IMPLODE_TICK) {
            for (int i = 0; i < 50; i++) {
                world.addParticle(ParticleTypes.END_ROD, x, cy, z,
                        r.nextGaussian() * 0.35, r.nextGaussian() * 0.35, r.nextGaussian() * 0.35);
            }
            world.addParticle(ParticleTypes.EXPLOSION, x, cy, z, 0.0, 0.0, 0.0);
            world.playSound(x, cy, z, SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS,
                    1.5f, 1.6f, false);
        }
    }
}
