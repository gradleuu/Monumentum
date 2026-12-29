package io.max.monumentum.feature.itemoverlays;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.ItemOverlayFeature;
import io.max.monumentum.feature.ItemTarget;
import io.max.monumentum.util.Anacosmia;
import io.max.monumentum.util.TextMatch;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

@ItemTarget(
    name = {"Worldshaper's Loom", "Firmament", "Doorway from Eternity"},
    match = TextMatch.CONTAINS,
    shulker = true)
public final class LoomFirmamentCountItemOverlayFeature extends ItemOverlayFeature {
  public LoomFirmamentCountItemOverlayFeature() {
    super("loom_firmament_count", () -> Monumentum.CONFIG.items.loomFirmamentCount);
  }

  @Override
  protected boolean accepts(Anacosmia item) {
    return item.has("BlockEntityTag");
  }

  @Override
  protected Label label(Anacosmia item) {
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
