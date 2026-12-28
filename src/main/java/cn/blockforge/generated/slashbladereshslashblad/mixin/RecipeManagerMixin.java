package cn.blockforge.generated.slashbladereshslashblad.mixin;

import cn.blockforge.generated.slashbladereshslashblad.BladeData;
import cn.blockforge.generated.slashbladereshslashblad.BladeWorkbenchRecipes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** 从所有常规配方入口阻止拔刀剑走原版合成：配方表的两条装载路径
 *  （服务器数据包装载的 apply、客户端配方同步的 replaceRecipes）在收尾时把拔刀剑配方
 *  整条摘进 {@link BladeWorkbenchRecipes} 的保管区。配方总表里不再存在这些条目，
 *  机械动力自动合成、合成书、JEI/EMI 等任何直接枚举配方表的模组都看不到也拿不到；
 *  服务器下发同步包时由 {@link PlayerListRecipeSyncMixin} 补回，本模组照常读用。
 *  查询层拦截作为兜底保留。 */
@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {
    /** 服务器数据包装载：NeoForge 版 apply 收到的是原始 JSON，配方要到方法内部才解析并写入
     *  byName/byType 两张表，所以必须在 TAIL（表已建好）时摘除，不能在 HEAD 动输入。 */
    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V", at = @At("TAIL"))
    private void stashBladesAfterLoad(Map<ResourceLocation, ?> jsons, ResourceManager resourceManager,
            ProfilerFiller profiler, CallbackInfo ci) {
        BladeWorkbenchRecipes.stashBladeRecipes((RecipeManager) (Object) this);
    }

    /** 客户端收到配方同步：ClientPacketListener 走 replaceRecipes 重建配方表，同样在收尾摘除。
     *  单人游戏的集成服务器与客户端各有一个 RecipeManager 实例，互不影响。 */
    @Inject(method = "replaceRecipes(Ljava/lang/Iterable;)V", at = @At("TAIL"))
    private void stashBladesAfterSync(Iterable<RecipeHolder<?>> recipes, CallbackInfo ci) {
        BladeWorkbenchRecipes.stashBladeRecipes((RecipeManager) (Object) this);
    }

    /** 兜底拦截必须"永不抛出"：这里会被每次工作台/熔炉/铁砧的配方查询调用，
     *  任何一条模组配方的 assemble 或 getResultItem 抛出，都会顺着查询把玩家的存档操作炸掉。
     *  出现异常时按"不屏蔽"处理，宁可漏过滤也不崩游戏。
     */
    private static <I extends RecipeInput> boolean blocked(RecipeHolder<Recipe<I>> holder, I input, Level level) {
        try {
            if (level == null || input == null || holder == null) return false;
            if (!(holder.value() instanceof CraftingRecipe) && !(holder.value() instanceof SmithingRecipe)) return false;
            return BladeData.isSlashBlade(holder.value().getResultItem(level.registryAccess()))
                    || BladeData.isSlashBlade(holder.value().assemble(input, level.registryAccess()));
        } catch (RuntimeException e) {
            return false;
        }
    }
    @Inject(method = "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;", at = @At("RETURN"), cancellable = true)
    private <I extends RecipeInput> void blockSimple(RecipeType<?> type, I input, Level level,
            CallbackInfoReturnable<Optional<RecipeHolder<Recipe<I>>>> cir) {
        if (cir.getReturnValue().filter(h -> blocked(h, input, level)).isPresent()) cir.setReturnValue(Optional.empty());
    }
    @Inject(method = "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;Lnet/minecraft/resources/ResourceLocation;)Ljava/util/Optional;", at = @At("RETURN"), cancellable = true)
    private <I extends RecipeInput> void blockId(RecipeType<?> type, I input, Level level, net.minecraft.resources.ResourceLocation id,
            CallbackInfoReturnable<Optional<RecipeHolder<Recipe<I>>>> cir) {
        if (cir.getReturnValue().filter(h -> blocked(h, input, level)).isPresent()) cir.setReturnValue(Optional.empty());
    }
    @Inject(method = "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/crafting/RecipeHolder;)Ljava/util/Optional;", at = @At("RETURN"), cancellable = true)
    private <I extends RecipeInput> void blockCached(RecipeType<?> type, I input, Level level, RecipeHolder<?> cached,
            CallbackInfoReturnable<Optional<RecipeHolder<Recipe<I>>>> cir) {
        if (cir.getReturnValue().filter(h -> blocked(h, input, level)).isPresent()) cir.setReturnValue(Optional.empty());
    }
    @Inject(method = "getRecipesFor", at = @At("RETURN"), cancellable = true)
    private <I extends RecipeInput> void blockList(RecipeType<?> type, I input, Level level,
            CallbackInfoReturnable<List<RecipeHolder<Recipe<I>>>> cir) {
        cir.setReturnValue(cir.getReturnValue().stream().filter(h -> !blocked(h, input, level)).toList());
    }
}
