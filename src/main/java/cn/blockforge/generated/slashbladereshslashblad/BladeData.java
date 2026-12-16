package cn.blockforge.generated.slashbladereshslashblad;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class BladeData {
    private static final String ROOT = "SlashBladeResharpedForge";
    private static final String BLADE = "Blade";
    private static final String DAMAGE = "DamageBonus";
    private static final String DURABILITY = "DurabilityBonus";
    private static final String GUARD = "Guard";
    private static final String FOLDS = "SoulFolds";
    private static final String SOUL_ATTACK = "SoulAttackBonus";
    private static final String SOUL_FAIL_CHANCE = "SoulFailChance";
    private static final String RATIO = "ForgeRatio";
    private static final String RATIO_GRADE = "Grade";
    /** 融合时每种钢的枚数（1.0.4-r18 起支持混熔）。旧存档只有 Grade 一项，照常按单钢结算。 */
    private static final String RATIO_STEEL = "Steel";
    private static final String RATIO_LOW_CARBON = "LowCarbon";
    private static final String RATIO_HIGH_CARBON = "HighCarbon";
    private static final String[] RATIO_KEYS = {RATIO_STEEL, RATIO_LOW_CARBON, RATIO_HIGH_CARBON};
    private static final String HOT = "HotSince";
    private static final String HEAT_TICKS = "ForgeHeatTicks";
    private static final String HEAT_PENALTY = "ForgeHeatPenalty";
    private static final String HEAT_PENALTY_V2 = "ForgeHeatPenaltyHundredths";
    private static final String HEAT_DURABILITY_PENALTY = "ForgeHeatDurabilityPenaltyHundredths";
    private static final String UNDERHEAT_PENALTY = "ForgeUnderheatPenalty";
    private static final String UNDERHEAT_ATTACK_PENALTY = "ForgeUnderheatAttackPenalty";
    private static final String UNDERHEAT_RATIO = "ForgeUnderheatRatio";

    /**
     * 金属种类（融合钢与后续工件携带，决定成品刀的攻击/耐久上限修正）。
     * 1.0.4-r17 起：融合配方去掉铁，改用三种钢——钢、低碳钢、高碳钢。
     */
    public static final int GRADE_STEEL = 0;
    public static final int GRADE_LOW_CARBON = 1;
    public static final int GRADE_HIGH_CARBON = 2;
    /**
     * 每种金属单枚给的基数修正（1.0.4-r18 按用户要求定的基数）：
     * 钢 攻2/耐2、低碳钢 攻1/耐3、高碳钢 攻3/耐1。
     * 混熔时按各钢枚数加权平均、四舍五入，所以五枚同种钢就是这份基数本身。
     */
    private static final int[] GRADE_ATTACK = {2, 1, 3};
    private static final int[] GRADE_DURABILITY = {2, 3, 1};
    private static final String[] GRADE_NAME = {"钢", "低碳钢", "高碳钢"};

    public static final ResourceLocation SILVERBAMBOO =
            ResourceLocation.fromNamespaceAndPath("slashblade", "slashblade_silverbamboo");
    public static final ResourceLocation WHITE =
            ResourceLocation.fromNamespaceAndPath("slashblade", "slashblade_white");
    public static final ResourceLocation MUMEI =
            ResourceLocation.fromNamespaceAndPath("slashblade", "slashblade");
    public static final ResourceLocation RUBY =
            ResourceLocation.fromNamespaceAndPath("slashblade", "ruby");
    public static final ResourceLocation SLASHBLADE_WOOD =
            ResourceLocation.fromNamespaceAndPath("slashblade", "slashblade_wood");
    public static final ResourceLocation SLASHBLADE_BAMBOO =
            ResourceLocation.fromNamespaceAndPath("slashblade", "slashblade_bamboo");
    public static final ResourceLocation FROST_DEFINITION =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "frost");
    private static final String BLADE_STATE = "bladeState";
    private static final String BASE_ATTACK = "baseAttackModifier";
    private static final String MAX_DAMAGE = "maxDamage";
    private static final String CURRENT_DAMAGE = "Damage";

    private static final ResourceLocation PROUDSOUL = ResourceLocation.fromNamespaceAndPath("slashblade", "proudsoul");
    private static final ResourceLocation PROUDSOUL_INGOT = ResourceLocation.fromNamespaceAndPath("slashblade", "proudsoul_ingot");
    private static final ResourceLocation PROUDSOUL_SPHERE = ResourceLocation.fromNamespaceAndPath("slashblade", "proudsoul_sphere");

    private BladeData() {
    }

    /**
     * 读出物品自定义 NBT 的一份可改副本。
     * <p>1.21.1 的 {@code CustomData} 是不可变快照：必须先 {@code copyTag()}，
     * 改完再 {@link CustomData#set} 写回去。只拿 {@code copyTag()} 改了却不
     * {@code set}，改动会丢；反过来，{@code contains} 必须对着这份副本问，
     * 不能对着空快照问——否则刚写入的配比会被读成"没有记录"，
     * 攻击/耐久修正就会一律显示 0。</p>
     */
    public static CompoundTag data(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    private static CompoundTag root(ItemStack stack) {
        CompoundTag root = data(stack);
        if (!root.contains(ROOT)) {
            root.put(ROOT, new CompoundTag());
        }
        return root.getCompound(ROOT);
    }

    private static void save(ItemStack stack, CompoundTag root) {
        CompoundTag data = data(stack);
        data.put(ROOT, root);
        CustomData.set(DataComponents.CUSTOM_DATA, stack, data);
    }

    private static CompoundTag externalState(ItemStack stack) {
        return SlashBladeBridge.read(stack);
    }

    private static void saveExternalState(ItemStack stack, CompoundTag state) {
        SlashBladeBridge.write(stack, state);
    }

    public static boolean isSlashBlade(ItemStack stack) {
        return SlashBladeBridge.isBlade(stack);
    }

    /** 所有拔刀剑的耐久上限最低为 10；旧刀进入玩家背包后也会自动修正。 */
    public static void enforceMinimumDurability(ItemStack stack) {
        if (!isSlashBlade(stack)) return;
        CompoundTag state = externalState(stack);
        int maxDamage = state.getInt(MAX_DAMAGE);
        if (maxDamage >= 10) return;
        state.putInt(MAX_DAMAGE, 10);
        state.putInt(CURRENT_DAMAGE, Math.clamp(state.getInt(CURRENT_DAMAGE), 0, 10));
        saveExternalState(stack, state);
    }

    public static boolean isProudSoul(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return PROUDSOUL.equals(id) || PROUDSOUL_INGOT.equals(id) || PROUDSOUL_SPHERE.equals(id);
    }

    /** 锻造铁砧允许的三档耀魂材料：耀魂碎片、耀魂铁锭、耀魂宝珠。 */
    public static int proudSoulValue(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (PROUDSOUL.equals(id)) return 400;
        if (PROUDSOUL_INGOT.equals(id)) return 600;
        if (PROUDSOUL_SPHERE.equals(id)) return 1200;
        return 0;
    }

    public static int proudSoulKills(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (PROUDSOUL.equals(id)) return 1;
        if (PROUDSOUL_INGOT.equals(id)) return 2;
        if (PROUDSOUL_SPHERE.equals(id)) return 5;
        return 0;
    }

    public static int proudSoulDurability(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (PROUDSOUL.equals(id)) return 20;
        if (PROUDSOUL_INGOT.equals(id)) return 30;
        if (PROUDSOUL_SPHERE.equals(id)) return 60;
        return 0;
    }

    public static float damageBonus(ItemStack stack) {
        return root(stack).getFloat(DAMAGE);
    }

    public static int durabilityBonus(ItemStack stack) {
        return root(stack).getInt(DURABILITY);
    }

    public static void markBlade(ItemStack stack, float damage, int durability, String guard) {
        CompoundTag root = root(stack);
        root.putInt("DataVersion", 2);
        root.putBoolean(BLADE, true);
        root.putFloat(DAMAGE, damage);
        root.putInt(DURABILITY, durability);
        root.putString(GUARD, guard);
        save(stack, root);
    }

    /**
     * 将本附属的材质修正写入 SlashBlade Resharped 实际使用的 bladeState。
     * 该方法不依赖对方的 Forge 类，因此在没有开发依赖时也能编译。
     */
    public static void markCompatibleBlade(ItemStack stack, float damage, int durability, String guard, boolean bamboo) {
        CompoundTag state = externalState(stack);
        float baseAttack = state.contains(BASE_ATTACK) ? state.getFloat(BASE_ATTACK) : (bamboo ? 3.0f : 2.0f);
        int maxDamage = state.contains(MAX_DAMAGE) ? state.getInt(MAX_DAMAGE) : (bamboo ? 70 : 60);
        state.putFloat(BASE_ATTACK, Math.max(1.0f, baseAttack + damage));
        state.putInt(MAX_DAMAGE, Math.max(10, maxDamage + durability));
        state.putInt(CURRENT_DAMAGE, 0);
        state.putBoolean("isBroken", false);
        state.putBoolean("isSealed", false);
        state.putBoolean("isDefaultBewitched", false);
        saveExternalState(stack, state);
        markBlade(stack, damage, durability, guard);
    }

    /** 选择 SlashBladeResharped 注册的真实基础刀；本体是必需前置，不再生成替代刀。 */
    public static ItemStack createCompatibleBlade(int damage, int durability, String guard, boolean bamboo) {
        ResourceLocation bladeId = bamboo ? SLASHBLADE_BAMBOO : SLASHBLADE_WOOD;
        Item item = BuiltInRegistries.ITEM.get(bladeId);
        ItemStack result = new ItemStack(item);
        markCompatibleBlade(result, damage, durability, guard, bamboo);
        return result;
    }

    /** 只迁移本附属旧版标记的刀；不改玩家的其他拔刀剑。 */
    public static void migrateLegacy(ItemStack stack) {
        if (!isSlashBlade(stack)) return;
        CompoundTag root = root(stack);
        if (!root.getBoolean(BLADE)) return;
        if (root.getInt("DataVersion") < 2) {
            CompoundTag state = externalState(stack);
            CompoundTag old = data(stack).getCompound(BLADE_STATE);
            boolean basic = isSword(stack, SLASHBLADE_WOOD) || isSword(stack, SLASHBLADE_BAMBOO);
            float base = state.getFloat(BASE_ATTACK);
            if (basic && old.contains(BASE_ATTACK)) {
                state.putFloat(BASE_ATTACK, Math.max(1f, old.getFloat(BASE_ATTACK)));
                if (old.contains(MAX_DAMAGE)) state.putInt(MAX_DAMAGE, Math.max(10, old.getInt(MAX_DAMAGE)));
            } else {
                state.putFloat(BASE_ATTACK, Math.max(1f, base + root.getInt(DAMAGE)));
            }
            // 删除旧版附属写入的静态攻击项，保留其他模组写入的条目。
            var modifiers = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
            if (modifiers != null) {
                var entries = modifiers.modifiers().stream().filter(entry ->
                        !entry.modifier().id().equals(ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "upgrade_attack"))).toList();
                if (entries.isEmpty()) stack.remove(DataComponents.ATTRIBUTE_MODIFIERS);
                else stack.set(DataComponents.ATTRIBUTE_MODIFIERS,
                        new net.minecraft.world.item.component.ItemAttributeModifiers(entries, modifiers.showInTooltip()));
            }
            saveExternalState(stack, state);
            root.putInt("DataVersion", 2);
        }
        // v3：修回被"无配比 -3 攻 / +5 耐"误伤的木/竹成品刀（本附属标记、记录里攻击加成为负即是旧产物）。
        // 旧铁镡木偶当时被 1.0 保底截断过，简单回补差值会和金镡撞车，所以按新规则直接重算：
        // 新基础攻击 = 出厂值（木偶 2.0 / 竹光 3.0）+ 本次刀镡修正（金 +2 / 铁 0）+ 耀魂锻打累计增量。
        // 耀魂增量取"现值减去旧规则应得值"反推——旧规则被保底截断的部分不计入，宁可少补不可过补。
        if (root.getInt("DataVersion") < 3 && root.getInt(DAMAGE) < 0
                && (isSword(stack, SLASHBLADE_WOOD) || isSword(stack, SLASHBLADE_BAMBOO))) {
            boolean gold = "gold".equals(root.getString(GUARD));
            boolean bamboo = isSword(stack, SLASHBLADE_BAMBOO);
            float vanilla = bamboo ? 3.0f : 2.0f;
            CompoundTag state = externalState(stack);
            float soulGain = Math.max(0.0f, state.getFloat(BASE_ATTACK) - Math.max(1.0f, vanilla + root.getInt(DAMAGE)));
            state.putFloat(BASE_ATTACK, Math.max(1.0f, vanilla + (gold ? 2.0f : 0.0f) + soulGain));
            int durabilityShrink = Math.max(0, root.getInt(DURABILITY) - (gold ? 1 : 5));
            state.putInt(MAX_DAMAGE, Math.max(10, state.getInt(MAX_DAMAGE) - durabilityShrink));
            state.putInt(CURRENT_DAMAGE, Math.min(Math.max(0, state.getInt(CURRENT_DAMAGE)), state.getInt(MAX_DAMAGE)));
            saveExternalState(stack, state);
            root.putInt(DAMAGE, gold ? 2 : 0);
            root.putInt(DURABILITY, gold ? 1 : 5);
            root.putInt("DataVersion", 3);
        }
        save(stack, root);
    }

    /** 精炼数：前置记录在刀身上的 RepairCounter，每成功吸收一次耀魂 +1。 */
    public static int refineCount(ItemStack stack) {
        return externalState(stack).getInt("RepairCounter");
    }

    /**
     * 当前铁砧耀魂锻打的失败概率，直接记录在每把刀上。
     * 老刀第一次读取时沿用旧版按精炼数计算的概率；之后每次成功 +1%，每次失败 -1%，
     * 始终限制在 0%～50%。这样不会因升级丢失旧进度，也不会改动模组版本号。
     */
    public static double soulFoldFailChance(ItemStack stack) {
        migrateLegacy(stack);
        CompoundTag root = root(stack);
        if (root.contains(SOUL_FAIL_CHANCE)) {
            return Math.clamp(root.getDouble(SOUL_FAIL_CHANCE), 0.0, 0.5);
        }
        int refine = Math.max(0, refineCount(stack));
        double initial = refine < 10 ? 0.0 : refine >= 30 ? 0.5 : (refine - 10) / 40.0;
        root.putDouble(SOUL_FAIL_CHANCE, initial);
        save(stack, root);
        return initial;
    }

    /** 根据刚才的锻造结果调整下一锤概率：成功 +1%，失败 -1%。 */
    public static double adjustSoulFoldFailChance(ItemStack stack, boolean failed) {
        double next = Math.clamp(soulFoldFailChance(stack) + (failed ? -0.01 : 0.01), 0.0, 0.5);
        CompoundTag root = root(stack);
        root.putDouble(SOUL_FAIL_CHANCE, next);
        save(stack, root);
        return next;
    }

    /**
     * 增加攻击、耀魂和击杀数，并恢复已损耗的耐久，不改变耐久上限。
     * failed=true 表示这一锤锻造失手：伤害不再增长，杀敌数一点不给，
     * 只有耀魂数按原有效果减半、耐久恢复量由调用方同样先减半传入；
     * 精炼数不给，累计锻打次数照常记录。
     * 返回实际恢复的耐久点数。
     */
    public static int addSoulFold(ItemStack stack, int soul, int kills, int repairAmount, boolean failed) {
        migrateLegacy(stack);
        CompoundTag root = root(stack);
        root.putBoolean(BLADE, true);
        // 已经迁移过的刀保持更高版本号，别让每次锻打把 v3 标记降级回 v2。
        root.putInt("DataVersion", Math.max(2, root.getInt("DataVersion")));
        root.putInt(FOLDS, saturatedAdd(root.getInt(FOLDS), 1));
        int applied = 0;
        if (isSlashBlade(stack)) {
            CompoundTag state = externalState(stack);
            // 失手的这一锤不加伤害：攻击增量直接记 0，精炼数本来就不涨。
            float gain = failed ? 0.0F : RefinementCurve.nextSoulGain(state.getInt("RepairCounter"));
            root.putFloat(SOUL_ATTACK, root.getFloat(SOUL_ATTACK) + gain);
            save(stack, root);
            state.putFloat(BASE_ATTACK, state.getFloat(BASE_ATTACK) + gain);
            int soulGain = failed ? Math.max(0, soul) / 2 : Math.max(0, soul);
            int killGain = failed ? 0 : Math.max(0, kills);
            state.putInt("proudSoul", saturatedAdd(state.getInt("proudSoul"), soulGain));
            state.putInt("killCount", saturatedAdd(state.getInt("killCount"), killGain));
            applied = Math.max(0, repairAmount);
            state.putInt(CURRENT_DAMAGE, Math.max(0, state.getInt(CURRENT_DAMAGE) - applied));
            if (!failed) {
                state.putInt("RepairCounter", saturatedAdd(state.getInt("RepairCounter"), 1));
            }
            state.putBoolean("isBroken", false);
            saveExternalState(stack, state);
        } else {
            save(stack, root);
        }
        return applied;
    }

    private static int saturatedAdd(int value, int increment) {
        return (int) Math.min(Integer.MAX_VALUE, (long) Math.max(0, value) + Math.max(0, increment));
    }

    /* ---------------- 锻造链：锭材配比 / 灼热时间 ---------------- */

    /** 在融合钢上记录金属种类（钢/低碳钢/高碳钢），一路带到成品刀条。 */
    public static void putRatio(ItemStack stack, int grade) {
        CompoundTag data = data(stack);
        CompoundTag ratio = new CompoundTag();
        ratio.putInt(RATIO_GRADE, Math.clamp(grade, 0, 2));
        data.put(RATIO, ratio);
        CustomData.set(DataComponents.CUSTOM_DATA, stack, data);
    }

    /** 混熔记录：counts 按钢种（0 钢、1 低碳钢、2 高碳钢）记枚数，属性按枚数加权分配。 */
    public static void putMixedRatio(ItemStack stack, int[] counts) {
        CompoundTag data = data(stack);
        CompoundTag ratio = new CompoundTag();
        int dominant = 0;
        for (int g = 1; g < RATIO_KEYS.length; g++) {
            if (Math.max(0, counts[g]) > Math.max(0, counts[dominant])) dominant = g;
        }
        ratio.putInt(RATIO_GRADE, dominant);
        for (int g = 0; g < RATIO_KEYS.length; g++) {
            ratio.putInt(RATIO_KEYS[g], Math.max(0, counts[g]));
        }
        data.put(RATIO, ratio);
        CustomData.set(DataComponents.CUSTOM_DATA, stack, data);
    }

    public static boolean hasRatio(ItemStack stack) {
        CompoundTag data = data(stack);
        return data.contains(RATIO) && !data.getCompound(RATIO).isEmpty();
    }

    /** 金属种类：0 钢、1 低碳钢、2 高碳钢；没有记录时按钢处理。 */
    public static int ratioGrade(ItemStack stack) {
        return Math.clamp(data(stack).getCompound(RATIO).getInt(RATIO_GRADE), 0, 2);
    }

    public static String gradeName(int grade) {
        return GRADE_NAME[Math.clamp(grade, 0, 2)];
    }

    public static String ratioGradeName(ItemStack stack) {
        return isMixedRatio(stack) ? "融合钢" : GRADE_NAME[ratioGrade(stack)];
    }

    /** 是否两种及以上钢材混熔而成。 */
    public static boolean isMixedRatio(ItemStack stack) {
        CompoundTag ratio = data(stack).getCompound(RATIO);
        if (!ratio.contains(RATIO_STEEL)) return false;
        int parts = 0;
        for (String key : RATIO_KEYS) {
            if (ratio.getInt(key) > 0) parts++;
        }
        return parts >= 2;
    }

    /** 配比明细，如“钢×2、高碳钢×3”；单钢或旧记录返回钢种名。 */
    public static String ratioMixSummary(ItemStack stack) {
        CompoundTag ratio = data(stack).getCompound(RATIO);
        if (!ratio.contains(RATIO_STEEL)) return ratioGradeName(stack);
        StringBuilder text = new StringBuilder();
        for (int g = 0; g < RATIO_KEYS.length; g++) {
            int count = ratio.getInt(RATIO_KEYS[g]);
            if (count <= 0) continue;
            if (!text.isEmpty()) text.append("、");
            text.append(GRADE_NAME[g]).append("×").append(count);
        }
        return text.isEmpty() ? GRADE_NAME[0] : text.toString();
    }

    public static void copyRatio(ItemStack from, ItemStack to) {
        CompoundTag ratio = data(from).getCompound(RATIO);
        if (ratio.isEmpty()) return;
        CompoundTag data = data(to);
        data.put(RATIO, ratio.copy());
        CustomData.set(DataComponents.CUSTOM_DATA, to, data);
    }

    /**
     * 按各钢枚数加权平均、四舍五入。counts 长度 3（钢/低碳钢/高碳钢），
     * 枚数全 0 时退回 0。铁砧锤出融合钢时直接用这份算提示，
     * 不依赖物品 NBT 是否已经刷进 CustomData。
     */
    public static int weightedBonus(int[] counts, int[] table) {
        int total = 0;
        int sum = 0;
        int n = Math.min(RATIO_KEYS.length, counts == null ? 0 : counts.length);
        for (int g = 0; g < n; g++) {
            int count = Math.max(0, counts[g]);
            total += count;
            sum += count * table[g];
        }
        return total > 0 ? Math.round((float) sum / total) : 0;
    }

    public static int weightedAttack(int[] counts) {
        return weightedBonus(counts, GRADE_ATTACK);
    }

    public static int weightedDurability(int[] counts) {
        return weightedBonus(counts, GRADE_DURABILITY);
    }

    /** 单枚该钢种的攻击基数（钢 2、低碳钢 1、高碳钢 3）。 */
    public static int gradeAttack(int grade) {
        return GRADE_ATTACK[Math.clamp(grade, 0, 2)];
    }

    /** 单枚该钢种的耐久基数（钢 2、低碳钢 3、高碳钢 1）。 */
    public static int gradeDurability(int grade) {
        return GRADE_DURABILITY[Math.clamp(grade, 0, 2)];
    }

    /** 攻击/耐久修正：混熔按各钢枚数加权平均、四舍五入；单钢与旧记录照查表。 */
    private static int ratioWeighted(ItemStack stack, int[] table) {
        CompoundTag data = data(stack);
        if (!data.contains(RATIO)) return 0;
        CompoundTag ratio = data.getCompound(RATIO);
        if (ratio.contains(RATIO_STEEL) || ratio.contains(RATIO_LOW_CARBON) || ratio.contains(RATIO_HIGH_CARBON)) {
            int[] counts = new int[RATIO_KEYS.length];
            for (int g = 0; g < RATIO_KEYS.length; g++) {
                counts[g] = Math.max(0, ratio.getInt(RATIO_KEYS[g]));
            }
            int mixed = weightedBonus(counts, table);
            // 旧存档只有 Grade、三种计数全 0：退回按钢种查表，避免显示 0。
            if (counts[0] + counts[1] + counts[2] > 0) return mixed;
        }
        return table[ratioGrade(stack)];
    }

    public static float ratioAttackBonus(ItemStack stack) {
        // 欠火攻击损失允许保留 0.2 的小数步进；负值会真正扣到成刀基础攻击，但最终攻击仍保底 1。
        return ratioWeighted(stack, GRADE_ATTACK) - heatPenalty(stack) - underheatAttackPenalty(stack);
    }

    public static int ratioDurabilityBonus(ItemStack stack) {
        // 允许惩罚超过钢材加成并真正降低成刀耐久；所有写入点统一把最终耐久保底为 10。
        return ratioWeighted(stack, GRADE_DURABILITY)
                - Math.round(heatDurabilityPenalty(stack)) - underheatPenalty(stack);
    }

    /** 未烧透但融合成功时锁定 1～5 点整数耐久损失。 */
    public static void setUnderheatPenalty(ItemStack stack, int penalty) {
        CompoundTag data = data(stack);
        data.putInt(UNDERHEAT_PENALTY, Math.clamp(penalty, 0, 5));
        CustomData.set(DataComponents.CUSTOM_DATA, stack, data);
    }

    public static int underheatPenalty(ItemStack stack) {
        return Math.clamp(data(stack).getInt(UNDERHEAT_PENALTY), 0, 5);
    }

    /** 未烧透但融合成功时锁定 0.2～1.0 点攻击损失。 */
    public static void setUnderheatAttackPenalty(ItemStack stack, float penalty) {
        CompoundTag data = data(stack);
        data.putFloat(UNDERHEAT_ATTACK_PENALTY, Math.clamp(penalty, 0.0f, 1.0f));
        CustomData.set(DataComponents.CUSTOM_DATA, stack, data);
    }

    public static float underheatAttackPenalty(ItemStack stack) {
        return Math.clamp(data(stack).getFloat(UNDERHEAT_ATTACK_PENALTY), 0.0f, 1.0f);
    }

    /** 记录钢材离烧透还差多少：0 为烧透，1 为完全没烧，用于锤击时判定融合失败。 */
    public static void setUnderheatRatio(ItemStack stack, float ratio) {
        CompoundTag data = data(stack);
        data.putFloat(UNDERHEAT_RATIO, Math.clamp(ratio, 0.0f, 1.0f));
        CustomData.set(DataComponents.CUSTOM_DATA, stack, data);
    }

    public static float underheatRatio(ItemStack stack) {
        return Math.clamp(data(stack).getFloat(UNDERHEAT_RATIO), 0.0f, 1.0f);
    }

    /** 记录“出炉时刻”，用于动态锻造窗口与自然冷却倒计时。 */
    public static void setHotSince(ItemStack stack, long gameTime) {
        CompoundTag data = data(stack);
        data.putLong(HOT, gameTime);
        CustomData.set(DataComponents.CUSTOM_DATA, stack, data);
    }

    public static long hotSince(ItemStack stack) {
        return data(stack).getLong(HOT);
    }

    /** 记录工件在烧铁炉里累计受热的游戏刻；取出再放回时从这里继续。 */
    public static void setHeatTicks(ItemStack stack, int ticks) {
        CompoundTag data = data(stack);
        // r41 最慢材料和整把拔刀剑需要记录到 22.5 秒。
        data.putInt(HEAT_TICKS, Math.clamp(ticks, 0, 450));
        CustomData.set(DataComponents.CUSTOM_DATA, stack, data);
    }

    public static int heatTicks(ItemStack stack) {
        return Math.clamp(data(stack).getInt(HEAT_TICKS), 0, 450);
    }

    /** 拔刀剑完全冷却后移除临时炉温，不改它原有的模型、属性和养成数据。 */
    public static void clearHeat(ItemStack stack) {
        CompoundTag data = data(stack);
        data.remove(HEAT_TICKS);
        data.remove(HOT);
        CustomData.set(DataComponents.CUSTOM_DATA, stack, data);
    }

    /** 完美区间之后每 0.5 秒推进一次的过火攻击损失，以百分之一点保存，最多 2 点。 */
    public static void setHeatPenalty(ItemStack stack, float penalty) {
        CompoundTag data = data(stack);
        data.putInt(HEAT_PENALTY, Math.round(Math.clamp(penalty, 0.0f, 2.0f) * 100.0f));
        data.putBoolean(HEAT_PENALTY_V2, true);
        CustomData.set(DataComponents.CUSTOM_DATA, stack, data);
    }

    public static float heatPenalty(ItemStack stack) {
        CompoundTag data = data(stack);
        int raw = data.getInt(HEAT_PENALTY);
        // r41 旧物品记录的是 0～2 的整点损失；r42 用标记区分百分之一点的新格式。
        return Math.clamp(data.getBoolean(HEAT_PENALTY_V2) ? raw / 100.0f : raw, 0.0f, 2.0f);
    }

    /** 完美区间之后的过火耐久损失，以百分之一点保存，最多 10 点。 */
    public static void setHeatDurabilityPenalty(ItemStack stack, float penalty) {
        CompoundTag data = data(stack);
        data.putInt(HEAT_DURABILITY_PENALTY, Math.round(Math.clamp(penalty, 0.0f, 10.0f) * 100.0f));
        CustomData.set(DataComponents.CUSTOM_DATA, stack, data);
    }

    public static float heatDurabilityPenalty(ItemStack stack) {
        CompoundTag data = data(stack);
        if (!data.contains(HEAT_DURABILITY_PENALTY)) {
            // 兼容本轮修改前已经烧过的 r42 工件：旧记录曾同时代表攻击与耐久损失。
            return heatPenalty(stack);
        }
        return Math.clamp(data.getInt(HEAT_DURABILITY_PENALTY) / 100.0f, 0.0f, 10.0f);
    }

    /** 配比、过热损失与未烧透损失一起传给下一道工件。 */
    public static void copyForgeState(ItemStack from, ItemStack to) {
        copyRatio(from, to);
        setHeatPenalty(to, heatPenalty(from));
        setHeatDurabilityPenalty(to, heatDurabilityPenalty(from));
        setUnderheatPenalty(to, underheatPenalty(from));
        setUnderheatAttackPenalty(to, underheatAttackPenalty(from));
        setUnderheatRatio(to, underheatRatio(from));
    }

    /** 清掉出炉时刻；炉温累计保留，方便失败后重新放回炉内续烧。 */
    public static void clearHotSince(ItemStack stack) {
        CompoundTag data = data(stack);
        data.remove(HOT);
        CustomData.set(DataComponents.CUSTOM_DATA, stack, data);
    }

    /* ---------------- 前置拔刀剑物品查询 ---------------- */

    /** 按注册名取 SlashBladeResharped 的真实刀剑；前置缺失时返回空栈。 */
    public static ItemStack sword(ResourceLocation id) {
        Item item = BuiltInRegistries.ITEM.get(id);
        return item == null || item == net.minecraft.world.item.Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    /** 从前置的 named_blades 数据注册表生成名刀·寒霜，保留定义里的模型、SA、攻击和耐久。 */
    public static ItemStack frostBlade(net.minecraft.core.HolderLookup.Provider registries) {
        try {
            return registries.lookupOrThrow(
                    mods.flammpfeil.slashblade.registry.slashblade.SlashBladeDefinition.REGISTRY_KEY)
                    .get(net.minecraft.resources.ResourceKey.create(
                            mods.flammpfeil.slashblade.registry.slashblade.SlashBladeDefinition.REGISTRY_KEY,
                            FROST_DEFINITION))
                    .map(holder -> holder.value().getBlade(registries))
                    .orElse(ItemStack.EMPTY);
        } catch (RuntimeException e) {
            return ItemStack.EMPTY;
        }
    }

    public static boolean isSword(ItemStack stack, ResourceLocation id) {
        Item item = BuiltInRegistries.ITEM.get(id);
        return item != net.minecraft.world.item.Items.AIR && stack.is(item);
    }

    /**
     * 只迁移养成数据，保留目标刀自身的模型、贴图、名称、招式和其他定义。
     * 攻击继承旧刀的实际基础攻击，再加上两种刀原始基础攻击的正向差值；
     * 精炼交给前置动态计算，不把精炼或玩家药水加成重复写进基础攻击。
     */
    public static void inheritProgress(ItemStack source, ItemStack target, ItemStack definition) {
        if (!isSlashBlade(source) || !isSlashBlade(target)) return;
        // 在副本上迁移旧版数据，不在产物完成前改动台上的原刀。
        ItemStack original = source.copy();
        migrateLegacy(original);
        CompoundTag sourceState = externalState(original);
        CompoundTag targetState = externalState(target);
        CompoundTag originalRoot = root(original);
        float targetBase = externalState(definition).getFloat(BASE_ATTACK);
        // 升级时先清掉旧刀的刀条/刀镡修正，只保留耀魂锻打养成，再以目标刀出厂值重算。
        // 这样旧刀每升一级都不会把同一份制刀修正重复叠加到新刀。
        float soulAttack = Math.max(0.0f, originalRoot.getFloat(SOUL_ATTACK));
        targetState.putFloat(BASE_ATTACK, Math.max(1.0f, targetBase + soulAttack));
        // 这三项是前置的原生养成计数，不是附属的锻打次数。
        for (String key : new String[]{"killCount", "proudSoul", "RepairCounter"}) {
            targetState.putInt(key, Math.max(targetState.getInt(key), sourceState.getInt(key)));
        }
        saveExternalState(target, targetState);

        // 只保留耀魂锻打养成；旧刀的刀条/刀镡修正必须清零，由本次新材料重新写入。
        CompoundTag sourceRoot = root(original);
        CompoundTag targetRoot = root(target);
        targetRoot.putInt(DAMAGE, 0);
        targetRoot.putInt(DURABILITY, 0);
        targetRoot.putInt(FOLDS, sourceRoot.getInt(FOLDS));
        targetRoot.putFloat(SOUL_ATTACK, sourceRoot.getFloat(SOUL_ATTACK));
        save(target, targetRoot);
    }

    public static void rememberDefinition(ItemStack blade, ItemStack definition) {
        CompoundTag root = root(blade);
        root.putFloat("DefinitionAttack", externalState(definition).getFloat(BASE_ATTACK));
        save(blade, root);
    }

    /**
     * 给制作台刀剑附加锻打修正：
     * 在继承后的真实基础值上叠加攻击和耐久修正，不重置当前耐久损耗。
     */
    public static void applyUpgradeBonus(ItemStack stack, float attack, int durability, String guard) {
        CompoundTag state = externalState(stack);
        float baseAttack = state.contains(BASE_ATTACK) ? state.getFloat(BASE_ATTACK) : 1.0f;
        int maxDamage = state.contains(MAX_DAMAGE) ? state.getInt(MAX_DAMAGE) : stack.getMaxDamage();
        state.putFloat(BASE_ATTACK, Math.max(1.0f, baseAttack + attack));
        state.putInt(MAX_DAMAGE, Math.max(10, maxDamage + durability));
        saveExternalState(stack, state);
        markBlade(stack, damageBonus(stack) + attack, durabilityBonus(stack) + durability, guard);
    }

    private static final String CUSTOM_PARTS = "CustomBladeParts";
    private static final String[] CUSTOM_PART_NAMES = {"Blade", "Guard", "Sheath", "Handle"};

    /** 写入自定义刀的四个模型来源、所选 SA 与四区域染色，并设置服务端真正使用的攻击与耐久。 */
    public static void configureCustomBlade(ItemStack stack, int attack, int durability, BladePartCatalog.Entry[] parts,
                                            ResourceLocation slashArt, int[] colors) {
        CompoundTag state = externalState(stack);
        state.putFloat(BASE_ATTACK, Math.max(1, attack));
        state.putInt(MAX_DAMAGE, Math.max(10, durability));
        state.putInt(CURRENT_DAMAGE, 0);
        state.putBoolean("isBroken", false);
        state.putBoolean("isSealed", false);
        if (parts.length > 0 && parts[0] != null) {
            state.putString("model", parts[0].model().toString());
            state.putString("texture", parts[0].texture().toString());
        }
        saveExternalState(stack, state);
        SlashBladeBridge.setSlashArt(stack, slashArt == null ? SlashArtCatalog.DEFAULT : slashArt);
        CompoundTag data = data(stack);
        CompoundTag custom = new CompoundTag();
        for (int i = 0; i < Math.min(4, parts.length); i++) {
            if (parts[i] == null) continue;
            CompoundTag part = new CompoundTag();
            part.putString("Definition", parts[i].definition().toString());
            part.putString("Model", parts[i].model().toString());
            part.putString("Texture", parts[i].texture().toString());
            part.putString("TranslationKey", parts[i].translationKey());
            // RGB 滤镜染色：0xFFFFFF 表示不染色，其余值在渲染时直接乘进部件贴图。
            if (colors != null && i < colors.length && (colors[i] & 0xFFFFFF) != 0xFFFFFF)
                part.putInt("Color", colors[i] & 0xFFFFFF);
            custom.put(CUSTOM_PART_NAMES[i], part);
        }
        data.put(CUSTOM_PARTS, custom);
        CustomData.set(DataComponents.CUSTOM_DATA, stack, data);
        markBlade(stack, Math.max(0, attack - 2), Math.max(0, durability - 35), "custom");
    }

    /** 读取某区域的 RGB 滤镜颜色（0xRRGGBB）；没有染色记录时返回纯白，即保持贴图原色。 */
    public static int customPartColor(ItemStack stack, int part) {
        if (part < 0 || part >= CUSTOM_PART_NAMES.length) return 0xFFFFFF;
        CompoundTag tag = data(stack).getCompound(CUSTOM_PARTS).getCompound(CUSTOM_PART_NAMES[part]);
        return tag.contains("Color") ? tag.getInt("Color") & 0xFFFFFF : 0xFFFFFF;
    }

    public static ResourceLocation customPartResource(ItemStack stack, int part, String key, ResourceLocation fallback) {
        if (part < 0 || part >= CUSTOM_PART_NAMES.length) return fallback;
        CompoundTag custom = data(stack).getCompound(CUSTOM_PARTS).getCompound(CUSTOM_PART_NAMES[part]);
        ResourceLocation value = ResourceLocation.tryParse(custom.getString(key));
        return value == null ? fallback : value;
    }

    /** 是否为本制作台组装出的自定义无名之刃：物品对得上，且四个区块的外观记录齐全。 */
    public static boolean isCustomBlade(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(GeneratedMod.CUSTOM_BLADE.get())) return false;
        CompoundTag custom = data(stack).getCompound(CUSTOM_PARTS);
        for (String name : CUSTOM_PART_NAMES) if (!custom.contains(name)) return false;
        return true;
    }

    /** 拆分标记：带标记的无名之刃再点组装时，是就地重组外观，不是消耗材料新开一把。 */
    public static boolean customDisassembled(ItemStack stack) {
        return isCustomBlade(stack)
                && data(stack).getCompound(CUSTOM_PARTS).getBoolean("Disassembled");
    }

    public static void setCustomDisassembled(ItemStack stack, boolean value) {
        if (!isCustomBlade(stack)) return;
        CompoundTag data = data(stack);
        CompoundTag custom = data.getCompound(CUSTOM_PARTS);
        if (value) custom.putBoolean("Disassembled", true); else custom.remove("Disassembled");
        data.put(CUSTOM_PARTS, custom);
        CustomData.set(DataComponents.CUSTOM_DATA, stack, data);
    }

    /**
     * 拆分后就地重组：只替换四个区块的外观来源、SA 与 RGB 染色，
     * 攻击、耐久上限、当前耐久损耗与耀魂锻打等养成记录原样保留。
     */
    public static void reconfigureCustomBlade(ItemStack stack, BladePartCatalog.Entry[] parts,
                                              ResourceLocation slashArt, int[] colors) {
        if (!isCustomBlade(stack)) return;
        if (parts.length > 0 && parts[0] != null) {
            CompoundTag state = SlashBladeBridge.read(stack);
            state.putString("model", parts[0].model().toString());
            state.putString("texture", parts[0].texture().toString());
            SlashBladeBridge.write(stack, state);
        }
        SlashBladeBridge.setSlashArt(stack, slashArt == null ? SlashArtCatalog.DEFAULT : slashArt);
        CompoundTag data = data(stack);
        CompoundTag custom = new CompoundTag();
        for (int i = 0; i < Math.min(4, parts.length); i++) {
            if (parts[i] == null) continue;
            CompoundTag part = new CompoundTag();
            part.putString("Definition", parts[i].definition().toString());
            part.putString("Model", parts[i].model().toString());
            part.putString("Texture", parts[i].texture().toString());
            part.putString("TranslationKey", parts[i].translationKey());
            if (colors != null && i < colors.length && (colors[i] & 0xFFFFFF) != 0xFFFFFF)
                part.putInt("Color", colors[i] & 0xFFFFFF);
            custom.put(CUSTOM_PART_NAMES[i], part);
        }
        data.put(CUSTOM_PARTS, custom);
        CustomData.set(DataComponents.CUSTOM_DATA, stack, data);
    }

    public static String customPartSummary(ItemStack stack) {
        CompoundTag custom = data(stack).getCompound(CUSTOM_PARTS);
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < CUSTOM_PART_NAMES.length; i++) {
            CompoundTag part = custom.getCompound(CUSTOM_PART_NAMES[i]);
            ResourceLocation id = ResourceLocation.tryParse(part.getString("Definition"));
            String key = part.getString("TranslationKey");
            if (i > 0) text.append(" / ");
            if (!key.isBlank()) {
                String translated = net.minecraft.network.chat.Component.translatable(key).getString();
                text.append(translated.equals(key) && id != null ? id.getPath() : translated);
            } else {
                text.append(id == null ? "?" : id.getPath());
            }
        }
        return text.toString();
    }
}
