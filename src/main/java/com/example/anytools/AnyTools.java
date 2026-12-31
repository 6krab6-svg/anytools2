package com.example.anytools;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.EnumMap;
import java.util.Map;

public class AnyTools implements ModInitializer {
    public static final Map<ToolKind, Item> ITEMS = new EnumMap<>(ToolKind.class);
    public static RecipeSerializer<AnyToolRecipe> SERIALIZER;

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("anytools", path);
    }

    @Override
    public void onInitialize() {
        for (ToolKind kind : ToolKind.values()) {
            ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(kind.id));
            Item.Properties p = new Item.Properties().setId(key);
            ToolMaterial base = ToolMaterial.STONE; // реальные цифры задаёт Forge
            float d = (float) kind.damage, s = (float) kind.speed;
            Item item = switch (kind) {
                case PICKAXE, HAMMER -> new PickaxeItem(base, d, s, p);
                case AXE -> new AxeItem(base, d, s, p);
                case SHOVEL -> new ShovelItem(base, d, s, p);
                case HOE -> new HoeItem(base, d, s, p);
                default -> new SwordItem(base, d, s, p);
            };
            ITEMS.put(kind, Registry.register(BuiltInRegistries.ITEM, key, item));
        }
        SERIALIZER = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, id("any_tool"),
                new CustomRecipe.Serializer<>(AnyToolRecipe::new));
        Effects.register();

        // Примеры в творческой вкладке «Оружие»
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries -> {
            for (Item material : new Item[]{Items.DIRT, Items.STONE, Items.OBSIDIAN, Items.MAGMA_BLOCK,
                    Items.DIAMOND_BLOCK, Items.COMMAND_BLOCK, Items.BARRIER, Items.STRUCTURE_VOID}) {
                for (ToolKind kind : ToolKind.values()) {
                    entries.accept(Forge.create(kind, (BlockItem) material));
                }
            }
        });
    }
}
