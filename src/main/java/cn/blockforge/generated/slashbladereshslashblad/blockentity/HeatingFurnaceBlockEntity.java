package cn.blockforge.generated.slashbladereshslashblad.blockentity;

import cn.blockforge.generated.slashbladereshslashblad.BladeData;
import cn.blockforge.generated.slashbladereshslashblad.GeneratedMod;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** 烧铁炉：材料可随时夹出，炉温会随物品保存，放回后继续累计。 */
public class HeatingFurnaceBlockEntity extends BlockEntity {
    /** 铁锭维持原机制：5 秒烧透、10 秒熔化。 */
    public static final int FULL_HEAT_TICKS = 100;
    public static final int MELT_TICKS = 200;
    /** r41：低碳钢比钢快，高碳钢比钢慢；钢制工件沿用钢锭时间。 */
    public static final int LOW_CARBON_FULL_TICKS = 160;
    public static final int STEEL_FULL_TICKS = 200;
    public static final int HIGH_CARBON_FULL_TICKS = 240;
    /** 整把拔刀剑使用独立限制：10 秒进入过热，20 秒彻底报废。 */
    public static final int BLADE_RED_TICKS = 200;
    public static final int BLADE_MELT_TICKS = 400;
    public static final int BATCH_MAX = 5;
    public static final int FAILED_BLADE_IRON_YIELD = 3;

    private final SimpleContainer inventory = new SimpleContainer(1);
    private long heatStart;
    private int baseHeatTicks;

