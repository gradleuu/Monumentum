package io.max.monumentum.feature.features;

import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import io.max.monumentum.util.TextMatch;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;

@FeatureInfo(id = "injectors_overlay")
@ItemTarget(
    name = {"Injector", "Syringe"},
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
public final class InjectorsShulkerOverlayFeature extends ItemOverlayFeature {
  @Override
  protected Label label(NbtCompound tag) {
    NbtList items = tag.getCompound("BlockEntityTag").getList("Items", NbtElement.COMPOUND_TYPE);
    Text count = Text.literal(String.valueOf(items.size()));
    return new Label(
        count, 17 - MinecraftClient.getInstance().textRenderer.getWidth(count), VANILLA_TEXT_Y);
  }
}
