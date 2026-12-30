package io.max.monumentum.config;

import static io.max.monumentum.config.MonumentumConfig.colour;

import io.max.monumentum.util.Kaleidoscope;
import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor;

public final class CompassConfig extends ConfigSection {
  public boolean enabled = true;
  public boolean showIcon = true;
  public boolean showWhenInInventory = false;
  public ValidatedColor textColor = colour(Kaleidoscope.WHITE.argb(), false);
}