    public HeatingFurnaceBlockEntity(net.minecraft.world.level.block.entity.BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static HeatingFurnaceBlockEntity create(BlockPos pos, BlockState state) {
        return new HeatingFurnaceBlockEntity(GeneratedMod.HEATING_FURNACE_ENTITY.get(), pos, state);
    }

    public SimpleContainer items() { return inventory; }
    public boolean done() {
        ItemStack stored = inventory.getItem(0);
        return currentHeatTicks(level == null ? 0L : level.getGameTime()) >= fullHeatTicks(stored);
    }
    public boolean failedStored() { return inventory.getItem(0).is(GeneratedMod.HOT_FAILED_BLADE.get()); }
    public boolean bladeStored() { return BladeData.isSlashBlade(inventory.getItem(0)); }

    /** 每种材料的烧透时间；铁保持原来的 5 秒。 */
    public static int fullHeatTicks(ItemStack stack) {
        if (BladeData.isSlashBlade(stack)) return BLADE_RED_TICKS;
        if (stack.is(GeneratedMod.LOW_CARBON_STEEL.get()) || stack.is(GeneratedMod.HEATED_LOW_CARBON.get())) {
            return LOW_CARBON_FULL_TICKS;
        }
        if (stack.is(GeneratedMod.HIGH_CARBON_STEEL.get()) || stack.is(GeneratedMod.HEATED_HIGH_CARBON.get())) {
            return HIGH_CARBON_FULL_TICKS;
        }
        if (stack.is(GeneratedMod.STEEL_INGOT.get()) || stack.is(GeneratedMod.HEATED_STEEL.get())
                || stack.is(GeneratedMod.FUSED_STEEL.get()) || stack.is(GeneratedMod.HEATED_FUSED_STEEL.get())
                || isBladeWork(stack)) {
            return STEEL_FULL_TICKS;
        }
        return FULL_HEAT_TICKS;
    }

    /** 普通材料的过火时间为烧透时间的两倍；拔刀剑独立在 20 秒报废。 */
    public static int meltTicks(ItemStack stack) {
        return BladeData.isSlashBlade(stack) ? BLADE_MELT_TICKS : fullHeatTicks(stack) * 2;
    }

    public float heat(Level level, float partialTick) {
        ItemStack stored = inventory.getItem(0);
        if (stored.isEmpty()) return 0f;
        float ticks = baseHeatTicks + (float) (level.getGameTime() + partialTick - heatStart);
        return Math.clamp(ticks / fullHeatTicks(stored), 0f, 1f);
    }

    public float overburn(Level level, float partialTick) {
        ItemStack stored = inventory.getItem(0);
        if (failedStored() || stored.is(GeneratedMod.MOLTEN_IRON.get())) return 1f;
        float ticks = baseHeatTicks + (float) (level.getGameTime() + partialTick - heatStart);
        float redTicks = fullHeatTicks(stored);
        float meltTicks = meltTicks(stored);
        return Math.clamp((ticks - redTicks) / (meltTicks - redTicks), 0f, 1f);
    }

    private int currentHeatTicks(long now) {
        return currentHeatTicks(now, inventory.getItem(0));
    }

    /** 夹取时物品已从容器移除，因此必须用被夹出的物品计算它自己的上限。 */
    private int currentHeatTicks(long now, ItemStack stack) {
        return Math.clamp(baseHeatTicks + (int) Math.max(0L, now - heatStart), 0, meltTicks(stack));
    }

    private static boolean isBladeWork(ItemStack stack) {
        return stack.is(GeneratedMod.CRUDE_BLADE.get()) || stack.is(GeneratedMod.HEATED_CRUDE_BLADE.get())
                || stack.is(GeneratedMod.CLAY_BLADE.get()) || stack.is(GeneratedMod.HEATED_CLAY_BLADE.get());
    }

    /** 可加热材料对应的烧红形态；烧红材料自身也可放回续烧。 */
    public static Item heatedResult(ItemStack stack) {
        if (stack.is(Items.IRON_INGOT) || stack.is(GeneratedMod.HEATED_IRON.get())) return GeneratedMod.HEATED_IRON.get();
        if (stack.is(GeneratedMod.STEEL_INGOT.get()) || stack.is(GeneratedMod.HEATED_STEEL.get())) return GeneratedMod.HEATED_STEEL.get();
        if (stack.is(GeneratedMod.LOW_CARBON_STEEL.get()) || stack.is(GeneratedMod.HEATED_LOW_CARBON.get())) return GeneratedMod.HEATED_LOW_CARBON.get();
        if (stack.is(GeneratedMod.HIGH_CARBON_STEEL.get()) || stack.is(GeneratedMod.HEATED_HIGH_CARBON.get())) return GeneratedMod.HEATED_HIGH_CARBON.get();
        if (stack.is(GeneratedMod.FUSED_STEEL.get()) || stack.is(GeneratedMod.HEATED_FUSED_STEEL.get())) return GeneratedMod.HEATED_FUSED_STEEL.get();
        if (stack.is(GeneratedMod.CRUDE_BLADE.get()) || stack.is(GeneratedMod.HEATED_CRUDE_BLADE.get())) return GeneratedMod.HEATED_CRUDE_BLADE.get();
        if (stack.is(GeneratedMod.CLAY_BLADE.get()) || stack.is(GeneratedMod.HEATED_CLAY_BLADE.get())) return GeneratedMod.HEATED_CLAY_BLADE.get();
        if (stack.is(GeneratedMod.FAILED_BLADE.get())) return Items.IRON_INGOT;
        // 任意拔刀剑都可整把放进炉内加热；保留原物品和全部养成数据。
        if (BladeData.isSlashBlade(stack)) return stack.getItem();
        return null;
    }

    public static Item coldResult(ItemStack stack) {
        if (stack.is(GeneratedMod.HEATED_IRON.get()) || stack.is(GeneratedMod.MOLTEN_IRON.get())) return Items.IRON_INGOT;
        if (stack.is(GeneratedMod.HEATED_STEEL.get())) return GeneratedMod.STEEL_INGOT.get();
        if (stack.is(GeneratedMod.HEATED_LOW_CARBON.get())) return GeneratedMod.LOW_CARBON_STEEL.get();
        if (stack.is(GeneratedMod.HEATED_HIGH_CARBON.get())) return GeneratedMod.HIGH_CARBON_STEEL.get();
        if (stack.is(GeneratedMod.HEATED_FUSED_STEEL.get())) return GeneratedMod.FUSED_STEEL.get();
        if (stack.is(GeneratedMod.HEATED_CRUDE_BLADE.get())) return GeneratedMod.CRUDE_BLADE.get();
        if (stack.is(GeneratedMod.HEATED_CLAY_BLADE.get())) return GeneratedMod.CLAY_BLADE.get();
        return null;
    }

    public static ItemStack coldDisplay(ItemStack stack) {
        Item cold = coldResult(stack);
        if (stack.is(GeneratedMod.HOT_FAILED_BLADE.get())) cold = GeneratedMod.FAILED_BLADE.get();
        return new ItemStack(cold == null ? stack.getItem() : cold, stack.getCount());
    }

    public void dropStoredItems(net.minecraft.server.level.ServerLevel level, BlockPos pos) {
        ItemStack stored = inventory.getItem(0);
        if (!stored.isEmpty()) prepareTaken(stored, level.getGameTime());
        net.minecraft.world.Containers.dropContents(level, pos, inventory);
    }

    public ItemInteractionResult interactFurnace(Level level, BlockPos pos, Player player, ItemStack held, BlockHitResult hit) {
        if (level.isClientSide()) return ItemInteractionResult.SUCCESS;
        ItemStack stored = inventory.getItem(0);

        // 炉内材料无论烧到哪一步都能夹出。
        if (!stored.isEmpty() && (held.is(GeneratedMod.TONGS.get())
                || cn.blockforge.generated.slashbladereshslashblad.ForgeEvents.hasTongsInInventory(player))) {
            ItemStack taken = inventory.removeItemNoUpdate(0);
            prepareTaken(taken, level.getGameTime());
            int heat = BladeData.heatTicks(taken);
            boolean perfect = !taken.is(GeneratedMod.MOLTEN_IRON.get())
                    && !taken.is(GeneratedMod.HOT_FAILED_BLADE.get())
                    && !BladeData.isSlashBlade(taken) && inPerfectRange(taken, heat);
            giveBack(player, taken);
            reset();
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.7f, 1.3f);
            if (perfect) {
                tell(player, "烧制完美");
            }
            sync();
            return ItemInteractionResult.SUCCESS;
        }

        if (stored.isEmpty()) {
            ItemStack offhand = player.getOffhandItem() == held ? player.getMainHandItem() : player.getOffhandItem();
            if ((held.is(GeneratedMod.UNFINISHED_BLADE.get()) && offhand.is(Items.CLAY_BALL))
                    || (offhand.is(GeneratedMod.UNFINISHED_BLADE.get()) && held.is(Items.CLAY_BALL))) {
                ItemStack blade = held.is(GeneratedMod.UNFINISHED_BLADE.get()) ? held : offhand;
                ItemStack clay = held.is(Items.CLAY_BALL) ? held : offhand;
                ItemStack clayed = new ItemStack(GeneratedMod.CLAY_BLADE.get());
                BladeData.copyForgeState(blade, clayed);
                blade.shrink(1);
                clay.shrink(1);
                startHeating(level, clayed);
                tell(player, "覆土完成，刀条已入炉。");
                sync();
                return ItemInteractionResult.SUCCESS;
            }
            Item result = heatedResult(held);
            if (result != null) {
                int n = Math.min(held.getCount(), BATCH_MAX);
                ItemStack in = held.copyWithCount(n);
                held.shrink(n);
                if (!in.is(result)) {
                    ItemStack hot = new ItemStack(result, in.is(GeneratedMod.FAILED_BLADE.get())
                            ? Math.min(64, n * FAILED_BLADE_IRON_YIELD) : n);
                    BladeData.copyForgeState(in, hot);
                    in = hot;
                }
                // 金属每冷却 3 秒、拔刀剑每冷却 2 秒等于退回 1 秒烧制进度；重新入炉时继续累计。
                if (BladeData.hotSince(in) > 0) {
                    BladeData.setHeatTicks(in,
                            cn.blockforge.generated.slashbladereshslashblad.item.HotMetal.effectiveHeatTicks(level, in));
                }
                BladeData.clearHotSince(in);
                startHeating(level, in);
                tell(player, BladeData.isSlashBlade(in) ? "拔刀剑已入炉。" : "材料已入炉。");
                sync();
                return ItemInteractionResult.SUCCESS;
            }
            if (held.is(GeneratedMod.UNFINISHED_BLADE.get())) {
                tell(player, "未完成的刀条要先覆土：另一只手拿黏土，再右键炉子。");
                return ItemInteractionResult.SUCCESS;
            }
            if (held.isEmpty()) tell(player, "烧铁炉空着。材料放入后可随时用钳子夹出。 ");
            else tell(player, "炉子不收这个。");
            return ItemInteractionResult.SUCCESS;
        }

        tell(player, "炉内正在加热。");
        return ItemInteractionResult.SUCCESS;
    }

