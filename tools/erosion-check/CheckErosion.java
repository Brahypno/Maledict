import org.brahypno.maledict.common.erosion.ErosionState;
import org.brahypno.maledict.common.erosion.ErosionState.Cast;

import java.util.UUID;

// javac -d build/erosion-check src/main/java/org/brahypno/maledict/common/erosion/ErosionState.java tools/erosion-check/CheckErosion.java
// java -cp build/erosion-check CheckErosion
public class CheckErosion {
    static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }

    public static void main(String[] args) {
        Cast original = new Cast(UUID.randomUUID(), 8, false, false);
        Cast stronger = new Cast(UUID.randomUUID(), 10, false, true);
        var state = new ErosionState(original);
        for (int i = 0; i < 4; i++) state.hurt(4, i * 10);
        state.hurt(8, 40); // 92 -> 100, 4 -> 6
        state.refresh(stronger);
        state.refresh(original);
        state.hurt(12, 41);
        check(state.tick(45) == null);
        var first = state.tick(46);
        check(first.cast() == original && first.wound() == 6 && first.first());
        for (int i = 0; i < 5; i++) state.action(50 + i * 10);
        var second = state.tick(96);
        check(second.cast() == stronger && !second.first() && second.wound() == 3);
        var solo = new ErosionState(stronger);
        solo.action(0);
        solo.action(9);
        check(solo.tick(15) == null && solo.stage() != 3);
        solo.action(16);
        check(solo.tick(22).first() && solo.stage() == 1);
        solo.hurt(1000000, 23);
        solo.movement(21, 24);
        check(solo.tick(35) == null && solo.tick(36) == null && solo.tick(41) == null);
        check(solo.tick(42).wound() == 20 && solo.stage() == 0);
        Cast batch = new Cast(original.owner(), 8, true, true);
        var area = new ErosionState(batch);
        check(!area.propagate(new Cast(original.owner(), 8, true, true), 0));
        check(area.propagate(batch, 0) && area.propagate(batch, 1) && !area.propagate(batch, 2));
        area.action(3);
        check(area.stage() == 2);
        area.action(13);
        area.refresh(stronger);
        check(area.tick(19).cast() == batch && area.stage() == 0);
        var stopped = new ErosionState(original);
        for (int t = 1; t <= 27; t++) stopped.domainGrowth(1.5f, t);
        check(stopped.tick(32) == null && stopped.tick(33).cast() == original);
        var linked = new ErosionState(batch);
        linked.hurt(8, 1);
        linked.action(1);
        linked.domainGrowth(28, 2);
        check(linked.stage() == 2 && linked.drainGrowth() == 28 && linked.drainGrowth() == 0);
        check(linked.propagate(batch, 3) && linked.drainGrowth() == 0);
        check(linked.tick(9).wound() == 2);
        System.out.println("Erosion sequence passed");
    }
}
