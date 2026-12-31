package com.example.anytools;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/** Характеристики материала: твёрдость, тип и небольшая личная особенность каждого блока. */
public record Stats(String type, int durability, float miningSpeed, double damage, TagKey<Block> incorrect) {
    public static Stats of(Block block) {
        String id = BuiltInRegistries.BLOCK.getKey(block).getPath();
        String type = typeOf(id);
        float h = block.defaultDestroyTime();
        float own = (Math.floorMod(id.hashCode(), 21) - 10) * 0.05f; // от -0.5 до +0.5

        if (type.equals("magic")) {
            float speed = id.contains("command") ? 40f : id.equals("barrier") ? 30f
                    : id.equals("bedrock") ? 20f : 15f;
            return new Stats(type, 10000, speed + own, 10, BlockTags.INCORRECT_FOR_NETHERITE_TOOL);
        }
        float factor = switch (type) {
            case "wood" -> 1.15f;
            case "metal" -> 1.2f;
            case "gem" -> 1.25f;
            case "soil" -> 0.85f;
            case "glass" -> 1.6f;
            default -> 1f;
        };
        if (id.equals("gold_block")) return new Stats(type, 32, 12f, 0, BlockTags.INCORRECT_FOR_GOLD_TOOL);
        if (id.equals("iron_block")) return new Stats(type, 250, 7f, 2, BlockTags.INCORRECT_FOR_IRON_TOOL);

        float base = 2f + (float) Math.min(Math.sqrt(Math.max(h, 0)) * 1.8, 7);
        float speed = Math.max(1.5f, base * factor + own);
        if (h < 1.5f) return new Stats(type, type.equals("glass") ? 20 : 50, speed, 0.5, BlockTags.INCORRECT_FOR_WOODEN_TOOL);
        if (h < 3f)  return new Stats(type, 140, speed, 1, BlockTags.INCORRECT_FOR_STONE_TOOL);
        if (h < 5f)  return new Stats(type, 250, speed, 2, BlockTags.INCORRECT_FOR_IRON_TOOL);
        if (h < 30f) return new Stats(type, 1561, speed, 3, BlockTags.INCORRECT_FOR_DIAMOND_TOOL);
        return new Stats(type, 2031, speed, 4, BlockTags.INCORRECT_FOR_NETHERITE_TOOL);
    }

    private static String typeOf(String id) {
        if (has(id, "command", "barrier", "bedrock", "structure", "jigsaw", "portal", "spawner", "vault", "reinforced")
                || id.equals("light")) return "magic";
        if (has(id, "sandstone", "redstone", "glowstone")) return "stone";
        if (has(id, "diamond", "emerald", "amethyst", "quartz", "lapis", "prismarine", "obsidian")) return "gem";
        if (has(id, "glass", "ice")) return "glass";
        if (has(id, "iron", "gold", "copper", "netherite", "anvil", "chain")) return "metal";
        if (has(id, "planks", "log", "wood", "stem", "hyphae", "bamboo")) return "wood";
        if (has(id, "dirt", "sand", "gravel", "mud", "clay", "soil", "grass", "snow", "moss", "wool")) return "soil";
        return "stone";
    }

    private static boolean has(String id, String... parts) {
        for (String p : parts) if (id.contains(p)) return true;
        return false;
    }
}
