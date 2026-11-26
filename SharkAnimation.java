package pl.visuals.mod;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

/**
 * REKIN: z podlogi wyskakuje rekin zrobiony z czasteczek, przeplywa lukiem przez miejsce smierci,
 * otwiera paszcze, ZJADA gracza (wybuch krwi + chlapniecie + dzwiek) i znika w podlodze.
 * Rekin plynie bokiem do ciebie, wiec widzisz go z profilu.
 */
public class SharkAnimation extends KillAnimation {
    private static final int DURATION = 54;
    /** Tick, w ktorym paszcza zatrzaskuje sie na ofierze. */
    private static final int BITE_TICK = 28;
    /** Ile tickow przed i po ugryzieniu rekin jest widoczny. */
    private static final int SWIM_TICKS = 22;
    /** Pol-dlugosc toru plywania (bloki). */
    private static final double REACH = 5.5;
    private static final double LENGTH = 3.4;
    private static final double MAX_R = 0.5;
    private static final int SLICES = 10;

    private static final DustParticleEffect BACK = new DustParticleEffect(0x5C7A8E, 1.2f);
    private static final DustParticleEffect SIDE = new DustParticleEffect(0x7F9BAE, 1.2f);
    private static final DustParticleEffect BELLY = new DustParticleEffect(0xEAF2F6, 1.2f);
    private static final DustParticleEffect FIN = new DustParticleEffect(0x3E5566, 1.1f);
    private static final DustParticleEffect EYE = new DustParticleEffect(0x101010, 0.8f);
    private static final DustParticleEffect TEETH = new DustParticleEffect(0xFFFFFF, 0.7f);
    private static final DustParticleEffect MOUTH = new DustParticleEffect(0xB01020, 0.9f);
    private static final DustParticleEffect BLOOD = new DustParticleEffect(0xC81414, 1.6f);
    private static final DustParticleEffect RIPPLE = new DustParticleEffect(0x4FB3FF, 1.0f);

    private final double x, y, z;
    /** Poziomy kierunek plywania (prostopadly do linii: ofiara -> ty). */
    private final Vec3d dir;
    private int age = 0;

