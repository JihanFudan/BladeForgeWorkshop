package cn.blockforge.generated.slashbladereshslashblad.item;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import cn.blockforge.generated.slashbladereshslashblad.BladeData;
import cn.blockforge.generated.slashbladereshslashblad.GeneratedMod;

/**
 * "烧红的金属"共有的几件事，刀条和锭子都走这里，免得同一套逻辑抄三遍：
 *
 * <ol>
 *   <li><b>自带 1 点伤害</b>：{@link #attackModifier()} 给物品挂 +1 攻击力，
 *       玩家空手本来是 1 点，拿着它就是 2 点。</li>
 *   <li><b>打中会点燃</b>：{@link #ignite(LivingEntity)}，被碰到的生物着火烧 4 秒。</li>
 *   <li><b>空手拿着会烫自己</b>：背包里没有钳子时每秒掉 1 滴血（半颗心）。
 *       这条在 {@link cn.blockforge.generated.slashbladereshslashblad.ForgeEvents}
 *       的玩家 tick 里结算——烫伤是"只要拿着就一直发生"，不属于物品自身的某个回调。</li>
 * </ol>
 *
 * <p>钳子的判定看背包（含快捷栏的 36 格）与副手：包里或副手有钳子就算有，
 * 主手拿着烧红工件也不影响。
 * 客户端要按同样的结果切换模型（见
 * {@link cn.blockforge.generated.slashbladereshslashblad.client.HeldBladeModels}），
 * 所以判定统一放这儿。</p>
 */
public final class HotMetal {
    private HotMetal() {
    }

    /** 攻击力修正的 id。 */
    private static final ResourceLocation ATTACK_ID =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "hot_metal_attack");

    /** 被烧红工件打中后的着火秒数。 */
    public static final float IGNITE_SECONDS = 4.0f;

    /** 没钳子时每秒烫掉的伤害值：1.0 点 = 半颗心 = 用户说的"1 滴血"。 */
    public static final float SELF_DAMAGE_PER_SECOND = 1.0f;

    /** 给物品属性表挂上"+1 攻击力"，注册物品时 {@code props.attributes(...)} 用。 */
    public static ItemAttributeModifiers attackModifier() {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(ATTACK_ID, 1.0, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .build();
    }

    /** 打中目标就点燃。物品在自己的 {@code hurtEnemy} 里调一下即可。 */
    public static void ignite(LivingEntity target) {
        if (!target.fireImmune()) {
            target.igniteForSeconds(IGNITE_SECONDS);
        }
    }

    /** 烫自己一下（伤害类型用"着火"，死亡提示会是"被火烧死"）。创造/旁观不扣。 */
    public static void burnSelf(Player player) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        player.hurt(player.damageSources().inFire(), SELF_DAMAGE_PER_SECOND);
        player.igniteForSeconds(2.0f);
    }

    /** 金属每加热 1 秒冷却 3 秒；整把拔刀剑单独限制为每加热 1 秒冷却 2 秒。 */
    public static int coolingTicks(ItemStack stack) {
        int heatTicks = BladeData.heatTicks(stack);
        if (heatTicks <= 0) return BladeData.isSlashBlade(stack) ? 200 : 300;
        return heatTicks * coolingRatio(stack);
    }

    private static int coolingRatio(ItemStack stack) {
        return BladeData.isSlashBlade(stack) ? 2 : 3;
    }

    /** 按当前世界时间计算剩余冷却刻数；没有世界时显示完整冷却时长。 */
    public static long remainingCoolingTicks(ItemStack stack, Item.TooltipContext context) {
        int total = coolingTicks(stack);
        long since = BladeData.hotSince(stack);
        if (context == null || context.level() == null || since <= 0) return total;
        return Math.max(0L, total - Math.max(0L, context.level().getGameTime() - since));
    }

    /** 灼热锭材和工件共用的倒计时，向上取整，避免最后不足一秒提前显示为 0。 */
    public static void appendCoolingTooltip(ItemStack stack, Item.TooltipContext context,
            List<Component> tooltip, TooltipFlag flag) {
        long left = (remainingCoolingTicks(stack, context) + 19L) / 20L;
        tooltip.add(Component.literal(left + " 秒后冷却"));
    }

    /** 当前剩余热量折算成有效烧制刻数；金属按 3 倍冷却，整把拔刀剑按 2 倍冷却。 */
    public static int effectiveHeatTicks(net.minecraft.world.level.Level level, ItemStack stack) {
        long since = BladeData.hotSince(stack);
        if (since <= 0) return BladeData.heatTicks(stack);
        int ratio = coolingRatio(stack);
        long remaining = coolingTicks(stack) - Math.max(0L, level.getGameTime() - since);
        return Math.clamp((int) Math.max(0L, remaining / ratio), 0,
                cn.blockforge.generated.slashbladereshslashblad.blockentity.HeatingFurnaceBlockEntity.meltTicks(stack));
    }

    /** 欠火比例：0 表示已烧透，1 表示完全没加热；各类融合惩罚都沿这条 x=y 直线变化。 */
    public static float underheatRatio(net.minecraft.world.level.Level level, ItemStack stack) {
        int required = cn.blockforge.generated.slashbladereshslashblad.blockentity.HeatingFurnaceBlockEntity.fullHeatTicks(stack);
        int effective = effectiveHeatTicks(level, stack);
        return Math.clamp((required - effective) / (float) required, 0.0f, 1.0f);
    }

    /** 融合成功时的整数耐久损失：从接近烧透的 1 点，线性增加到完全欠火的 5 点。 */
    public static int expectedUnderheatPenalty(net.minecraft.world.level.Level level, ItemStack stack) {
        float ratio = underheatRatio(level, stack);
        return ratio <= 0.0f ? 0 : Math.clamp((int) Math.ceil(ratio * 5.0f), 1, 5);
    }

    /** 融合成功时的攻击损失：按 0.2 的五档线性增加到 1.0。 */
    public static float expectedUnderheatAttackPenalty(net.minecraft.world.level.Level level, ItemStack stack) {
        float ratio = underheatRatio(level, stack);
        return ratio <= 0.0f ? 0.0f : Math.clamp((float) Math.ceil(ratio * 5.0f) / 5.0f, 0.2f, 1.0f);
    }

    /** 只要还有热量就能尝试钢材融合；是否失败由欠火比例直接作为随机概率。 */
    public static boolean canAttemptFusion(net.minecraft.world.level.Level level, ItemStack stack) {
        return BladeData.hotSince(stack) > 0 && effectiveHeatTicks(level, stack) > 0;
    }

    /** 其他锻打工序仍需至少 10 秒剩余冷却，避免彻底冷掉的工件继续加工。 */
    public static boolean forgeReady(net.minecraft.world.level.Level level, ItemStack stack) {
        long since = BladeData.hotSince(stack);
        long remaining = coolingTicks(stack) - Math.max(0L, level.getGameTime() - since);
        return since > 0 && remaining >= 200;
    }

    /** 这件物品是不是"烧红的金属"（客户端切模型、服务端算烫伤都问这一句）。 */
    public static boolean isHot(ItemStack stack) {
        return stack.getItem() instanceof Hot;
    }

    /** 标记接口：实现它就自动属于"烧红的金属"这一类。 */
    public interface Hot {
    }
}
