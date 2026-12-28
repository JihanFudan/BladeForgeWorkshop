package cn.blockforge.generated.slashbladereshslashblad.mixin;

import cn.blockforge.generated.slashbladereshslashblad.BladeWorkbenchRecipes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * 服务器有两处会把配方总表打包发给客户端（玩家进服 PlayerList#placeNewPlayer、
 * 重载数据包 PlayerList#reloadResources），两处都用 getOrderedRecipes() 的结果构造
 * ClientboundUpdateRecipesPacket。由于拔刀剑配方已在服务器配方表装载时被摘进保管区，
 * 这里在构造同步包的那一刻把保管区补回包里——这是全游戏唯一能看到这些配方的通道。
 * 客户端收到后走 replaceRecipes，又会被摘进客户端自己的保管区，供本模组界面使用。
 */
@Mixin(PlayerList.class)
public abstract class PlayerListRecipeSyncMixin {
    @ModifyArg(method = {"placeNewPlayer", "reloadResources"},
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/network/protocol/game/ClientboundUpdateRecipesPacket;<init>(Ljava/util/Collection;)V"),
            index = 0)
    private Collection<RecipeHolder<?>> readdStashedBladeRecipes(Collection<RecipeHolder<?>> sending) {
        try {
            MinecraftServer server = ((PlayerList) (Object) this).getServer();
            if (server == null) return sending;
            RecipeManager manager = server.getRecipeManager();
            List<RecipeHolder<?>> hidden = BladeWorkbenchRecipes.hiddenFor(manager);
            if (hidden.isEmpty()) return sending;
            List<RecipeHolder<?>> out = new ArrayList<>(sending);
            out.addAll(hidden);
            return out;
        } catch (RuntimeException e) {
            // 永不抛出：补不回去只是客户端本模组界面少配方，不影响连接。
            return sending;
        }
    }
}
