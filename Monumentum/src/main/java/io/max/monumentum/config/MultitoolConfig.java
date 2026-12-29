package io.max.monumentum.config;

import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.util.EnumTranslatable;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;
import org.jetbrains.annotations.NotNull;

public final class MultitoolConfig extends ConfigSection {
  public boolean enabled = true;
  public MultitoolTrigger trigger = MultitoolTrigger.RIGHT_CLICK;
  public ValidatedBoolean autoSwap = new ValidatedBoolean(true);
  @ValidatedInt.Restrict(min = 0, max = 1200)
  public int revertAfterTicks = 20;

  public enum MultitoolTrigger implements EnumTranslatable {
    RIGHT_CLICK,
    SWAP_HANDS,
    DROP,
    DISABLED;

    @Override
    public @NotNull String prefix() {
      return "monumentum.config.enum.MultitoolTrigger";
    }
  }
}
