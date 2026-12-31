package io.max.monumentum.config;

import static io.max.monumentum.config.MonumentumConfig.colour;

import io.max.monumentum.util.Kaleidoscope;
import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor;

public final class ExcavatorConfig extends ConfigSection {
  public boolean enabled = false;
  public ValidatedColor outlineColor = colour(Kaleidoscope.WHITE.argb(), true);
}
