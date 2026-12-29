package io.max.monumentum.feature.huds;

import io.max.monumentum.Monumentum;
import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.api.shard.Shard;
import io.max.monumentum.api.strike.StrikeChests;
import io.max.monumentum.feature.HudFeature;
import io.max.monumentum.hud.HudBackground;
import io.max.monumentum.util.TablistMosaic;
import io.max.monumentum.util.font.Glyph;
import java.util.List;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class StrikeChestsHudFeature extends HudFeature {
  public StrikeChestsHudFeature() {
    super(
        "strike_chests",
        () -> Monumentum.CONFIG.strikeChests,
        Monumentum.HUD_POSITIONS.strikeChests);
  }

  @Override
  protected List<Text> linesToShow(ClientPlayerEntity player) {
    StrikeChests chests = MonumentumApi.strikes().chests();
    if (!chests.isKnown()) {
      return List.of();
    }
    Shard strike = MonumentumApi.shards().context().content();
    String opened = chests.count().isPresent() ? String.valueOf(chests.count().getAsInt()) : "??";
    return List.of(
        TablistMosaic.shardEmoji(strike)
            .append(Text.literal(" " + strike.displayName()).formatted(Formatting.WHITE)),
        Glyph.CHEST
            .get()
            .append(Text.literal(" " + opened + "/" + chests.limit()).formatted(Formatting.WHITE)));
  }

  @Override
  protected HudBackground background() {
    return HudBackground.TRANSLUCENT;
  }
}
