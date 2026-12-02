package io.max.monumentum.feature.features;

import com.google.common.collect.MapMaker;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import io.max.monumentum.util.TextMatch;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

@FeatureInfo(id = "loom_firmament_count")
@ItemTarget(
    name = {"Worldshaper's Loom", "Firmament", "Doorway from Eternity"},
    match = TextMatch.CONTAINS,
    material = {
      "minecraft:shulker_box",
      "minecraft:white_shulker_box",
      "minecraft:orange_shulker_box",
      "minecraft:magenta_shulker_box",
      "minecraft:light_blue_shulker_box",
      "minecraft:yellow_shulker_box",
      "minecraft:lime_shulker_box",
      "minecraft:pink_shulker_box",
      "minecraft:gray_shulker_box",
      "minecraft:light_gray_shulker_box",
      "minecraft:cyan_shulker_box",
      "minecraft:purple_shulker_box",
      "minecraft:blue_shulker_box",
      "minecraft:brown_shulker_box",
      "minecraft:green_shulker_box",
      "minecraft:red_shulker_box",
      "minecraft:black_shulker_box"
    })
public final class LoomFirmamentCountFeature extends ItemOverlayFeature {
  private final Map<NbtList, Optional<Label>> cache = new MapMaker().weakKeys().makeMap();

  @Override
  protected Label label(NbtCompound tag) {
    if (!tag.contains("BlockEntityTag", NbtElement.COMPOUND_TYPE)) {
      return null;
    }

    NbtList items = tag.getCompound("BlockEntityTag").getList("Items", NbtElement.COMPOUND_TYPE);

    return cache
        .computeIfAbsent(
            items,
            key -> {
              int count = 0;
              for (int i = 0; i < key.size(); i++) {
                ItemStack item = ItemStack.fromNbt(key.getCompound(i));
                if (item.getItem() instanceof BlockItem) {
                  count += item.getCount();
                }
              }

              Text text = Text.literal(String.valueOf(count));
              if (count <= 64) {
                text = text.copy().formatted(Formatting.RED).formatted(Formatting.BOLD);
              }
              return Optional.of(
                  new Label(
                      text,
                      17 - MinecraftClient.getInstance().textRenderer.getWidth(text),
                      VANILLA_TEXT_Y));
            })
        .orElse(null);
  }
}
