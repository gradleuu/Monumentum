package io.max.monumentum.config;

import io.max.monumentum.hud.HudBackground;
import java.util.List;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;

public final class EffectsHudConfig extends HudSection {
  public boolean combine = true;
  /** One per line: {@code effect name | ADDITIVE, MULTIPLICATIVE or INVERSE_MULTIPLICATIVE}. */
  public List<String> combineModes =
      List.of("Knockback Resistance | ADDITIVE", "Ability Cooldowns | INVERSE_MULTIPLICATIVE");

  public boolean showStackCount = true;
  public boolean showVanillaEffects = false;
  public boolean hideHiddenVanillaEffects = true;
  public boolean alignRight = false;
  public HudBackground background = HudBackground.TRANSLUCENT;
  @ValidatedInt.Restrict(min = 0, max = 1000)
  public int maxWidth = 200;
}
