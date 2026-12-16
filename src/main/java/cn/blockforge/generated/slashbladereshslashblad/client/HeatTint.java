package cn.blockforge.generated.slashbladereshslashblad.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;

/**
 * 在同一张物品贴图上连续降低绿蓝分量，保留纹理、透明边缘与模型轮廓。
 * heat 是烧红的程度（红），orange 是过火的程度：在红的基础上适量提回绿色分量，
 * 同时继续压低蓝色，让颜色从暗红渐变成明亮橙色而不是黄色。
 */
final class HeatTint implements VertexConsumer {
    private final VertexConsumer target;
    private final float heat;
    private final float orange;
    private final float brightness;

    private HeatTint(VertexConsumer target, float heat, float orange, float brightness) {
        this.target = target;
        this.heat = heat;
        this.orange = orange;
        this.brightness = brightness;
    }

    static MultiBufferSource wrap(MultiBufferSource source, float heat, float orange) {
        return type -> new HeatTint(source.getBuffer(type), heat, orange, 1f);
    }

    /** 拔刀剑曲线：前 10 秒整把变红，之后继续变亮，20 秒报废；出炉后整把连续倒放冷却。 */
    static MultiBufferSource heatedBlade(MultiBufferSource source, net.minecraft.world.item.ItemStack stack,
                                         net.minecraft.world.level.Level level) {
        float ticks = cn.blockforge.generated.slashbladereshslashblad.item.HotMetal.effectiveHeatTicks(level, stack);
        float redTicks = cn.blockforge.generated.slashbladereshslashblad.blockentity.HeatingFurnaceBlockEntity.BLADE_RED_TICKS;
        float meltTicks = cn.blockforge.generated.slashbladereshslashblad.blockentity.HeatingFurnaceBlockEntity.BLADE_MELT_TICKS;
        float heat = Math.clamp(ticks / redTicks, 0f, 1f);
        float orange = Math.clamp((ticks - redTicks) / (meltTicks - redTicks), 0f, 1f);
        return wrap(source, heat, orange);
    }

    /** 普通烧红工件按各自材料的烧透/过火时间连续退色。 */
    static MultiBufferSource cooling(MultiBufferSource source, net.minecraft.world.item.ItemStack stack,
                                     net.minecraft.world.level.Level level) {
        float ticks = cn.blockforge.generated.slashbladereshslashblad.item.HotMetal.effectiveHeatTicks(level, stack);
        float full = cn.blockforge.generated.slashbladereshslashblad.blockentity.HeatingFurnaceBlockEntity.fullHeatTicks(stack);
        float melt = cn.blockforge.generated.slashbladereshslashblad.blockentity.HeatingFurnaceBlockEntity.meltTicks(stack);
        float heat = Math.clamp(ticks / full, 0f, 1f);
        float orange = Math.clamp((ticks - full) / (melt - full), 0f, 1f);
        return wrap(source, heat, orange);
    }

    @Override public VertexConsumer addVertex(float x, float y, float z) {
        target.addVertex(x, y, z); return this;
    }
    @Override public VertexConsumer setColor(int r, int g, int b, int a) {
        // 过火终点使用高亮纯橙比例 RGB(255, 112, 4)：比 r39 更亮、更橙，同时避免绿色过高发黄。
        float greenFactor = (1f - 0.74f * heat) * (1f - orange) + 0.44f * orange;
        float blueFactor = (1f - 0.94f * heat) * (1f - orange) + 0.016f * orange;
        target.setColor(Math.round(r * brightness), Math.round(g * greenFactor * brightness),
                Math.round(b * blueFactor * brightness), a);
        return this;
    }
    @Override public VertexConsumer setUv(float u, float v) { target.setUv(u, v); return this; }
    @Override public VertexConsumer setUv1(int u, int v) { target.setUv1(u, v); return this; }
    @Override public VertexConsumer setUv2(int u, int v) { target.setUv2(u, v); return this; }
    @Override public VertexConsumer setNormal(float x, float y, float z) { target.setNormal(x, y, z); return this; }
}
