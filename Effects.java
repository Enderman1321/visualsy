package pl.visuals.mod;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;

/** Jednorazowe wybuchy czasteczek. */
public final class Effects {
    private Effects() {
    }

    /** Rozblysk przy otrzymaniu obrazen - im wiecej obrazen, tym wiecej czasteczek. */
    public static void damageBurst(ClientWorld world, PlayerEntity p, float damage) {
        Random r = world.random;
        double cx = p.getX();
        double cy = p.getBodyY(0.6);
        double cz = p.getZ();

        DustParticleEffect blood = new DustParticleEffect(0xC81414, 1.3f);
        int count = MathHelper.clamp((int) (damage * 4.0f), 6, 40);
        for (int i = 0; i < count; i++) {
            world.addParticle(blood,
                    cx + r.nextGaussian() * 0.2, cy + r.nextGaussian() * 0.25, cz + r.nextGaussian() * 0.2,
                    r.nextGaussian() * 0.15, r.nextDouble() * 0.2 + 0.05, r.nextGaussian() * 0.15);
        }

        // Iskry trafienia.
        int sparks = MathHelper.clamp((int) damage * 2, 4, 20);
        for (int i = 0; i < sparks; i++) {
            world.addParticle(ParticleTypes.CRIT, cx, cy, cz,
                    r.nextGaussian() * 0.4, r.nextDouble() * 0.4, r.nextGaussian() * 0.4);
        }

        // Mocne trafienie - dodatkowy wskaznik obrazen.
        if (damage >= 4.0f) {
            world.addParticle(ParticleTypes.DAMAGE_INDICATOR, cx, cy + 0.4, cz, 0.0, 0.0, 0.0);
        }
    }

    /** Natychmiastowy wybuch w chwili smierci; mocniejszy, gdy to twoje zabojstwo. */
    public static void deathBurst(ClientWorld world, PlayerEntity p, boolean mine) {
        Random r = world.random;
        double cx = p.getX();
        double cy = p.getBodyY(0.5);
        double cz = p.getZ();

        int count = mine ? 60 : 30;
        for (int i = 0; i < count; i++) {
            world.addParticle(mine ? ParticleTypes.TOTEM_OF_UNDYING : ParticleTypes.SOUL,
                    cx, cy, cz,
                    r.nextGaussian() * 0.35, r.nextDouble() * 0.5, r.nextGaussian() * 0.35);
        }
        world.addParticle(ParticleTypes.EXPLOSION, cx, cy, cz, 0.0, 0.0, 0.0);

        if (mine) {
            world.playSound(cx, cy, cz, SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS,
                    0.7f, 1.4f, false);
        }
    }
}
