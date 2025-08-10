package com.phoen1x.registry;

import com.phoen1x.lantern.AnyLanternsBlock;
import com.phoen1x.lantern.AnyLanternsBlockItem;
import eu.pb4.polymer.core.api.item.PolymerItemGroupUtils;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

import static com.phoen1x.AnyLanternsPort.MOD_ID;

public class AnyLanternsBlocks {
    private static final String[] LANTERNS = {
            "copper_lantern",
            "grow_lantern",
            "gothic_bluefire_lantern",
            "gothic_lantern",
            "cat_lantern"
    };

    public static final Map<String, Block> BLOCKS = new LinkedHashMap<>();
    public static final Map<String, BlockItem> BLOCK_ITEMS = new LinkedHashMap<>();

    static {
        for (String name : LANTERNS) {
            Block block = registerBlock(name, s -> new AnyLanternsBlock(s, name), Block.Settings.copy(Blocks.LANTERN));
            BLOCKS.put(name, block);

            BlockItem item = registerBlockItem(name, s -> new AnyLanternsBlockItem(block, s), new Item.Settings());
            BLOCK_ITEMS.put(name, item);
        }
    }

    public static void registerBlocks() {
        ItemGroup.Builder builder = PolymerItemGroupUtils.builder();
        builder.icon(() -> new ItemStack(BLOCK_ITEMS.get("copper_lantern")));
        builder.displayName(Text.literal("Any Lanterns"));
        builder.entries((displayContext, entries) -> {
            for (BlockItem item : BLOCK_ITEMS.values()) {
                entries.add(new ItemStack(item));
            }
        });

        ItemGroup group = builder.build();
        PolymerItemGroupUtils.registerPolymerItemGroup(Identifier.of(MOD_ID, "blocks"), group);
    }

    public static Block registerBlock(String name, Function<AbstractBlock.Settings, Block> factory, AbstractBlock.Settings settings) {
        var key = RegistryKey.of(RegistryKeys.BLOCK, Identifier.of(MOD_ID, name));
        Block block = factory.apply(settings.registryKey(key));
        return Registry.register(Registries.BLOCK, key, block);
    }

    public static BlockItem registerBlockItem(String name, Function<Item.Settings, BlockItem> factory, Item.Settings settings) {
        var key = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, name));
        BlockItem item = factory.apply(settings.registryKey(key).useBlockPrefixedTranslationKey());
        return Registry.register(Registries.ITEM, key, item);
    }
}
