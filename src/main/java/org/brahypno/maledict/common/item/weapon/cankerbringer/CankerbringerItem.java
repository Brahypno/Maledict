package org.brahypno.maledict.common.item.weapon.cankerbringer;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.registry.MaledictItems;
import org.brahypno.maledict.registry.MaledictSounds;

import java.util.List;

/**
 * 孳疮者：与 Malum 的 Catalyst Lobber 同构的三段式工具。
 *
 * <p>右键开锁（100 tick），背包里有最小意识的肇始时右键装填（20 tick），再右键发射；每发扣 1 点耐久
 * （上限 500），收起 100 tick 后自动上锁。弹药沿用 Catalyst Lobber 的固定物品消耗口径：
 * 装填时从背包里取出 1 个最小意识的肇始，不存在任何燃料数值。创造模式既不挂冷却，也不消耗弹药与耐久。
 *
 * <p>四段音效是本模组自己的事件（{@code maledict:item.cankerbringer.*}），不再复用 Malum 的
 * Catalyst Lobber 音效；素材与合成脚本见 {@code art/cankerbringer/tools/make_cankerbringer_sfx.py}。
 */
public class CankerbringerItem extends Item {
    public static final String STATE = "maledict:cankerbringer_state";
    public static final String STASHED_STATE = "maledict:cankerbringer_stashed_state";
    public static final String TIMER = "maledict:cankerbringer_timer";

    /**
     * 物品模型谓词：直接读 NBT 里的 {@link #STATE}。0 是收合图、1 换成开锁图、2 换成已装填图，
     * 谓词由 {@code MaledictItemProperties} 在客户端注册，模型由 {@code MaledictItemModels} 生成。
     */
    public static final ResourceLocation STATE_PROPERTY =
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "cankerbringer_state");
    public static final ResourceLocation FOX_PROPERTY =
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "cankerbringer_fox");
    public static final float LAUNCH_PITCH_OFFSET = -10.0F;

    private static final int UNLOCK_COOLDOWN = 100;
    private static final int PRIME_COOLDOWN = 20;
    private static final int LOCK_DELAY = 100;

    private static final String FOX_POUNCE_ZH = "飞狐";
    private static final String FOX_POUNCE_EN = "Fox Pounce";

    /** 提示框正文：血肉是混沌愚盲之物。 */
    private static final String FLESH_TOOLTIP = "tooltip.maledict.cankerbringer";
    /** 血肉的鲜红。 */
    private static final int FLESH_RED = 0xD32F2F;

    public CankerbringerItem(Properties properties) {
        super(properties);
    }

    /**
     * 彩蛋判定：这件工具被铁砧改名为「飞狐」或「Fox Pounce」时，物品和射弹都换成狐狸外观。
     * 只影响客户端外观，弹药消耗、耐久、爆炸次数、伤害与嬗变一律照旧。
     */
    public static boolean isFoxPounce(ItemStack stack) {
        if (!stack.has(DataComponents.CUSTOM_NAME)) {
            return false;
        }
        String name = stack.getHoverName().getString().trim();
        return FOX_POUNCE_ZH.equals(name) || FOX_POUNCE_EN.equalsIgnoreCase(name);
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(FLESH_TOOLTIP).withStyle(style -> style.withColor(FLESH_RED)));
    }

    public static int modelState(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt(STATE);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide() && stack.has(DataComponents.CUSTOM_DATA)) {
            CompoundTag tag = stack.get(DataComponents.CUSTOM_DATA).copyTag();
            int state = tag.getInt(STATE);
            if (state != 0) {
                int timer = tag.getInt(TIMER);
                if (selected && timer > 0) {
                    tag.remove(TIMER);
                    CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
                    return;
                }
                if (!selected) {
                    timer++;
                }
                if (timer >= LOCK_DELAY) {
                    tag.putInt(STASHED_STATE, state);
                    tag.remove(STATE);
                    tag.remove(TIMER);
                    CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
                    level.playSound(null, entity.blockPosition(), MaledictSounds.CANKERBRINGER_LOCK.get(), entity.getSoundSource(), 1.2F, 0.8F);
                    return;
                }
                tag.putInt(TIMER, timer);
                CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
            }
        }
        super.inventoryTick(stack, level, entity, slot, selected);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResultHolder.success(stack);
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        int state = tag.getInt(STATE);
        int cooldown = 0;
        SoundEvent sound;
        switch (state) {
            case 0 -> {
                cooldown = UNLOCK_COOLDOWN;
                state = Math.max(1, tag.getInt(STASHED_STATE));
                sound = MaledictSounds.CANKERBRINGER_UNLOCK.get();
            }
            case 1 -> {
                // 创造模式免弹药：不要求背包里有，也不扣。
                if (!player.getAbilities().instabuild) {
                    ItemStack ammo = findAmmo(player);
                    if (ammo.isEmpty()) {
                        return InteractionResultHolder.fail(stack);
                    }
                    ammo.shrink(1);
                }
                cooldown = PRIME_COOLDOWN;
                state = 2;
                sound = MaledictSounds.CANKERBRINGER_PRIME.get();
            }
            case 2 -> {
                if (!level.isClientSide) {
                    CankerbringerShotEntity shot =
                            new CankerbringerShotEntity(player, level, isFoxPounce(stack));
                    int angle = hand == InteractionHand.MAIN_HAND ? 225 : 90;
                    Vec3 spawn = player.position()
                            .add(player.getLookAngle().scale(0.5))
                            .add(0.5 * Math.sin(Math.toRadians((float) angle - player.yHeadRot)),
                                 player.getBbHeight() * 2.0F / 3.0F,
                                 0.5 * Math.cos(Math.toRadians((float) angle - player.yHeadRot)));
                    shot.shootFromRotation(player, player.getXRot(), player.getYRot(), LAUNCH_PITCH_OFFSET, 1.25F, 0.9F);
                    shot.setPos(spawn);
                    level.addFreshEntity(shot);
                }
                player.awardStat(Stats.ITEM_USED.get(this));
                if (!player.getAbilities().instabuild) {
                    stack.hurtAndBreak(1, player, net.minecraft.world.entity.LivingEntity.getSlotForHand(hand));
                }
                state = 1;
                sound = MaledictSounds.CANKERBRINGER_FIRE.get();
            }
            default -> {
                tag.remove(STATE);
                CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
                return InteractionResultHolder.fail(stack);
            }
        }
        if (!stack.isEmpty()) {
            tag.putInt(STATE, state);
            CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
        }
        // 创造模式不给冷却，开锁 / 装填 / 发射可以连着点。
        if (cooldown != 0 && !player.getAbilities().instabuild) {
            player.getCooldowns().addCooldown(this, cooldown);
        }
        level.playSound(null, player.blockPosition(), sound, player.getSoundSource(), 1.0F, 1.0F);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    /**
     * 弹药是最小意识的肇始：九个一组的小件，一个融合意识能拆成九个。
     */
    private static ItemStack findAmmo(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack candidate = player.getInventory().getItem(i);
            if (candidate.is(MaledictItems.GENESIS_OF_MICROCONSCIOUSNESS.get())) {
                return candidate;
            }
        }
        return ItemStack.EMPTY;
    }
}
