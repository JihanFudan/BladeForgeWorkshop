package cn.blockforge.generated.slashbladereshslashblad.item;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** 过火金属的最终形态：夹出后 15 秒冷却为铁锭，没钳子时会灼伤并点燃玩家。 */
public class MoltenIronItem extends HotIngotItem {
    public static final int COOL_TICKS = 300;

    public MoltenIronItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.literal("夹出后 15 秒自然冷却为铁锭"));
        tooltip.add(Component.literal("没有钳子会持续灼伤并点燃你"));
    }
}
