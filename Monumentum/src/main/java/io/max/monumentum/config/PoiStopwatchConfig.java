package io.max.monumentum.config;

import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;

public final class PoiStopwatchConfig extends HudSection {
  public boolean showHint = true;
  @ValidatedInt.Restrict(min = 1, max = 32)
  public int startRange = 10;
  public boolean autoStart = false;
  @ValidatedInt.Restrict(min = 1, max = 32)
  public int autoStartRange = 5;
}
