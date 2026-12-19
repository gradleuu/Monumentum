package io.max.monumentum.feature.features.treasurescore;

import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import java.util.Locale;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;

@FeatureInfo(id = "treasure_tree")
@ItemTarget
public final class TreasureTreeItemOverlayFeature extends ItemOverlayFeature {
  private final Label label =
      new Label(Text.literal("✦").styled(style -> style.withColor(0xFFD700)), 0, 0);

  @Override
  protected boolean accepts(ItemStack stack, NbtCompound tag) {
    return cached(tag, () -> mentionsBonus(tag));
  }

  private static boolean mentionsBonus(NbtCompound tag) {
    NbtList lore = tag.getCompound("display").getList("Lore", NbtElement.STRING_TYPE);
    if (lore.isEmpty()) {
      return false;
    }

    StringBuilder text = new StringBuilder();
    for (int i = 0; i < lore.size(); i++) {
      text.append(Text.Serialization.fromJson(lore.getString(i)).getString()).append(' ');
    }

    String normalized = text.toString().toLowerCase(Locale.ROOT);
    return normalized.contains("treasure score") && normalized.contains("increase");
  }

  @Override
  protected Label label(NbtCompound tag) {
    return label;
  }
}
