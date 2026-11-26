package pl.visuals.mod;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;

/**
 * Animacja w czasie po smierci gracza: dwie spirale unoszace sie w gore
 * oraz rozszerzajacy sie pierscien przy ziemi. Zlote barwy, gdy to twoje zabojstwo.
 */
public class DeathAnimation extends KillAnimation {
    private static final int DURATION = 32;

    private final double x, y, z;
    private final boolean mine;
    private int age = 0;

    public DeathAnimation(double x, double y, double z, boolean mine) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.mine = mine;
    }

    @Override
    public boolean finished() {
        return age >= DURATION;
    }

    @Override
    public void tick(ClientWorld world) {
        age++;

        // Dwie spirale w gore.
        double height = age * 0.085;
        double angle = age * 0.55;
        double radius = 0.7 - age * 0.012;
        for (int k = 0; k < 2; k++) {
            double a = angle + k * Math.PI;
            double px = x + Math.cos(a) * radius;
            double pz = z + Math.sin(a) * radius;
            world.addParticle(mine ? ParticleTypes.END_ROD : ParticleTypes.SOUL_FIRE_FLAME,
                    px, y + height, pz, 0.0, 0.02, 0.0);
        }

        // Pierscien przy ziemi.
        if (age <= 16) {
            double ringRadius = age * 0.18;
            int points = 18;
            DustParticleEffect dust = new DustParticleEffect(mine ? 0xFFD24A : 0xE03030, 1.0f);
            for (int i = 0; i < points; i++) {
                double a = (Math.PI * 2.0 / points) * i + age * 0.1;
                world.addParticle(dust,
                        x + Math.cos(a) * ringRadius, y + 0.1, z + Math.sin(a) * ringRadius,
                        0.0, 0.0, 0.0);
            }
        }
    }
}
