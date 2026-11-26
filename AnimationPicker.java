package pl.visuals.mod;

import java.util.concurrent.ThreadLocalRandom;

/** Wybiera animacje zabojstwa wg trybu ustawionego klawiszem K. */
public final class AnimationPicker {
    /** 0 = losowa, 1 = rekin, 2 = piorun, 3 = czarna dziura, 4 = fajerwerk. */
    public static final int MODES = 5;

    private AnimationPicker() {
    }

    public static KillAnimation create(int mode, double x, double y, double z, double viewX, double viewZ) {
        if (mode == 0) {
            mode = 1 + ThreadLocalRandom.current().nextInt(MODES - 1);
        }
        return switch (mode) {
            case 2 -> new LightningAnimation(x, y, z);
            case 3 -> new BlackHoleAnimation(x, y, z);
            case 4 -> new FireworkAnimation(x, y, z);
            default -> new SharkAnimation(x, y, z, viewX, viewZ);
        };
    }
}
