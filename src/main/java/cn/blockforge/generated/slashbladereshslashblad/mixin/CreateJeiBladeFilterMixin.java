package cn.blockforge.generated.slashbladereshslashblad.mixin;

import cn.blockforge.generated.slashbladereshslashblad.BladeWorkbenchRecipes;
import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Consumer;

/** 机械动力（Create）单独适配——JEI 展示侧。
 *  Create 的 JEI 插件（含"动力合成器"分类）列配方时全部经过
 *  CreateJEI#consumeAllRecipes / CreateJEI#consumeTypedRecipes 这两个静态入口，
 *  我们把传进去的消费者包一层：产出是拔刀剑的配方直接跳过，不进入 Create 的任何分类。
 *  只影响 Create 自己的界面与搜索，不改游戏配方总表、不改原版同步包。
 *  @Pseudo + require=0：没装 Create 或 Create 版本对不上时整条静默跳过，不影响游戏启动。 */
@Pseudo
@Mixin(targets = "com.simibubi.create.compat.jei.CreateJEI")
public class CreateJeiBladeFilterMixin {

    @ModifyArg(method = "consumeAllRecipes",
            at = @At(value = "INVOKE", target = "Ljava/util/Collection;forEach(Ljava/util/function/Consumer;)V"),
            index = 0, require = 0)
    private static Consumer<RecipeHolder<?>> filterAllRecipes(Consumer<RecipeHolder<?>> downstream) {
        return guarded(downstream);
    }

    @ModifyArg(method = "consumeTypedRecipes",
            at = @At(value = "INVOKE", target = "Ljava/util/List;forEach(Ljava/util/function/Consumer;)V"),
            index = 0, require = 0)
    private static Consumer<RecipeHolder<?>> filterTypedRecipes(Consumer<RecipeHolder<?>> downstream) {
        return guarded(downstream);
    }

    private static Consumer<RecipeHolder<?>> guarded(Consumer<RecipeHolder<?>> downstream) {
        HolderLookup.Provider registries = registryAccess();
        return holder -> {
            if (downstream == null) return;
            if (BladeWorkbenchRecipes.outputsSlashBlade(holder, registries)) return;
            downstream.accept(holder);
        };
    }

    private static HolderLookup.Provider registryAccess() {
        try {
            var level = Minecraft.getInstance().level;
            return level == null ? RegistryAccess.EMPTY : level.registryAccess();
        } catch (RuntimeException e) {
            return RegistryAccess.EMPTY;
        }
    }
}
