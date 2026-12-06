package org.brahypno.maledict.common.item.curio.starwater;

import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import org.brahypno.changelib.projectile.ProjectileGuidance;

import java.util.UUID;

@GameTestHolder("maledict")
@PrefixGameTestTemplate(false)
public final class StarwaterTrackingTest {
    @GameTest(template = "test_empty")
    public static void synergyReplacesOnlyTheTrackingRound(GameTestHelper helper) {
        var player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "StarwaterTest"));
        Vec3 velocity = new Vec3(1, 0.25, 0);

        Snowball first = launch(player, velocity, true);
        helper.assertTrue(StarwaterTracking.nextTracks(player), "Deflection should advance to the next round");
        helper.assertTrue(Math.abs(first.getDeltaMovement().length() - velocity.length()) < 1.0E-8,
                "The first shot should retain its launch speed");
        helper.assertTrue(ProjectileGuidance.attachedTo(first) == null, "The first shot should have no guidance");

        Snowball second = launch(player, velocity, true);
        Vec3 accelerated = velocity.scale(1.25);
        helper.assertTrue(second.getDeltaMovement().equals(accelerated), "The second shot should accelerate in place along its original vector");
        helper.assertTrue(ProjectileGuidance.attachedTo(second) == null, "Linking should replace Starwater's guidance");
        helper.assertTrue(!StarwaterTracking.nextTracks(player), "Acceleration should advance back to the deflection round");
        StarwaterTracking.onLaunch(new EntityJoinLevelEvent(second, player.level(), true));
        helper.assertTrue(second.getDeltaMovement().equals(accelerated), "Reloading should not apply acceleration twice");

        launch(player, velocity, true);
        Snowball fourth = launch(player, velocity, false);
        helper.assertTrue(ProjectileGuidance.attachedTo(fourth) != null, "Removing the link should restore guidance on the next tracking round");
        helper.succeed();
    }

    private static Snowball launch(FakePlayer player, Vec3 velocity, boolean trackingSynergy) {
        Snowball shot = new Snowball(player.level(), player);
        shot.setDeltaMovement(velocity);
        StarwaterTracking.recordLaunch(player, shot.getPersistentData(), trackingSynergy);
        StarwaterTracking.onLaunch(new EntityJoinLevelEvent(shot, player.level()));
        return shot;
    }
}