    public SharkAnimation(double x, double y, double z, double viewX, double viewZ) {
        this.x = x;
        this.y = y;
        this.z = z;
        double dx = viewX - x;
        double dz = viewZ - z;
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 1.0e-3) {
            dx = 1.0;
            dz = 0.0;
            len = 1.0;
        }
        dx /= len;
        dz /= len;
        this.dir = new Vec3d(-dz, 0.0, dx);
    }

    @Override
    public boolean finished() {
        return age >= DURATION;
    }

    @Override
    public void tick(ClientWorld world) {
        age++;
        Random r = world.random;

        int swimStart = BITE_TICK - SWIM_TICKS;
        int swimEnd = BITE_TICK + SWIM_TICKS;

        // Wynurzenie: chlapniecie i kregi na wodzie w miejscu wejscia.
        if (age >= 2 && age <= 9) {
            splash(world, r, entryPoint(), age - 2);
        }
        if (age == 3) {
            Vec3d e = entryPoint();
            world.playSound(e.x, e.y, e.z, SoundEvents.ENTITY_GENERIC_SPLASH, SoundCategory.PLAYERS,
                    1.0f, 0.8f, false);
        }

        if (age >= swimStart && age <= swimEnd) {
            drawShark(world, r);
        }

        if (age == BITE_TICK) {
            bite(world, r);
        }
        // Krew w powietrzu tuz po ugryzieniu.
        if (age > BITE_TICK && age <= BITE_TICK + 10) {
            int n = 10 - (age - BITE_TICK);
            for (int i = 0; i < n; i++) {
                world.addParticle(BLOOD,
                        x + r.nextGaussian() * 0.5, y + 0.6 + r.nextDouble() * 1.2, z + r.nextGaussian() * 0.5,
                        0.0, 0.0, 0.0);
            }
        }

        // Zanurzenie: chlapniecie w miejscu wyjscia.
        if (age >= swimEnd - 6 && age <= swimEnd + 2) {
            splash(world, r, exitPoint(), age - (swimEnd - 6));
        }
        if (age == swimEnd - 4) {
            Vec3d e = exitPoint();
            world.playSound(e.x, e.y, e.z, SoundEvents.ENTITY_GENERIC_SPLASH, SoundCategory.PLAYERS,
                    0.9f, 1.1f, false);
        }
    }

    private Vec3d entryPoint() {
        return new Vec3d(x - dir.x * REACH, y + 0.1, z - dir.z * REACH);
    }

    private Vec3d exitPoint() {
        return new Vec3d(x + dir.x * REACH, y + 0.1, z + dir.z * REACH);
    }

    /** Pozycja nosa rekina na luku; u = -1 (wejscie) ... 0 (ugryzienie) ... +1 (wyjscie). */
    private Vec3d pathPos(double u) {
        double h = 2.4 * (1.0 - u * u) - 1.3;
        return new Vec3d(x + dir.x * u * REACH, y + h, z + dir.z * u * REACH);
    }

    /** Kierunek, w ktorym zwrocony jest rekin (styczna do luku). */
    private Vec3d heading(double u) {
        return new Vec3d(dir.x * REACH, -4.8 * u, dir.z * REACH).normalize();
    }

    private static double radius(double s) {
        return MAX_R * Math.sin(Math.PI * Math.pow(s, 0.55));
    }

    private Vec3d bodyCenter(Vec3d nose, Vec3d f, Vec3d right, double s) {
        double wag = Math.sin(age * 0.8 - s * 4.0) * 0.22 * s * s;
        return nose.subtract(f.multiply(s * LENGTH)).add(right.multiply(wag));
    }

    private static void put(ClientWorld world, ParticleEffect effect, Vec3d p) {
        world.addParticle(effect, p.x, p.y, p.z, 0.0, 0.0, 0.0);
    }

    private void drawShark(ClientWorld world, Random r) {
        double u = (age - BITE_TICK) / (double) SWIM_TICKS;
        Vec3d nose = pathPos(u);
        Vec3d f = heading(u);
        Vec3d right = f.crossProduct(new Vec3d(0.0, 1.0, 0.0)).normalize();
        Vec3d up = right.crossProduct(f);

        // Cialo: przekroje poprzeczne od nosa do ogona.
        for (int i = 0; i <= SLICES; i++) {
            double s = i / (double) SLICES;
            Vec3d c = bodyCenter(nose, f, right, s);
            double rad = radius(s);
            if (i == 0) {
                put(world, BACK, c);
                continue;
            }
            int pts = 6;
            for (int k = 0; k < pts; k++) {
                double a = Math.PI * 2.0 * k / pts + s * 0.6;
                double ca = Math.cos(a);
                double sa = Math.sin(a);
                Vec3d p = c.add(right.multiply(ca * rad * 0.85)).add(up.multiply(sa * rad));
                put(world, sa < -0.35 ? BELLY : (sa > 0.35 ? BACK : SIDE), p);
            }
        }

        // Pletwa grzbietowa.
        for (int k = 0; k < 5; k++) {
            double s = 0.26 + 0.045 * k;
            Vec3d c = bodyCenter(nose, f, right, s);
            double h = radius(s) + 0.6 * (1.0 - k / 5.0);
            put(world, FIN, c.add(up.multiply(h)));
        }

        // Pletwa ogonowa: dwa platy (gorny dluzszy).
        Vec3d tail = bodyCenter(nose, f, right, 1.0);
        for (int k = 1; k <= 3; k++) {
            Vec3d back = f.multiply(-0.13 * k);
            put(world, FIN, tail.add(back).add(up.multiply(0.24 * k)));
            put(world, FIN, tail.add(back).add(up.multiply(-0.16 * k)));
        }

        // Oczy.
        Vec3d eyeC = bodyCenter(nose, f, right, 0.1);
        double er = radius(0.1);
        put(world, EYE, eyeC.add(right.multiply(er * 0.9)).add(up.multiply(er * 0.4)));
        put(world, EYE, eyeC.add(right.multiply(-er * 0.9)).add(up.multiply(er * 0.4)));

        // Paszcza: otwiera sie przed ugryzieniem i zatrzaskuje w BITE_TICK.
        double m;
        if (age < BITE_TICK - 12) {
            m = 0.0;
        } else if (age <= BITE_TICK - 2) {
            m = Math.min(1.0, (age - (BITE_TICK - 12)) / 8.0);
        } else if (age <= BITE_TICK + 3) {
            m = Math.max(0.0, 1.0 - (age - (BITE_TICK - 2)) / 5.0);
        } else {
            m = 0.0;
        }
        if (m > 0.05) {
            double ang = m * 0.55;
            for (int j = 1; j <= 4; j++) {
                double d = j * 0.17;
                Vec3d base = nose.subtract(f.multiply(d * Math.cos(ang)));
                put(world, TEETH, base.add(up.multiply(d * Math.sin(ang))));
                put(world, TEETH, base.add(up.multiply(-d * Math.sin(ang))));
                if (m > 0.3 && j == 2) {
                    put(world, MOUTH, base);
                }
            }
        }

        // Krople wody sciekajace z brzucha, gdy rekin jest nad ziemia.
        if (nose.y > y + 0.3) {
            for (int i = 0; i < 2; i++) {
                Vec3d c = bodyCenter(nose, f, right, 0.2 + r.nextDouble() * 0.7);
                world.addParticle(ParticleTypes.FALLING_WATER, c.x, c.y - 0.3, c.z, 0.0, 0.0, 0.0);
            }
        }
    }

    /** Ugryzienie: krew, chlapniecie, dzwieki. */
    private void bite(ClientWorld world, Random r) {
        double cy = y + 1.0;
        for (int i = 0; i < 60; i++) {
            world.addParticle(BLOOD,
                    x + r.nextGaussian() * 0.35, cy + r.nextGaussian() * 0.4, z + r.nextGaussian() * 0.35,
                    0.0, 0.0, 0.0);
        }
        for (int i = 0; i < 40; i++) {
            world.addParticle(ParticleTypes.SPLASH, x, cy, z,
                    r.nextGaussian() * 0.25, 0.2 + r.nextDouble() * 0.3, r.nextGaussian() * 0.25);
        }
        for (int i = 0; i < 14; i++) {
            world.addParticle(ParticleTypes.CRIT, x, cy, z,
                    r.nextGaussian() * 0.4, r.nextDouble() * 0.4, r.nextGaussian() * 0.4);
        }
        world.playSound(x, cy, z, SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.PLAYERS, 1.4f, 0.6f, false);
        world.playSound(x, cy, z, SoundEvents.ENTITY_GENERIC_SPLASH, SoundCategory.PLAYERS, 1.2f, 0.7f, false);
    }

    /** Kregi na wodzie + fontanna chlapniec w punkcie wejscia/wyjscia rekina. */
    private void splash(ClientWorld world, Random r, Vec3d at, int step) {
        for (int i = 0; i < 6; i++) {
            world.addParticle(ParticleTypes.SPLASH,
                    at.x + r.nextGaussian() * 0.3, at.y, at.z + r.nextGaussian() * 0.3,
                    r.nextGaussian() * 0.1, 0.25 + r.nextDouble() * 0.2, r.nextGaussian() * 0.1);
        }
        double ring = (step + 1) * 0.3;
        int points = 14;
        for (int i = 0; i < points; i++) {
            double a = Math.PI * 2.0 / points * i;
            world.addParticle(RIPPLE, at.x + Math.cos(a) * ring, at.y, at.z + Math.sin(a) * ring,
                    0.0, 0.0, 0.0);
        }
        world.addParticle(ParticleTypes.BUBBLE_POP, at.x, at.y + 0.2, at.z, 0.0, 0.05, 0.0);
    }
}
