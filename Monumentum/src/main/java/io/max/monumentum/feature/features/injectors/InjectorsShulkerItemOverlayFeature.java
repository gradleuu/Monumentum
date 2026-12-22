package io.max.monumentum.feature.features.injectors;

import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import io.max.monumentum.util.Probe;
import io.max.monumentum.util.TextMatch;
import net.minecraft.nbt.NbtElement;
import net.minecraft.text.Text;

@FeatureInfo(id = "injectors_overlay")
@ItemTarget(name = {"Injector", "Syringe"}, match = TextMatch.CONTAINS, shulker = true)
public final class InjectorsShulkerItemOverlayFeature extends ItemOverlayFeature {
  @Override
  protected Label label(Probe item) {
    int count = item.at("BlockEntityTag").getList("Items", NbtElement.COMPOUND_TYPE).size();
    return Label.count(Text.literal(String.valueOf(count)));
  }
}
