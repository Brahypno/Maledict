package org.brahypno.maledict.compat.irons;

import java.util.HashMap;
import java.util.Map;

final class BanquetState {
    enum Relic { CUP, QUILL, KNIFE, PLATE }
    record Timing(int firstDecay, int decay, int duration, int cooldown) {}

    private final Map<String, Long> recent = new HashMap<>();
    private long decayAt, calmSince = -1;
    long expires, ready;
    int stacks, leisure;
    Relic next;

    void interrupt() {
        calmSince = -1;
        leisure = 0;
    }

    void tick(long now, boolean held, boolean casting, Timing timing) {
        if (!held || now >= expires) {
            next = null;
            expires = 0;
        }
        if (!held || casting) interrupt();
        else {
            if (calmSince < 0) calmSince = now;
            leisure = (int) Math.min(2, (now - calmSince) / 100);
        }
        while (stacks > 0 && now >= decayAt) {
            stacks--;
            decayAt += timing.decay;
        }
        if (now % 20 == 0) recent.values().removeIf(until -> until <= now);
    }

    void success(String id, long now, Timing timing) {
        interrupt();
        Long until = recent.put(id, now + 400);
        if (next != null) {
            next = switch (next) {
                case CUP -> Relic.QUILL;
                case QUILL -> Relic.KNIFE;
                case KNIFE -> Relic.PLATE;
                case PLATE -> null;
            };
            if (next == null) expires = 0;
            return;
        }
        if (until == null || until <= now) stacks = Math.min(4, stacks + 1);
        decayAt = now + timing.firstDecay;
        if (stacks == 4 && now >= ready) {
            stacks = 0;
            next = Relic.CUP;
            expires = now + timing.duration;
            ready = now + timing.cooldown;
        }
    }

    static int mana(int cost, int stacks, double benefit, boolean cup) {
        if (cup) return 0;
        return Math.max(0, (int) Math.round(cost * (1 - stacks * benefit)));
    }

    static int plate(int ticks) {
        return ticks <= 0 ? ticks : Math.max(1, Math.round(ticks * .25f));
    }
}
