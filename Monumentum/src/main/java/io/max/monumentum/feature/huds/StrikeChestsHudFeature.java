package io.max.monumentum.feature.huds;

import io.max.monumentum.Monumentum;
import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.api.strike.StrikeChests;
import io.max.monumentum.feature.OneLineHudFeature;
import io.max.monumentum.hud.HudBackground;
import io.max.monumentum.util.font.Glyph;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class StrikeChestsHudFeature extends OneLineHudFeature {
  public StrikeChestsHudFeature() {
    super(
        "strike_chests",
        () -> Monumentum.CONFIG.strikeChests,
        Monumentum.HUD_POSITIONS.strikeChests);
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
