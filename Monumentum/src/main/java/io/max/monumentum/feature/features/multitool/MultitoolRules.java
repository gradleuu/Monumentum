package io.max.monumentum.feature.features.multitool;

import io.max.monumentum.util.nbt.MonumentaEnchantmentParser;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Identifier;

final class MultitoolRules {
  private static final String ENCHANTMENT = "Multitool";

  private static final Set<Block> INTERACTABLE =
      Stream.of(
              "acacia_button", "acacia_door", "acacia_fence_gate", "acacia_trapdoor", "anvil",
              "chipped_anvil", "damaged_anvil", "cherry_button", "cherry_door", "cherry_fence_gate",
              "cherry_trapdoor", "beacon", "birch_button", "birch_door", "birch_fence_gate",
              "birch_trapdoor", "black_bed", "black_shulker_box", "blue_bed", "blue_shulker_box",
              "brewing_stand", "brown_bed", "brown_shulker_box", "cake", "chain_command_block",
              "chest", "command_block", "comparator", "crafting_table", "cyan_bed",
              "cyan_shulker_box", "dark_oak_button", "dark_oak_door", "dark_oak_fence_gate",
              "dark_oak_trapdoor", "dispenser", "dragon_egg", "dropper", "enchanting_table",
              "ender_chest", "flower_pot", "furnace", "gray_bed", "gray_shulker_box", "green_bed",
              "green_shulker_box", "hopper", "jukebox", "jungle_button", "jungle_door",
              "jungle_fence_gate", "jungle_trapdoor", "lever", "light_blue_bed",
              "light_blue_shulker_box", "light_gray_bed", "light_gray_shulker_box", "lime_bed",
              "lime_shulker_box", "magenta_bed", "magenta_shulker_box", "mangrove_button",
              "mangrove_door", "mangrove_fence_gate", "mangrove_trapdoor", "note_block",
              "oak_button", "oak_door", "oak_fence_gate", "oak_trapdoor", "orange_bed",
              "orange_shulker_box", "pink_bed", "pink_shulker_box", "potted_acacia_sapling",
              "potted_allium", "potted_azure_bluet", "potted_birch_sapling", "potted_blue_orchid",
              "potted_brown_mushroom", "potted_cactus", "potted_dandelion",
              "potted_dark_oak_sapling", "potted_dead_bush", "potted_fern",
              "potted_jungle_sapling", "potted_oak_sapling", "potted_orange_tulip",
              "potted_oxeye_daisy", "potted_pink_tulip", "potted_poppy", "potted_red_mushroom",
              "potted_red_tulip", "potted_spruce_sapling", "potted_white_tulip", "pumpkin",
              "purple_bed", "purple_shulker_box", "red_bed", "red_shulker_box", "repeater",
              "repeating_command_block", "shulker_box", "spruce_button", "spruce_door",
              "spruce_fence_gate", "spruce_trapdoor", "stone_button", "structure_block", "tnt",
              "trapped_chest", "white_bed", "white_shulker_box", "yellow_bed", "yellow_shulker_box",
              "loom", "barrel", "smoker", "blast_furnace", "cartography_table", "fletching_table",
              "grindstone", "smithing_table", "stonecutter", "bell", "composter", "warped_door",
              "warped_trapdoor", "warped_fence_gate", "crimson_door", "crimson_trapdoor",
              "crimson_fence_gate")
          .map(id -> Registries.BLOCK.get(new Identifier(id)))
          .collect(Collectors.toUnmodifiableSet());

  private MultitoolRules() {}

  static int level(ItemStack stack) {
    return MonumentaEnchantmentParser.getLevel(stack, ENCHANTMENT);
  }

  static boolean keepsToolOnUse(BlockState block) {
    return block.isAir() || (INTERACTABLE.contains(block.getBlock()) && !block.isOf(Blocks.PUMPKIN));
  }

  static List<Item> family(ItemStack stack, int level) {
    boolean axeOrShovel = stack.isIn(ItemTags.AXES) || stack.isIn(ItemTags.SHOVELS);
    if (level == 1) {
      if (stack.isOf(Items.COMPASS) || stack.isOf(Items.SHEARS)) {
        return List.of(Items.COMPASS, Items.SHEARS);
      }
      if (axeOrShovel) {
        return sameTier(stack.getItem(), "axe", "shovel");
      }
    }
    if (level == 2 && (axeOrShovel || stack.isIn(ItemTags.PICKAXES))) {
      return sameTier(stack.getItem(), "axe", "shovel", "pickaxe");
    }
    return List.of(stack.getItem());
  }

  static Item next(ItemStack stack, int level) {
    List<Item> family = family(stack, level);
    return family.get((family.indexOf(stack.getItem()) + 1) % family.size());
  }

  static Item best(BlockState block, ItemStack tool, int level) {
    if (tool.isOf(Items.COMPASS) || block.getBlock().getHardness() <= 0) {
      return tool.getItem();
    }
    List<Item> fitting = new ArrayList<>();
    for (Item candidate : family(tool, level)) {
      ItemStack probe = candidate.getDefaultStack();
      if ((probe.isIn(ItemTags.AXES) && block.isIn(BlockTags.AXE_MINEABLE))
          || (probe.isIn(ItemTags.SHOVELS) && block.isIn(BlockTags.SHOVEL_MINEABLE))
          || (probe.isIn(ItemTags.PICKAXES) && block.isIn(BlockTags.PICKAXE_MINEABLE))) {
        fitting.add(candidate);
      }
    }
    return fitting.isEmpty() || fitting.contains(tool.getItem()) ? tool.getItem() : fitting.get(0);
  }

  static ItemStack withItem(ItemStack stack, Item item) {
    ItemStack changed = new ItemStack(item, stack.getCount());
    if (stack.getNbt() != null) {
      changed.setNbt(stack.getNbt().copy());
    }
    return changed;
  }

  private static List<Item> sameTier(Item item, String... kinds) {
    Identifier id = Registries.ITEM.getId(item);
    String tier = id.getPath().substring(0, id.getPath().indexOf('_') + 1);
    List<Item> out = new ArrayList<>(kinds.length);
    for (String kind : kinds) {
      Item tool = Registries.ITEM.get(new Identifier(id.getNamespace(), tier + kind));
      if (tool == Items.AIR) {
        return List.of(item);
      }
      out.add(tool);
    }
    return out;
  }
}
