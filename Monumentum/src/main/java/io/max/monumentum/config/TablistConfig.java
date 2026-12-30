package io.max.monumentum.config;

import static io.max.monumentum.config.MonumentumConfig.colour;

import io.max.monumentum.util.Kaleidoscope;
import java.util.List;
import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.util.AllowableStrings;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;

public final class TablistConfig extends ConfigSection {
  private static final List<String> FRAMES =
      List.of(
          "none", "blue", "brown", "build", "corridors", "cyan", "depths", "forum", "gallery",
          "gray", "guildplots", "hexfall", "indigo", "isles", "labs", "lightblue", "lightgray",
          "lime", "magenta", "orange", "pink", "playerplots", "plots", "purgatory", "purple",
          "reverie", "ring", "rush", "shiftingcity", "skt", "teal", "tutorial", "valley",
          "white", "willows", "yellow", "zenith");

  public boolean enabled = false;

  @ValidatedInt.Restrict(min = 1, max = 8)
  public int columns = 2;
  @ValidatedInt.Restrict(min = 1, max = 100)
  public int maxEntriesPerColumn = 18;
  public boolean groupedColumns = true;
  @ValidatedInt.Restrict(min = 0, max = 64)
  public int columnGap = 8;
  @ValidatedInt.Restrict(min = 1, max = 64)
  public int lineHeight = 10;
  @ValidatedInt.Restrict(min = 0, max = 64)
  public int boxSpacing = 1;
  @ValidatedInt.Restrict(min = 0, max = 64)
  public int boxPadding = 5;

  public ValidatedColor backgroundColor = colour(Kaleidoscope.WHITE.argb(0x20), true);
  public boolean inheritServerColors = true;
  public boolean showBackdrop = true;
  public ValidatedColor backdropColor = colour(Kaleidoscope.BLACK.argb(0x80), true);
  @ValidatedInt.Restrict(min = 0, max = 64)
  public int backdropPadding = 4;

  public boolean showShardEmojis = false;
  public boolean showGuildTag = false;
  public boolean showResetTimers = true;

  /** Name of a frame sprite under tablist/frame, or "none". */
  public ValidatedString frameStyle =
      new ValidatedString("none", new AllowableStrings(name -> true, () -> FRAMES));

  public boolean shardBasedFrame = true;
}