    /** r42：完美区间小幅延长到烧透时间的 45%，只在这里给玩家成功提示。 */
    public static int perfectEndTicks(ItemStack stack) {
        int full = fullHeatTicks(stack);
        return full + Math.max(20, full * 9 / 20);
    }

    private static boolean inPerfectRange(ItemStack stack, int heatTicks) {
        return heatTicks >= fullHeatTicks(stack) && heatTicks < perfectEndTicks(stack);
    }

    private void startHeating(Level level, ItemStack stack) {
        inventory.setItem(0, stack);
        baseHeatTicks = BladeData.heatTicks(stack);
        heatStart = level.getGameTime();
        level.playSound(null, worldPosition, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.9f, 1.0f);
    }

    private void prepareTaken(ItemStack stack, long now) {
        if (!stack.is(GeneratedMod.MOLTEN_IRON.get()) && !stack.is(GeneratedMod.HOT_FAILED_BLADE.get())) {
            BladeData.setHeatTicks(stack, currentHeatTicks(now, stack));
        }
        BladeData.setHotSince(stack, now);
    }

    private void reset() {
        heatStart = 0L;
        baseHeatTicks = 0;
    }

    /** 普通锻材按各自熔化时间处理；整把拔刀剑 10 秒过热、20 秒报废。 */
    public static void serverTick(Level level, BlockPos pos, BlockState state, HeatingFurnaceBlockEntity be) {
        ItemStack stored = be.inventory.getItem(0);
        if (stored.isEmpty() || stored.is(GeneratedMod.MOLTEN_IRON.get()) || stored.is(GeneratedMod.HOT_FAILED_BLADE.get())) return;
        int ticks = be.currentHeatTicks(level.getGameTime());
        BladeData.setHeatTicks(stored, ticks);
        boolean slashBlade = BladeData.isSlashBlade(stored);
        if (!slashBlade) {
            int perfectEnd = perfectEndTicks(stored);
            int meltAt = meltTicks(stored);
            // 完美区间后每 0.5 秒（10 tick）推进一次；同一条线性进度分别映射到
            // 攻击最多扣 2 点、耐久最多扣 10 点，直到熔化前达到各自上限。
            int steps = Math.max(0, (ticks - perfectEnd) / 10);
            int totalSteps = Math.max(1, (meltAt - perfectEnd) / 10);
            float progress = Math.clamp((float) steps / totalSteps, 0.0f, 1.0f);
            float attackPenalty = progress * 2.0f;
            float durabilityPenalty = progress * 10.0f;
            if (Math.abs(BladeData.heatPenalty(stored) - attackPenalty) >= 0.005f
                    || Math.abs(BladeData.heatDurabilityPenalty(stored) - durabilityPenalty) >= 0.005f) {
                BladeData.setHeatPenalty(stored, attackPenalty);
                BladeData.setHeatDurabilityPenalty(stored, durabilityPenalty);
                be.sync();
            }
        }
        int meltAt = meltTicks(stored);
        if (ticks < meltAt) return;
        ItemStack out;
        if (isBladeWork(stored)) {
            out = new ItemStack(GeneratedMod.HOT_FAILED_BLADE.get(), stored.getCount());
            BladeData.copyForgeState(stored, out);
            tellNearby((net.minecraft.server.level.ServerLevel) level, pos, "炉内刀条过火，已经变成失败的刀条！");
        } else {
            out = new ItemStack(GeneratedMod.MOLTEN_IRON.get(), stored.getCount());
            tellNearby((net.minecraft.server.level.ServerLevel) level, pos,
                    slashBlade ? "炉内拔刀剑已经熔化成融化的铁！" : "炉内金属已熔化成融化的铁！");
        }
        be.inventory.setItem(0, out);
        be.baseHeatTicks = meltAt;
        be.heatStart = level.getGameTime();
        level.playSound(null, pos, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.9f, 0.75f);
        be.sync();
    }

