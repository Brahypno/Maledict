package org.brahypno.maledict.compat.irons;

public final class CheckCrown {
    private static void expect(double actual, double wanted) {
        if (Math.abs(actual - wanted) > .00001) throw new AssertionError(actual + " != " + wanted);
    }

    public static void main(String[] args) {
        var strike = new CrownRules.Surge(new CrownRules.Power(1));
        expect(strike.amplify(16, 20), 20);
        expect(strike.refund(30), 8);
        expect(strike.refund(0), 0);
        var chain = new CrownRules.Surge(new CrownRules.Power(1));
        for (int i = 0; i < 14; i++) expect(chain.amplify(4, 100), 5);
        expect(chain.amplify(4, 100), 5);
        expect(chain.refund(30), 15);
        var boosted = new CrownRules.Power(1.5f);
        var surge = new CrownRules.Surge(boosted);
        expect(surge.amplify(40, 100), 52.5);
        expect(surge.amplify(40, 100), 52.5);
        expect(surge.refund(90), 45);
        expect(boosted.duration(), 480);
        expect(boosted.sacred(), 5);
        expect(boosted.shard(), 3.125);
        expect(boosted.decoyTicks(), 75);
        expect(boosted.decoyBlock(), 7.5);
        expect(boosted.fall(), 10);
        expect(boosted.counter(), 2.5);
        expect(boosted.adaptation(), 3.75);
        expect(boosted.flare(false), 3.75);
        expect(boosted.flare(true), 7.5);
        expect(CrownRules.wardCost(4, true), 2);
        expect(CrownRules.wardCost(4, false), 1);
        expect(CrownRules.wardCost(3.75, true), 1);
        expect(CrownRules.wardCost(2.75, true), 0);
        expect(CrownRules.wardCost(5, true), 2);
        expect(new CrownRules.Surge(new CrownRules.Power(1)).amplify(100, 120), 125);
        expect(CrownRules.restoreInput(.06f, 1), .3);
        expect(CrownRules.restoreInput(-.5f, 1.3f), -1);
        expect(CrownRules.restoreInput(1.1f, 1.9f), 1.1);
        System.out.println("Crown regression checks passed");
    }
}
