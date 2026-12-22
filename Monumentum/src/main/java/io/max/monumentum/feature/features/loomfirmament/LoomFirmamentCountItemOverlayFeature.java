package io.max.monumentum.feature.features.loomfirmament;

import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import io.max.monumentum.util.Probe;
import io.max.monumentum.util.TextMatch;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

@FeatureInfo(id = "loom_firmament_count")
@ItemTarget(
    name = {"Worldshaper's Loom", "Firmament", "Doorway from Eternity"},
    match = TextMatch.CONTAINS,
    shulker = true)
public final class LoomFirmamentCountItemOverlayFeature extends ItemOverlayFeature {
  @Override
  protected boolean accepts(Probe item) {
    return item.has("BlockEntityTag");
  }

  @Override
  protected Label label(Probe item) {
    NbtList items = item.at("BlockEntityTag").getList("Items", NbtElement.COMPOUND_TYPE);
    int count = 0;
    for (int i = 0; i < items.size(); i++) {
      ItemStack stack = ItemStack.fromNbt(items.getCompound(i));
      if (stack.getItem() instanceof BlockItem) {
        count += stack.getCount();
      }
    }
    Text text = Text.literal(String.valueOf(count));
    return Label.count(count <= 64 ? text.copy().formatted(Formatting.RED, Formatting.BOLD) : text);
  }
}
