package io.max.monumentum.config;

import static io.max.monumentum.config.MonumentumConfig.colour;

import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor;

public final class CompassConfig extends ConfigSection {
  public boolean enabled = true;
  public boolean showIcon = true;
  public boolean showWhenInInventory = false;
  public ValidatedColor textColor = colour(0xFFFFFFFF, false);
}
