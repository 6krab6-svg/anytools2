package com.example.anytools;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Эффекты работают только по событиям, без проверок каждый тик. */
public final class Effects {
    private static boolean hammering;

    public static void register() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register((target, source, base, taken, blocked) -> {
            if (blocked || !(source.getEntity() instanceof LivingEntity attacker)
                    || source.getDirectEntity() != attacker) return;
            ItemStack weapon = attacker.getMainHandItem();
            if (!AnyTools.ITEMS.containsValue(weapon.getItem())) return;
            var data = weapon.get(DataComponents.CUSTOM_MODEL_DATA);
            if (data == null || data.strings().isEmpty()) return;
            switch (data.strings().get(0)) {
                case "minecraft:magma_block", "minecraft:netherrack" -> target.igniteForSeconds(4);
                case "minecraft:ice", "minecraft:packed_ice", "minecraft:blue_ice", "minecraft:snow_block" ->
                        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                case "minecraft:soul_sand", "minecraft:soul_soil" ->
                        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
                case "minecraft:moss_block", "minecraft:slime_block" ->
                        target.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
                default -> {}
            }
        });

        // Молот копает 3x3
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            if (hammering || !(player instanceof ServerPlayer sp) || sp.isShiftKeyDown()) return;
            var hammer = AnyTools.ITEMS.get(ToolKind.HAMMER);
            ItemStack tool = sp.getMainHandItem();
            if (!tool.is(hammer) || !tool.isCorrectToolForDrops(state)) return;

            Vec3 look = sp.getLookAngle();
            double ax = Math.abs(look.x), ay = Math.abs(look.y), az = Math.abs(look.z);
            float hardness = state.getDestroySpeed(level, pos);

            hammering = true;
            try {
                for (int a = -1; a <= 1; a++) {
                    for (int b = -1; b <= 1; b++) {
                        if (a == 0 && b == 0) continue;
                        BlockPos p = ay >= ax && ay >= az ? pos.offset(a, 0, b)
                                : ax >= az ? pos.offset(0, a, b) : pos.offset(a, b, 0);
                        BlockState other = level.getBlockState(p);
                        float h = other.getDestroySpeed(level, p);
                        if (!sp.getMainHandItem().is(hammer)) return; // сломался
                        if (h < 0 || h > hardness + 1 || other.hasBlockEntity()
                                || !tool.isCorrectToolForDrops(other)) continue;
                        sp.gameMode.destroyBlock(p);
                    }
                }
            } finally {
                hammering = false;
            }
        });
    }
}
