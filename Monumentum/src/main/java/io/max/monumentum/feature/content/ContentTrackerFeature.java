package io.max.monumentum.feature.content;

import io.max.monumentum.Monumentum;
import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.api.shard.Shard;
import io.max.monumentum.api.shard.ShardContext;
import io.max.monumentum.api.shard.ShardType;
import io.max.monumentum.api.strike.StrikeChests;
import io.max.monumentum.feature.Hooks;
import io.max.monumentum.feature.HudFeature;
import io.max.monumentum.feature.content.ContentRun.Place;
import io.max.monumentum.hud.HudBackground;
import io.max.monumentum.util.TablistMosaic;
import io.max.monumentum.util.font.Glyph;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.block.BlockState;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

public final class ContentTrackerFeature extends HudFeature {
  private static final String CHAT_ARROW = "»";
  private static final Pattern CHEST_TOTAL =
      Pattern.compile("(\\d+) total chests? added to lootroom", Pattern.CASE_INSENSITIVE);
  private static final Pattern CHESTS_AT_EXIT =
      Pattern.compile("^(\\d+)/(\\d+) chests? obtained in room", Pattern.CASE_INSENSITIVE);

  private final Remnants remnants = new Remnants();

  private @Nullable ContentRun lastRun;

  public ContentTrackerFeature() {
    super(
        "content_tracker",
        () -> Monumentum.CONFIG.contentTracker,
        Monumentum.HUD_POSITIONS.contentTracker);
    on(Hooks.GAME_MESSAGE, this::messageReceived);
    on(Hooks.ACTION_BAR, this::messageReceived);
    on(Hooks.CHEST_LOOTED, this::chestLooted);
    on(Hooks.TITLE_SHOWN, remnants::titleShown);
    on(Hooks.WORLD_CHANGED, remnants::worldChanged);
  }

  @Override
  protected List<Text> linesToShow(ClientPlayerEntity player) {
    ContentRun run = currentRun();
    if (run == null) {
      return List.of();
    }
    Shard content = contentHere(MonumentumApi.shards().context());
    List<Text> lines = new ArrayList<>();
    if (Monumentum.CONFIG.contentTracker.chests) {
      Text chests = chestLine(content, run);
      if (chests != null) {
        lines.add(chests);
      }
    }
    for (Counter counter : run.counters()) {
      lines.add(counter.line(run.values()));
    }
    lines.replaceAll(line -> Text.literal(" ").append(line));
    if (!lines.isEmpty()) {
      lines.add(0, TablistMosaic.shardEmoji(content).append(white(" " + content.displayName())));
    }
    return lines;
  }

  @Override
  protected HudBackground background() {
    return HudBackground.TRANSLUCENT;
  }

  private @Nullable ContentRun currentRun() {
    ShardContext context = MonumentumApi.shards().context();
    Shard content = contentHere(context);
    if (!context.isComplete() || !hasProgress(content)) {
      return null;
    }
    Place here = Place.of(content, context);
    if (lastRun == null || !lastRun.place().equals(here)) {
      lastRun = new ContentRun(here);
    }
    if (remnants.current() != null) {
      lastRun.serverChests(MonumentumApi.strikes().chests());
    }
    return lastRun;
  }

  private Shard contentHere(ShardContext context) {
    Shard remnant = remnants.current();
    if (remnant != null) {
      return remnant;
    }
    return context.content().isUnknown() ? context.shard() : context.content();
  }

  private boolean hasProgress(Shard content) {
    return remnants.current() != null
        || content.type() == ShardType.STRIKE
        || content.maxChests().isPresent()
        || !Contents.of(content.id()).isEmpty();
  }

  private @Nullable Text chestLine(Shard content, ContentRun run) {
    OptionalInt looted = OptionalInt.of(run.chests());
    OptionalInt max = run.maxChests().isPresent() ? run.maxChests() : content.maxChests();
    if (content.type() == ShardType.STRIKE) {
      StrikeChests strike = MonumentumApi.strikes().chests();
      if (strike.isKnown()) {
        max = OptionalInt.of(strike.limit());
      } else if (!run.isCountedByServer()) {
        return null;
      }
      if (strike.count().isPresent() || !run.isCountedByServer()) {
        looted = strike.count();
      }
    }
    if (max.isEmpty()) {
      return remnants.current() == null
          ? null
          : Counter.line(Glyph.CHEST, null, String.valueOf(run.chests()), false);
    }
    String shown = looted.isPresent() ? String.valueOf(looted.getAsInt()) : "??";
    boolean done = looted.isPresent() && looted.getAsInt() >= max.getAsInt();
    return Counter.line(Glyph.CHEST, null, shown + "/" + max.getAsInt(), done);
  }

  private void messageReceived(Text text) {
    String message = TablistMosaic.stripLegacy(text.getString()).trim();
    ContentRun run = currentRun();
    if (run == null || message.contains(CHAT_ARROW)) {
      return;
    }
    Matcher chestTotal = CHEST_TOTAL.matcher(message);
    if (chestTotal.find()) {
      run.setChestsFromServer(Integer.parseInt(chestTotal.group(1)));
    }
    Matcher chestsAtExit = CHESTS_AT_EXIT.matcher(message);
    if (chestsAtExit.find()) {
      run.setChestsFromServer(Integer.parseInt(chestsAtExit.group(1)));
      run.setMaxChests(Integer.parseInt(chestsAtExit.group(2)));
    }
    for (Counter counter : run.counters()) {
      counter.hear(message, run.values());
    }
  }

  private void chestLooted(BlockPos pos, BlockState chest) {
    ContentRun run = currentRun();
    if (run != null) {
      run.chestLooted(pos, chest);
    }
  }

  private static Text white(String text) {
    return Text.literal(text).formatted(Formatting.WHITE);
  }
}
