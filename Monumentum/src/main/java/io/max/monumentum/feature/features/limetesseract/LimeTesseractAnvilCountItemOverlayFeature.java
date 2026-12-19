package io.max.monumentum.feature.features.limetesseract;

import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import io.max.monumentum.util.TextMatch;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;

@FeatureInfo(id = "lime_tesseract_anvil_count")
@ItemTarget(
    name = "Tesseract of Knowledge",
    match = TextMatch.CONTAINS,
    material = "minecraft:lime_stained_glass")
public final class LimeTesseractAnvilCountItemOverlayFeature extends ItemOverlayFeature {
  private static final String PREFIX = "Stored anvils: ";

  @Override
  protected Label label(NbtCompound tag) {
    return cached(tag, () -> build(tag));
  }

  private static Label build(NbtCompound tag) {
    NbtList lore = tag.getCompound("display").getList("Lore", NbtElement.STRING_TYPE);
    if (lore.isEmpty()) {
      return null;
    }
    String text = Text.Serialization.fromJson(lore.getString(lore.size() - 1)).getString();
    return text.startsWith(PREFIX)
        ? Label.count(Text.literal(text.substring(PREFIX.length())))
        : null;
  }
}
