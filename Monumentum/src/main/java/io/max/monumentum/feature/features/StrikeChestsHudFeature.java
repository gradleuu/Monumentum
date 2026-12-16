package io.max.monumentum.feature.features;

import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.api.strike.StrikeChests;
import io.max.monumentum.api.strike.event.StrikeChestsChangeCallback;
import io.max.monumentum.config.options.StrikeChestsOptions;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.OneLineTextGuiFeature;
import io.max.monumentum.hud.HudBackground;
import io.max.monumentum.util.font.Glyph;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

@FeatureInfo(id = "strike_chests", options = StrikeChestsOptions.class)
public final class StrikeChestsHudFeature extends OneLineTextGuiFeature {
  @Override
  protected void listenForChanges() {
    StrikeChestsChangeCallback.EVENT.register((before, after) -> requestRedraw());
  }

  @Override
  protected boolean hasSomethingToShow() {
    return MonumentumApi.strikes().chests().isKnown();
  }

  @Override
  protected Text textToShow() {
    StrikeChests chests = MonumentumApi.strikes().chests();
    String openedCount =
        chests.count().isPresent() ? String.valueOf(chests.count().getAsInt()) : "??";

    return Glyph.CHEST
        .get()
        .append(Text.literal(" " + openedCount + "/" + chests.limit()).formatted(Formatting.WHITE));
  }

  @Override
  protected HudBackground background() {
    return HudBackground.TRANSLUCENT;
  }
}
