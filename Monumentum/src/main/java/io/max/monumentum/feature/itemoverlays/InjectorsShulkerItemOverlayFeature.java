package io.max.monumentum.feature.itemoverlays;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.ItemOverlayFeature;
import io.max.monumentum.feature.ItemTarget;
import io.max.monumentum.util.Anacosmia;
import io.max.monumentum.util.TextMatch;
import net.minecraft.nbt.NbtElement;
import net.minecraft.text.Text;

@ItemTarget(name = {"Injector", "Syringe"}, match = TextMatch.CONTAINS, shulker = true)
public final class InjectorsShulkerItemOverlayFeature extends ItemOverlayFeature {
  public InjectorsShulkerItemOverlayFeature() {
    super("injectors_overlay", () -> Monumentum.CONFIG.items.injectorsOverlay);
  }

  @Override
  protected Label label(Anacosmia item) {
    int count = item.at("BlockEntityTag").getList("Items", NbtElement.COMPOUND_TYPE).size();
    return Label.count(Text.literal(String.valueOf(count)));
  }
}
