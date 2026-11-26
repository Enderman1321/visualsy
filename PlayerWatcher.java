package pl.visuals.mod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Co tick obserwuje graczy w swiecie klienta: wykrywa utrate HP i smierc,
 * odpala efekty czasteczek oraz utrzymuje animowane wartosci HP dla HUD-a.
 */
public class PlayerWatcher {
    /** Ile ticków po ostatnim ataku uznajemy smierc gracza za "twoje zabojstwo". */
    private static final int KILL_CREDIT_TICKS = 60;

    /** Stan animacji i HP pojedynczego gracza. */
    public static class Tracked {
        float lastHealth;
        /** Wartosc paska, ktora szybko dogania prawdziwe HP. */
        float displayHealth;
        /** "Duch" paska - wolno dogania HP w dol, pokazuje ile wlasnie stracono. */
        float ghostHealth;
        /** Licznik rozblysku wiersza po otrzymaniu obrazen. */
        int flashTicks;
        boolean deathHandled;

        Tracked(float health) {
            this.lastHealth = health;
            this.displayHealth = health;
            this.ghostHealth = health;
        }

        public float displayHealth() {
            return displayHealth;
        }

        public float ghostHealth() {
            return ghostHealth;
        }

        public int flashTicks() {
            return flashTicks;
        }
    }

    private final Map<UUID, Tracked> tracked = new HashMap<>();
    private final Map<UUID, Integer> lastAttackTick = new HashMap<>();
    private final List<KillAnimation> animations = new ArrayList<>();
    private int tickCounter = 0;

    public Tracked get(UUID id) {
        return tracked.get(id);
    }

    public void clear() {
        tracked.clear();
        lastAttackTick.clear();
        animations.clear();
    }

    /** Wywolywane przy ataku lokalnego gracza - zapamietujemy cel, by przypisac mu zabojstwo. */
    public ActionResult onAttack(PlayerEntity player, World world, Hand hand, Entity target, EntityHitResult hit) {
        if (world.isClient() && target instanceof PlayerEntity) {
            lastAttackTick.put(target.getUuid(), tickCounter);
        }
        return ActionResult.PASS;
    }

    public void tick(MinecraftClient client) {
        ClientWorld world = client.world;
        if (world == null || client.player == null) {
            clear();
            return;
        }
        tickCounter++;

        Set<UUID> present = new HashSet<>();
        for (AbstractClientPlayerEntity p : world.getPlayers()) {
            UUID id = p.getUuid();
            present.add(id);

            float hp = p.getHealth();
            Tracked t = tracked.computeIfAbsent(id, k -> new Tracked(hp));

            boolean dead = p.isDead() || hp <= 0.0f;

            if (!dead && hp < t.lastHealth - 0.01f) {
                float damage = t.lastHealth - hp;
                t.flashTicks = 10;
                if (VisualsMod.areEffectsEnabled()) {
                    Effects.damageBurst(world, p, damage);
                }
            }

            if (dead && !t.deathHandled) {
                t.deathHandled = true;
                t.flashTicks = 20;
                if (VisualsMod.areEffectsEnabled() && p != client.player) {
                    if (isMyKill(id)) {
                        // Twoje zabojstwo: animacja wybrana klawiszem K (domyslnie rekin).
                        animations.add(AnimationPicker.create(VisualsMod.animationMode(),
                                p.getX(), p.getY(), p.getZ(), client.player.getX(), client.player.getZ()));
                    } else {
                        Effects.deathBurst(world, p, false);
                        animations.add(new DeathAnimation(p.getX(), p.getY(), p.getZ(), false));
                    }
                }
            } else if (!dead) {
                t.deathHandled = false;
            }

            // Animacja paska HP.
            t.displayHealth += (hp - t.displayHealth) * 0.35f;
            if (t.ghostHealth > hp) {
                t.ghostHealth += (hp - t.ghostHealth) * 0.06f;
            } else {
                t.ghostHealth = hp;
            }
            if (t.flashTicks > 0) {
                t.flashTicks--;
            }
            t.lastHealth = hp;
        }

        // Sprzatanie graczy, ktorych juz nie ma w swiecie.
        tracked.keySet().retainAll(present);
        lastAttackTick.keySet().removeIf(id -> tickCounter - lastAttackTick.get(id) > 400);

        // Trwajace animacje smierci (helisa + rozszerzajacy sie pierscien).
        Iterator<KillAnimation> it = animations.iterator();
        while (it.hasNext()) {
            KillAnimation a = it.next();
            if (VisualsMod.areEffectsEnabled()) {
                a.tick(world);
            }
            if (a.finished()) {
                it.remove();
            }
        }
    }

    private boolean isMyKill(UUID victim) {
        Integer last = lastAttackTick.get(victim);
        return last != null && tickCounter - last <= KILL_CREDIT_TICKS;
    }
}
