package cn.blockforge.generated.slashbladereshslashblad;

import cn.blockforge.generated.slashbladereshslashblad.item.HotBladeItem;
import cn.blockforge.generated.slashbladereshslashblad.item.HotFailedBladeItem;
import cn.blockforge.generated.slashbladereshslashblad.item.MoltenIronItem;
import cn.blockforge.generated.slashbladereshslashblad.blockentity.HeatingFurnaceBlockEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** 全局流程事件：灼热工件按加热时长自然冷却；双手（工具+板材）加工木/竹刀条。 */
public final class ForgeEvents {
    private ForgeEvents() {
    }

    private static final net.minecraft.resources.ResourceLocation MINIMUM_ATTACK =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "minimum_blade_attack");

    /** 虚弱可能把攻击降到零，原版会直接跳过伤害流程，因此攻击前先补基础下限。 */
    private static void refreshMinimumAttack(Player player) {
        var attribute = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        if (attribute == null) return;
        attribute.removeModifier(MINIMUM_ATTACK);
        ItemStack stack = player.getMainHandItem();
        if (!BladeData.isSlashBlade(stack)
                || !BladeData.data(stack).getCompound("SlashBladeResharpedForge").getBoolean("Blade")) return;
        double value = attribute.getValue();
        if (value < 1.0) attribute.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                MINIMUM_ATTACK, 1.0 - value, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
    }

    @SubscribeEvent
    public static void beforeBladeAttack(net.neoforged.neoforge.event.entity.player.AttackEntityEvent event) {
        refreshMinimumAttack(event.getEntity());
    }

    @SubscribeEvent
    public static void refreshBladeFloor(PlayerTickEvent.Pre event) {
        if (!event.getEntity().level().isClientSide()) refreshMinimumAttack(event.getEntity());
    }

    /** 弱化与减伤计算结束后，仅为本附属制作的刀补足最低一点；不干预取消的攻击。 */
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
    public static void minimumBladeDamage(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre event) {
        var source = event.getSource();
        if (!(source.getEntity() instanceof Player player) || source.getDirectEntity() != player) return;
        ItemStack stack = player.getMainHandItem();
        if (BladeData.isSlashBlade(stack) && BladeData.data(stack).getCompound("SlashBladeResharpedForge").getBoolean("Blade")
                && event.getNewDamage() < 1f) {
            event.setNewDamage(1f);
        }
    }

    /**
     * 整把拔刀剑出炉后的临时战斗效果：普通高温附加 3 点火焰伤害；超过 10 秒后，
     * 每多烧 1 秒获得 2 秒过热效果。过热期间刀身伤害降低 10%（至少降低 1 点），
     * 再独立附加 5 点火焰伤害；所有变化只作用于本次命中，不写进刀的面板。
     */
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOW)
    public static void heatedBladeDamage(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre event) {
        var source = event.getSource();
        if (!(source.getEntity() instanceof Player player) || source.getDirectEntity() != player) return;
        ItemStack blade = player.getMainHandItem();
        if (!BladeData.isSlashBlade(blade) || BladeData.hotSince(blade) <= 0) return;
        long elapsed = Math.max(0L, player.level().getGameTime() - BladeData.hotSince(blade));
        if (elapsed >= cn.blockforge.generated.slashbladereshslashblad.item.HotMetal.coolingTicks(blade)) return;
        long overheatDuration = overheatDurationTicks(blade);
        boolean overheated = overheatDuration > 0L && elapsed < overheatDuration;
        float bladeDamage = event.getNewDamage();
        if (overheated) {
            float reduction = Math.max(1.0f, bladeDamage * 0.10f);
            bladeDamage = Math.max(0.0f, bladeDamage - reduction);
        }
        event.setNewDamage(bladeDamage + (overheated ? 5.0f : 3.0f));
        if (!event.getEntity().fireImmune()) event.getEntity().igniteForSeconds(4.0f);
    }

    private static long overheatDurationTicks(ItemStack blade) {
        return Math.max(0L, BladeData.heatTicks(blade) - HeatingFurnaceBlockEntity.BLADE_RED_TICKS) * 2L;
    }

    /** 在拔刀剑提示中实时显示炉温、冷却和当前附加效果。 */
    @SubscribeEvent
    public static void heatedBladeTooltip(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent event) {
        ItemStack blade = event.getItemStack();
        if (!BladeData.isSlashBlade(blade) || BladeData.hotSince(blade) <= 0 || event.getContext().level() == null) return;
        long leftTicks = cn.blockforge.generated.slashbladereshslashblad.item.HotMetal.remainingCoolingTicks(blade, event.getContext());
        if (leftTicks <= 0) return;
        event.getToolTip().add(Component.literal((leftTicks + 19L) / 20L + " 秒后完全冷却"));
        long elapsed = Math.max(0L, event.getContext().level().getGameTime() - BladeData.hotSince(blade));
        long overheatLeft = Math.max(0L, overheatDurationTicks(blade) - elapsed);
        event.getToolTip().add(Component.literal("冷却期间攻击额外附带 " + (overheatLeft > 0L ? 5 : 3) + " 点火焰伤害"));
        if (overheatLeft > 0L) {
            event.getToolTip().add(Component.literal("过热：" + (overheatLeft + 19L) / 20L + " 秒内刀身伤害 -10%（至少 -1）"));
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        // 烧红的工件：背包里没有钳子就一直烫手，每秒 1 滴血（半颗心）。
        // 每秒结算一次而不是每 tick —— 每 tick 扣会被无敌帧吃掉，反而一点都不掉。
        if (player.tickCount % 20 == 0) {
            burnHotHands(player);
        }
        if (player.tickCount % 10 != 0) {
            return;
        }
        long now = player.level().getGameTime();
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            BladeData.enforceMinimumDurability(stack);
            BladeData.migrateLegacy(stack);
            if (BladeData.isSlashBlade(stack) && BladeData.hotSince(stack) > 0
                    && now - BladeData.hotSince(stack) >= cn.blockforge.generated.slashbladereshslashblad.item.HotMetal.coolingTicks(stack)) {
                BladeData.clearHeat(stack);
                continue;
            }
            if (stack.is(GeneratedMod.HOT_BLADE.get())
                    && now - BladeData.hotSince(stack) >= cn.blockforge.generated.slashbladereshslashblad.item.HotMetal.coolingTicks(stack)) {
                inventory.setItem(i, HotBladeItem.coolDown(stack));
                player.displayClientMessage(Component.literal("刀条自然冷却，现在是成品刀条了。"), true);
            }
            if (stack.is(GeneratedMod.HOT_FAILED_BLADE.get())
                    && now - BladeData.hotSince(stack) >= HotFailedBladeItem.COOL_TICKS) {
                inventory.setItem(i, HotFailedBladeItem.coolDown(stack));
                continue;
            }
            if (stack.is(GeneratedMod.MOLTEN_IRON.get())
                    && now - BladeData.hotSince(stack) >= MoltenIronItem.COOL_TICKS) {
                inventory.setItem(i, new ItemStack(Items.IRON_INGOT, stack.getCount()));
                player.displayClientMessage(Component.literal("融化的铁已经自然冷却成铁锭。"), true);
                continue;
            }
            Item cold = HeatingFurnaceBlockEntity.coldResult(stack);
            if (cold != null && now - BladeData.hotSince(stack)
                    >= cn.blockforge.generated.slashbladereshslashblad.item.HotMetal.coolingTicks(stack)) {
                ItemStack cooled = new ItemStack(cold, stack.getCount());
                BladeData.copyForgeState(stack, cooled);
                inventory.setItem(i, cooled);
            }
        }
    }

    /** 背包或手上带着烧红金属、又没有钳子，就每秒灼伤并短暂点燃。 */
    private static void burnHotHands(ServerPlayer player) {
        boolean hot = false;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (cn.blockforge.generated.slashbladereshslashblad.item.HotMetal.isHot(player.getInventory().getItem(i))) {
                hot = true;
                break;
            }
        }
        if (!hot) {
            return;
        }
        if (hasTongsInInventory(player)) {
            // 背包里有钳子，随时能夹着工件，这是正确拿法，不烫。
            return;
        }
        cn.blockforge.generated.slashbladereshslashblad.item.HotMetal.burnSelf(player);
    }

    /** 钳子判定：背包（含快捷栏 36 格）和副手都算；只看手上拿没拿会漏掉“一手钳子一手工件”的拿法。 */
    public static boolean hasTongsInInventory(Player player) {
        if (player.getOffhandItem().is(GeneratedMod.TONGS.get())) {
            return true;
        }
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(GeneratedMod.TONGS.get())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 木质刀条新工序（用户要求：一只手拿木板、一只手拿切割刀）：
     * 切割刀 + 木板/竹板 右键 → 削出「刀条雏形」（削木头音效）；
     * 雕刻凿 + 刀条雏形 右键 → 雕成「木刀条/竹刀条」（继续削/凿音效）。
     * 两只手谁拿工具都算。
     */
    @SubscribeEvent
    public static void onTwoHandWork(PlayerInteractEvent.RightClickItem event) {
        Level level = event.getLevel();
        if (level.isClientSide || event.getEntity().isCrouching()) {
            return;
        }
        Player player = event.getEntity();
        ItemStack held = player.getItemInHand(event.getHand());
        ItemStack other = player.getItemInHand(event.getHand() == InteractionHand.MAIN_HAND
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        // ① 切割刀 + 板材 → 刀条雏形
        ItemStack knife = null;
        ItemStack board = null;
        if (held.is(GeneratedMod.CUTTING_KNIFE.get()) && boardOf(other) != null) {
            knife = held;
            board = other;
        } else if (other.is(GeneratedMod.CUTTING_KNIFE.get()) && boardOf(held) != null) {
            knife = other;
            board = held;
        }
        if (knife != null && board != null) {
            boolean bamboo = board.is(Items.BAMBOO_PLANKS);
            board.shrink(1);
            give(player, new ItemStack(bamboo ? GeneratedMod.BAMBOO_ROUGH.get() : GeneratedMod.WOODEN_ROUGH.get()));
            playWorkSound(level, player, bamboo ? SoundEvents.BAMBOO_BREAK : SoundEvents.AXE_STRIP);
            tell(player, "削出" + (bamboo ? "了竹质刀条雏形！" : "了木质刀条雏形！")
                    + "换雕刻凿（另一只手拿也行）右键一下，雕成刀条。");
            event.setCancellationResult(InteractionResult.CONSUME);
            event.setCanceled(true);
            return;
        }
        // ② 雕刻凿 + 刀条雏形 → 刀条
        ItemStack chisel = null;
        ItemStack rough = null;
        if (held.is(GeneratedMod.CARVING_CHISEL.get()) && roughOf(other) != null) {
            chisel = held;
            rough = other;
        } else if (other.is(GeneratedMod.CARVING_CHISEL.get()) && roughOf(held) != null) {
            chisel = other;
            rough = held;
        }
        if (chisel != null && rough != null) {
            boolean bamboo = rough.is(GeneratedMod.BAMBOO_ROUGH.get());
            rough.shrink(1);
            give(player, new ItemStack(bamboo ? GeneratedMod.BAMBOO_BLADE_BLANK.get() : GeneratedMod.WOODEN_BLADE_BLANK.get()));
            playWorkSound(level, player, SoundEvents.AXE_STRIP);
            tell(player, (bamboo ? "竹刀条" : "木刀条") + "雕好了！手持它右键，配齐背包里的刀镡、刀柄、刀鞘即可现场组装。");
            event.setCancellationResult(InteractionResult.CONSUME);
            event.setCanceled(true);
        }
    }

    /** 可用于切割的板材：返回对应产物（竹板走竹路线），不可用返回 null。 */
    private static Boolean boardOf(ItemStack stack) {
        if (stack.is(Items.BAMBOO_PLANKS) || stack.is(net.minecraft.tags.ItemTags.PLANKS)) {
            return Boolean.TRUE;
        }
        return null;
    }

    private static Boolean roughOf(ItemStack stack) {
        if (stack.is(GeneratedMod.WOODEN_ROUGH.get()) || stack.is(GeneratedMod.BAMBOO_ROUGH.get())) {
            return Boolean.TRUE;
        }
        return null;
    }

    private static void playWorkSound(Level level, Player player, net.minecraft.sounds.SoundEvent sound) {
        level.playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, 1.0f, 0.9f + level.random.nextFloat() * 0.2f);
        if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SMOKE,
                    player.getX(), player.getY() + 1.1, player.getZ(), 6, 0.25, 0.08, 0.25, 0.01);
        }
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    private static void tell(Player player, String text) {
        player.displayClientMessage(Component.literal(text), true);
    }
}
