package cn.blockforge.generated.slashbladereshslashblad.menu;

import java.util.List;
import cn.blockforge.generated.slashbladereshslashblad.BladeData;
import cn.blockforge.generated.slashbladereshslashblad.BladePartCatalog;
import cn.blockforge.generated.slashbladereshslashblad.GeneratedMod;
import cn.blockforge.generated.slashbladereshslashblad.SlashArtCatalog;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** 四个材料槽、一个无名之刃拆分槽、四个外观选择值与四个区域染色值都由服务端校验，按钮不会相信客户端数据。 */
public final class CustomBladeWorkbenchMenu extends AbstractContainerMenu {
    public static final int ASSEMBLE_BUTTON = 9000;
    public static final int SELECT_BUTTON_BASE = 10000;
    /** 染色按钮打包：base + (部件 << 24) | RGB，服务端按位拆分后再校验。 */
    public static final int DYE_BUTTON_BASE = 20000;
    /** 拆分按钮：手动重读拆分槽里的无名之刃，把四个区块拆回选择栏。 */
    public static final int DISASSEMBLE_BUTTON = 30000;
    public static final int SA_PART = 4;
    public static final int DYE_DATA_BASE = 5;
    public static final int DATA_COUNT = 9;
    /** 专属拆分槽索引：只收自定义制作出的无名之刃。 */
    public static final int BLADE_SLOT = 4;
    private final Container input;
    private final ContainerData selections;
    private final ContainerLevelAccess access;

    public CustomBladeWorkbenchMenu(int id, Inventory inventory, net.minecraft.network.RegistryFriendlyByteBuf buffer) {
        this(id, inventory, new SimpleContainer(5), defaultClientData(), ContainerLevelAccess.NULL);
    }

    /** 客户端占位数据：染色槽先按纯白，真正数值随菜单打开由服务端同步覆盖。 */
    private static ContainerData defaultClientData() {
        SimpleContainerData data = new SimpleContainerData(DATA_COUNT);
        for (int i = DYE_DATA_BASE; i < DATA_COUNT; i++) data.set(i, 0xFFFFFF);
        return data;
    }

    public CustomBladeWorkbenchMenu(int id, Inventory playerInventory, Container input, ContainerData selections,
                                    ContainerLevelAccess access) {
        super(GeneratedMod.CUSTOM_BLADE_WORKBENCH_MENU.get(), id);
        checkContainerSize(input, 5);
        checkContainerDataCount(selections, DATA_COUNT);
        this.input = input;
        this.selections = selections;
        this.access = access;
        addDataSlots(selections);
        int[] xs = {28, 28, 148, 148, 108};
        int[] ys = {34, 66, 34, 66, 8};
        for (int i = 0; i < 4; i++) addSlot(new PartSlot(input, i, xs[i], ys[i]));
        addSlot(new BladeSlot(input, BLADE_SLOT, xs[BLADE_SLOT], ys[BLADE_SLOT]));
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++)
            addSlot(new Slot(playerInventory, col + row * 9 + 9, 28 + col * 18, 111 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(playerInventory, col, 28 + col * 18, 169));
    }

    public int selection(int part) { return selections.get(part); }

    /** 拆分槽当前放的物品，界面用它画状态提示。 */
    public ItemStack bladeInSlot() { return input.getItem(BLADE_SLOT); }

    /** 某区域当前的 RGB 滤镜颜色；菜单打开时会先收到服务端的完整同步。 */
    public int dyeColor(int part) {
        if (part < 0 || part >= 4) return 0xFFFFFF;
        return selections.get(DYE_DATA_BASE + part) & 0xFFFFFF;
    }

    @Override public boolean clickMenuButton(Player player, int id) {
        if (id == ASSEMBLE_BUTTON) return assemble(player);
        if (id == DISASSEMBLE_BUTTON) return disassemble(player);
        if (id >= DYE_BUTTON_BASE) {
            int packed = id - DYE_BUTTON_BASE;
            int part = packed >>> 24;
            int rgb = packed & 0xFFFFFF;
            if (part < 0 || part >= 4) return false;
            selections.set(DYE_DATA_BASE + part, rgb);
            broadcastChanges();
            return true;
        }
        if (id >= SELECT_BUTTON_BASE) {
            int packed = id - SELECT_BUTTON_BASE;
            int part = packed / 1000;
            int value = packed % 1000;
            if (part < 0 || part > SA_PART) return false;
            int entryCount = part == SA_PART ? SlashArtCatalog.scan(player.registryAccess()).size()
                    : BladePartCatalog.scan(player.registryAccess()).size();
            if (value < 0 || value >= entryCount) return false;
            selections.set(part, value);
            broadcastChanges();
            return true;
        }
        return false;
    }

