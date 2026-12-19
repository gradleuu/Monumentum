package io.max.monumentum.feature.features.injectors;

import io.max.monumentum.client.item.MonumentaItemClassifier;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import io.max.monumentum.util.TextMatch;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;

@FeatureInfo(id = "injectors_overlay")
@ItemTarget(name = {"Injector", "Syringe"}, match = TextMatch.CONTAINS)
public final class InjectorsShulkerItemOverlayFeature extends ItemOverlayFeature {
  @Override
  protected boolean accepts(ItemStack stack, NbtCompound tag) {
    return MonumentaItemClassifier.isShulkerBox(stack);
  }

  @Override
  protected Label label(NbtCompound tag) {
    return cached(tag, () -> {
      NbtList items = tag.getCompound("BlockEntityTag").getList("Items", NbtElement.COMPOUND_TYPE);
      return Label.count(Text.literal(String.valueOf(items.size())));
    });
  }
}
