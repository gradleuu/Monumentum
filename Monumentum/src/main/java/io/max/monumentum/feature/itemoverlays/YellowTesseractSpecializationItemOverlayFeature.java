package io.max.monumentum.feature.itemoverlays;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.ItemOverlayFeature;
import io.max.monumentum.feature.ItemTarget;
import io.max.monumentum.util.Anacosmia;
import io.max.monumentum.util.Kaleidoscope;
import net.minecraft.text.Text;
import org.apache.commons.lang3.StringUtils;

@ItemTarget(material = "minecraft:yellow_stained_glass")
public final class YellowTesseractSpecializationItemOverlayFeature extends ItemOverlayFeature {
  private static final String PREFIX = "Specialization: ";

  public YellowTesseractSpecializationItemOverlayFeature() {
    super("yellow_tesseract_specialization", () -> Monumentum.CONFIG.items.tesseractSpecialization);
  }

  @Override
  protected Label label(Anacosmia item) {
    for (String line : item.lore()) {
      String specialization = StringUtils.substringAfter(line, PREFIX).trim();
      if (!specialization.isEmpty()) {
        String shortName = StringUtils.left(specialization, 3);
        return new Label(Text.literal(shortName).withColor(Kaleidoscope.HONEY_YELLOW.rgb()));
      }
    }
    return null;
  }
}