    private boolean assemble(Player player) {
        ItemStack blade = input.getItem(BLADE_SLOT);
        if (BladeData.customDisassembled(blade)) return reassemble(player, blade);
        if (!blade.isEmpty()) {
            // 拆分槽里已有刀但还没点拆分：不消耗材料，提示先拆分，避免误当新刀处理。
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "msg.slashbladeresh_slashblad.custom_disassemble_first"), true);
            return false;
        }
        for (int i = 0; i < 4; i++) if (!slots.get(i).hasItem()) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "msg.slashbladeresh_slashblad.custom_missing_parts"), true);
            return false;
        }
        List<BladePartCatalog.Entry> entries = BladePartCatalog.scan(player.registryAccess());
        if (entries.isEmpty()) return false;
        BladePartCatalog.Entry[] chosen = new BladePartCatalog.Entry[4];
        for (int i = 0; i < 4; i++) chosen[i] = entries.get(Math.clamp(selections.get(i), 0, entries.size() - 1));
        boolean metalBlade = input.getItem(0).is(GeneratedMod.QUENCHED_BLADE.get());
        boolean metalGuard = isTsuba(input.getItem(1));
        int attack = 2 + (metalBlade ? 1 : 0);
        int durability = 35 + (metalGuard ? 1 : 0);
        List<SlashArtCatalog.Entry> arts = SlashArtCatalog.scan(player.registryAccess());
        net.minecraft.resources.ResourceLocation slashArt = arts.isEmpty() ? SlashArtCatalog.DEFAULT
                : arts.get(Math.clamp(selections.get(SA_PART), 0, arts.size() - 1)).id();
        int[] colors = new int[4];
        for (int i = 0; i < 4; i++) colors[i] = dyeColor(i);
        ItemStack result = new ItemStack(GeneratedMod.CUSTOM_BLADE.get());
        BladeData.configureCustomBlade(result, attack, durability, chosen, slashArt, colors);
        for (int i = 0; i < 4; i++) input.removeItem(i, 1);
        if (!player.getInventory().add(result)) player.drop(result, false);
        access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F));
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                "msg.slashbladeresh_slashblad.custom_assembled", attack, durability), true);
        broadcastChanges();
        return true;
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 5) {
            if (!moveItemStackTo(stack, 5, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            int target = stack.is(GeneratedMod.CUSTOM_BLADE.get()) ? BLADE_SLOT : targetSlot(stack);
            if (target < 0 || !moveItemStackTo(stack, target, target + 1, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        return copy;
    }

    /** 拆分按钮：把槽里无名之刃的四个区块拆到选择栏（外观、SA、染色一并还原）。 */
    private boolean disassemble(Player player) {
        ItemStack stack = input.getItem(BLADE_SLOT);
        if (!BladeData.isCustomBlade(stack)) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "msg.slashbladeresh_slashblad.custom_blade_missing"), true);
            return false;
        }
        applyBladeToSelections(player, stack);
        BladeData.setCustomDisassembled(stack, true);
        input.setChanged();
        broadcastChanges();
        access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1.0F, 1.4F));
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                "msg.slashbladeresh_slashblad.custom_disassembled"), true);
        return true;
    }

    /** 拆分后就地重组：写回新的四区块外观与染色，攻击、耐久和养成原样保留。 */
    private boolean reassemble(Player player, ItemStack blade) {
        List<BladePartCatalog.Entry> entries = BladePartCatalog.scan(player.registryAccess());
        if (entries.isEmpty()) return false;
        BladePartCatalog.Entry[] chosen = new BladePartCatalog.Entry[4];
        for (int i = 0; i < 4; i++) chosen[i] = entries.get(Math.clamp(selections.get(i), 0, entries.size() - 1));
        List<SlashArtCatalog.Entry> arts = SlashArtCatalog.scan(player.registryAccess());
        net.minecraft.resources.ResourceLocation slashArt = arts.isEmpty() ? SlashArtCatalog.DEFAULT
                : arts.get(Math.clamp(selections.get(SA_PART), 0, arts.size() - 1)).id();
        int[] colors = new int[4];
        for (int i = 0; i < 4; i++) colors[i] = dyeColor(i);
        BladeData.reconfigureCustomBlade(blade, chosen, slashArt, colors);
        input.setChanged();
        access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F));
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                "msg.slashbladeresh_slashblad.custom_reassembled"), true);
        broadcastChanges();
        return true;
    }

    /** 读刀身记录，把四个区块的定义换算回当前部件列表的下标并写入选择值；找不到就保留原选项。 */
    private void applyBladeToSelections(Player player, ItemStack blade) {
        List<BladePartCatalog.Entry> entries = BladePartCatalog.scan(player.registryAccess());
        for (int i = 0; i < 4; i++) {
            net.minecraft.resources.ResourceLocation def =
                    BladeData.customPartResource(blade, i, "Definition", null);
            if (def == null) continue;
            for (int e = 0; e < entries.size(); e++) {
                if (entries.get(e).definition().equals(def)) { selections.set(i, e); break; }
            }
        }
        net.minecraft.resources.ResourceLocation art = cn.blockforge.generated.slashbladereshslashblad.SlashBladeBridge.getSlashArt(blade);
        if (art != null) {
            List<SlashArtCatalog.Entry> arts = SlashArtCatalog.scan(player.registryAccess());
            for (int e = 0; e < arts.size(); e++) {
                if (arts.get(e).id().equals(art)) { selections.set(SA_PART, e); break; }
            }
        }
        for (int i = 0; i < 4; i++) selections.set(DYE_DATA_BASE + i, BladeData.customPartColor(blade, i));
    }

    @Override public boolean stillValid(Player player) {
        return access.evaluate((level, pos) -> level.getBlockState(pos).is(GeneratedMod.CUSTOM_BLADE_WORKBENCH.get())
                && player.distanceToSqr(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5) <= 64.0, true);
    }

    private static int targetSlot(ItemStack stack) {
        if (isBladeMaterial(stack)) return 0;
        if (isTsuba(stack)) return 1;
        if (stack.is(GeneratedMod.BLADE_SHEATH.get())) return 2;
        if (stack.is(GeneratedMod.BLADE_HANDLE.get())) return 3;
        return -1;
    }
    private static boolean isBladeMaterial(ItemStack stack) {
        return stack.is(GeneratedMod.QUENCHED_BLADE.get()) || stack.is(GeneratedMod.WOODEN_BLADE_BLANK.get())
                || stack.is(GeneratedMod.BAMBOO_BLADE_BLANK.get());
    }
    private static boolean isTsuba(ItemStack stack) {
        return stack.is(GeneratedMod.TSUBA_WOOD_IRON.get()) || stack.is(GeneratedMod.TSUBA_WOOD_GOLD.get())
                || stack.is(GeneratedMod.TSUBA_WOOD_COPPER.get()) || stack.is(GeneratedMod.TSUBA_BAMBOO_IRON.get())
                || stack.is(GeneratedMod.TSUBA_BAMBOO_GOLD.get()) || stack.is(GeneratedMod.TSUBA_BAMBOO_COPPER.get())
                || stack.is(GeneratedMod.TSUBA_PURE_IRON.get()) || stack.is(GeneratedMod.TSUBA_PURE_GOLD.get())
                || stack.is(GeneratedMod.TSUBA_PURE_COPPER.get());
    }
    /** 拆分槽里是否已放刀：有刀时四个材料槽上锁，重组只改外观、不再喂新材料。 */
    public boolean bladeLoaded() { return !input.getItem(BLADE_SLOT).isEmpty(); }

    /** 材料槽：只收对应部件，且拆分槽放刀后整排上锁拒收任何物品。 */
    private static final class PartSlot extends Slot {
        private final int part;
        private PartSlot(Container container, int part, int x, int y) { super(container, part, x, y); this.part = part; }
        @Override public boolean mayPlace(ItemStack stack) {
            return targetSlot(stack) == part && container.getItem(BLADE_SLOT).isEmpty();
        }
        @Override public int getMaxStackSize() { return 1; }
    }

    /** 专属拆分槽：只收自定义制作台组装出的无名之刃，四件材料和其他刀都放不进。 */
    private static final class BladeSlot extends Slot {
        private BladeSlot(Container container, int index, int x, int y) { super(container, index, x, y); }
        @Override public boolean mayPlace(ItemStack stack) { return BladeData.isCustomBlade(stack); }
        @Override public int getMaxStackSize() { return 1; }
    }
}
