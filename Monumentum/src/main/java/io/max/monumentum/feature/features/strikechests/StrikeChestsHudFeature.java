package io.max.monumentum.feature.features.strikechests;

import io.max.monumentum.Monumentum;
import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.api.strike.StrikeChests;
import io.max.monumentum.config.MonumentumConfig;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.OneLineTextGuiFeature;
import io.max.monumentum.hud.HudBackground;
import io.max.monumentum.util.font.Glyph;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

@FeatureInfo(id = "strike_chests")
public final class StrikeChestsHudFeature extends OneLineTextGuiFeature {
  @Override
  protected MonumentumConfig.HudSection placement() {
    return Monumentum.CONFIG.strikeChests;
  }

  @Override
  protected Text textToShow() {
    StrikeChests chests = MonumentumApi.strikes().chests();
    if (!chests.isKnown()) {
      return null;
    }
    String opened = chests.count().isPresent() ? String.valueOf(chests.count().getAsInt()) : "??";
    return Glyph.CHEST
        .get()
        .append(Text.literal(" " + opened + "/" + chests.limit()).formatted(Formatting.WHITE));
  }

  @Override
  protected HudBackground background() {
    return HudBackground.TRANSLUCENT;
  }
}
