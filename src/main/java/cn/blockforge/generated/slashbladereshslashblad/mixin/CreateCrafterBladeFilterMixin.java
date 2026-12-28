package cn.blockforge.generated.slashbladereshslashblad.mixin;

import cn.blockforge.generated.slashbladereshslashblad.BladeWorkbenchRecipes;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Optional;

/** 机械动力（Create）单独适配——实际合成侧。
 *  动力合成器的自动合成在 RecipeGridHandler#tryToApplyRecipe 里查一次原版合成台配方，
 *  查到的产出若是拔刀剑就当没查到（返回空）。这一层不依赖游戏配方总表的任何改动，
 *  即使全局隐藏机制哪天失效，动力合成器也造不出刀。
 *  查完会自然落到 Create 自己类型的配方上，不影响 Create 模组自身的机械合成配方。
 *  @Pseudo + require=0：没装 Create 或版本对不上时静默跳过。 */
@Pseudo
@Mixin(targets = "com.simibubi.create.content.kinetics.crafter.RecipeGridHandler")
public class CreateCrafterBladeFilterMixin {

    @Redirect(method = "tryToApplyRecipe", require = 0,
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;"))
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Optional blockSlashBladeCrafting(RecipeManager manager, RecipeType type, RecipeInput input, Level level) {
        Optional found = manager.getRecipeFor(type, input, level);
        try {
            if (found.isPresent() && BladeWorkbenchRecipes.outputsSlashBlade(
                    (RecipeHolder<?>) found.get(), level.registryAccess())) {
                return Optional.empty();
            }
        } catch (RuntimeException e) {
            // 判定失败按放行处理：还有配方总表查询层的拦截兜底，绝不炸合成链。
        }
        return found;
    }
}
