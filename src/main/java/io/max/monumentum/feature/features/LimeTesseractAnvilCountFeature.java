package io.max.monumentum.feature.features;

import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import io.max.monumentum.util.TextMatch;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;

@FeatureInfo(id = "lime_tesseract_anvil_count")
@ItemTarget(
    name = "Tesseract of Knowledge",
    match = TextMatch.CONTAINS,
    material = "minecraft:lime_stained_glass")
public final class LimeTesseractAnvilCountFeature extends ItemOverlayFeature {
  private static final String PREFIX = "Stored anvils: ";
  private final Map<String, Label> cache = new HashMap<>();

  @Override
  protected Label label(NbtCompound tag) {
    NbtList lore = tag.getCompound("display").getList("Lore", NbtElement.STRING_TYPE);
    if (lore.isEmpty()) {
      return null;
    }
    return cache.computeIfAbsent(
        lore.getString(lore.size() - 1),
        line -> {
          String text = Text.Serialization.fromJson(line).getString();
          if (!text.startsWith(PREFIX)) {
            return null;
          }
          Text count = Text.literal(text.substring(PREFIX.length()));
          return new Label(
              count,
              17 - MinecraftClient.getInstance().textRenderer.getWidth(count),
              VANILLA_TEXT_Y);
        });
  }
}
