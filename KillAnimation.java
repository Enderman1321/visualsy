package pl.visuals.mod;

import net.minecraft.client.world.ClientWorld;

/** Wspolna baza animacji odtwarzanych po smierci gracza (tick po ticku). */
public abstract class KillAnimation {
    /** Wywolywane co tick klienta, dopoki animacja nie jest skonczona. */
    public abstract void tick(ClientWorld world);

    public abstract boolean finished();
}