    private static void tellNearby(net.minecraft.server.level.ServerLevel level, BlockPos pos, String text) {
        for (Player player : level.players()) if (player.distanceToSqr(pos.getCenter()) <= 64.0) tell(player, text);
    }
    private static void tell(Player player, String text) { player.displayClientMessage(net.minecraft.network.chat.Component.literal(text), true); }
    private static void giveBack(Player player, ItemStack stack) { if (!stack.isEmpty()) player.getInventory().placeItemBackInInventory(stack); }
    private void sync() { setChanged(); if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }

    @Override public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) { CompoundTag tag = new CompoundTag(); saveAdditional(tag, registries); return tag; }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        heatStart = tag.getLong("HeatStart");
        baseHeatTicks = tag.getInt("BaseHeatTicks");
        inventory.setItem(0, ItemStack.parseOptional(registries, tag.getCompound("Slot0")));
        // r35 存档兼容：旧炉内已完成材料按彻底烧红处理。
        if (tag.getBoolean("Done") && baseHeatTicks == 0) baseHeatTicks = FULL_HEAT_TICKS;
    }
    @Override protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putLong("HeatStart", heatStart);
        tag.putInt("BaseHeatTicks", baseHeatTicks);
        tag.put("Slot0", inventory.getItem(0).saveOptional(registries));
    }
}
