package io.max.monumentum.config;

import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;

public abstract class HudSection extends ConfigSection {
  public ValidatedBoolean enabled = new ValidatedBoolean(true);
}
