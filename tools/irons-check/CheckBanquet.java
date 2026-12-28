package org.brahypno.maledict.compat.irons;

import static org.brahypno.maledict.compat.irons.BanquetState.*;

public class CheckBanquet {
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }

    public static void main(String[] args) {
        Timing timing = new Timing(240, 100, 400, 1200);
        BanquetState s = new BanquetState();
        s.success("a", 0, timing);
        s.success("a", 200, timing);
        s.success("a", 401, timing);
        check(s.stacks == 1);
        s.success("b", 402, timing);
        s.success("c", 403, timing);
        check(s.next == null && s.stacks == 3);
        s.success("d", 404, timing);
        check(s.stacks == 0 && s.ready == 1604 && s.next == Relic.CUP);
        s.tick(405, true, true, timing);
        s.tick(406, true, false, timing);
        check(s.next == Relic.CUP && mana(100, 0, .05, true) == 0);
        int t = 407;
        for (Relic r : Relic.values()) {
            check(s.next == r);
            s.success("e", t++, timing);
        }
        s.success("e", 411, timing);
        check(s.stacks == 0 && s.next == null);
        for (int i = 0; i < 4; i++) s.success("spell" + i, 1500 + i, timing);
        s.tick(1604, true, false, timing);
        check(s.stacks == 4 && s.next == null && mana(100, 4, .05, false) == 80);
        s.success("spell3", 1605, timing);
        check(s.next == Relic.CUP && s.ready == 2805 && s.stacks == 0);
        s.tick(1606, false, false, timing);
        check(s.next == null && s.ready == 2805);
        s.success("a", 1610, timing);
        s.success("b", 1611, timing);
        s.tick(1850, false, false, timing);
        check(s.stacks == 2);
        s.tick(1851, false, false, timing);
        check(s.stacks == 1);
        s.tick(1951, true, false, timing);
        s.tick(2051, true, false, timing);
        check(s.stacks == 0 && s.leisure == 1);
        s.tick(2151, true, false, timing);
        check(s.leisure == 2);
        s.interrupt();
        check(s.leisure == 0 && plate(0) == 0 && plate(1) == 1 && plate(40) == 10);
        s.success("a", 2900, timing);
        s.success("b", 2901, timing);
        s.success("c", 2902, timing);
        s.success("d", 2903, timing);
        s.tick(3302, true, false, timing);
        check(s.next == Relic.CUP);
        s.tick(3303, true, false, timing);
        check(s.next == null && s.ready == 4103 && s.stacks == 0);
    }
}
