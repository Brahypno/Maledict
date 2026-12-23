package org.brahypno.maledict.common.erosion;

import java.util.UUID;

/** A single target's accounting. Cast identity doubles as the area propagation group. */
public final class ErosionState {
    public record Cast(UUID owner, float base, boolean area, boolean legendary) {}
    public record Collapse(Cast cast, float wound, long due, boolean first) {}

    private Cast cast;
    private Collapse pending;
    private float instability;
    private float shareable;

    private float wound;
    private long nextAction, nextHurt, nextCollapse;
    private int received;
    private boolean collapsed;

    public ErosionState(Cast cast) {
        this.cast = cast;
        instability = cast.area ? 30 : 60;
    }

    public Cast cast() { return cast; }

    public float drainGrowth() {
        float growth = shareable;
        shareable = 0;
        return growth;
    }

    public void domainGrowth(float points, long now) {
        add(points, now);
    }

    private void grow(float points, long now) {
        if (cast.area) shareable += points;
        add(points, now);
    }

    public void refresh(Cast incoming) {
        if (incoming.base > cast.base) {
            cast = incoming;
            shareable = 0;
        }
    }

    public int stage() {return pending != null ? 3 : instability >= 75 ? 2 : instability >= 40 ? 1 : 0;}

    public void movement(float distance, long now) {
        grow(distance * 2, now);
    }

    public void action(long now) {
        if (now < nextAction) return;
        nextAction = now + 10;
        grow(20, now);
    }

    public void hurt(float loss, long now) {
        if (loss <= 0) return;
        wound = Math.min(cast.base * 2, wound + loss * .25F);
        if (now < nextHurt) return;
        nextHurt = now + 10;
        grow(8, now);
    }

    public boolean propagate(Cast group, long now) {
        if (cast != group || received >= 40) return false;
        received += 20;
        add(20, now);
        return true;
    }

    private void add(float points, long now) {
        instability += points;
        if (pending == null && instability >= 100 && now >= nextCollapse - 6) {
            instability -= 100;
            pending = new Collapse(cast, wound, now + 6, !collapsed);
            wound = 0;
        }
    }

    public Collapse tick(long now) {
        if (pending == null || now < pending.due) {
            add(0, now);
            return null;
        }
        Collapse result = pending;
        pending = null;
        collapsed = true;
        nextCollapse = now + 20;
        if (result.first && result.cast.legendary && !result.cast.area) instability += 50;
        return result;
    }
}
