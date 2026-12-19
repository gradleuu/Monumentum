package io.max.monumentum.feature.features.charmpower;

import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import io.max.monumentum.util.font.Glyph;
import io.max.monumentum.util.nbt.LoreHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

@FeatureInfo(id = "charm_power")
@ItemTarget
public final class CharmPowerItemOverlayFeature extends ItemOverlayFeature {
  private static final int STAR_COLOR = 0xFFFA75;

  @Override
  protected boolean accepts(ItemStack stack, NbtCompound tag) {
    return power(tag) > 0;
  }

  @Override
  protected @Nullable Label label(NbtCompound tag) {
    return cached(tag, () -> new Label(stars(power(tag)), 0, 0));
  }

  private static Text stars(int power) {
    MutableText stars = Text.empty();
    for (int i = 0; i < power; i++) {
      stars.append(Glyph.CHARM_POWER.text(STAR_COLOR));
    }
    return stars;
  }

  private static int power(NbtCompound tag) {
    if (LoreHelper.isSkinned(tag)) {
      return 0;
    }
    NbtCompound monumenta = tag.getCompound("Monumenta");
    return monumenta.contains("CharmPower", NbtElement.NUMBER_TYPE)
        ? monumenta.getInt("CharmPower")
        : 0;
  }
}
