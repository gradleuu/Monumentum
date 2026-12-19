package io.max.monumentum.feature.features.loomfirmament;

import io.max.monumentum.client.item.MonumentaItemClassifier;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import io.max.monumentum.util.TextMatch;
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
    match = TextMatch.CONTAINS)
public final class LoomFirmamentCountItemOverlayFeature extends ItemOverlayFeature {
  @Override
  protected boolean accepts(ItemStack stack, NbtCompound tag) {
    return MonumentaItemClassifier.isShulkerBox(stack);
  }

  @Override
  protected Label label(NbtCompound tag) {
    if (!tag.contains("BlockEntityTag", NbtElement.COMPOUND_TYPE)) {
      return null;
    }
    return cached(tag, () -> build(tag));
  }

  private static Label build(NbtCompound tag) {
    NbtList items = tag.getCompound("BlockEntityTag").getList("Items", NbtElement.COMPOUND_TYPE);

    int count = 0;
    for (int i = 0; i < items.size(); i++) {
      ItemStack item = ItemStack.fromNbt(items.getCompound(i));
      if (item.getItem() instanceof BlockItem) {
        count += item.getCount();
      }
    }

    Text text = Text.literal(String.valueOf(count));
    if (count <= 64) {
      text = text.copy().formatted(Formatting.RED).formatted(Formatting.BOLD);
    }
    return Label.count(text);
  }
}
