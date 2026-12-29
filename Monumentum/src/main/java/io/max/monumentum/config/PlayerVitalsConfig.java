package io.max.monumentum.config;

import java.util.List;
import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedDouble;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;

public final class PlayerVitalsConfig extends ConfigSection {
  public boolean enabled = false;
  @ValidatedDouble.Restrict(min = 0, max = 1024)
  public double range = 64;
  @ValidatedInt.Restrict(min = 1, max = 100)
  public int maxPlayers = 15;
  @ValidatedFloat.Restrict(min = 0, max = 2048)
  public float maxHealthCutoff = 200f;
  public boolean onlyForClasses = false;
  public List<String> classes = List.of("Cleric", "Dawnbringer");
  @ValidatedFloat.Restrict(min = 0, max = 2)
  public float anchorHeight = 1 / 1.5f;
  @ValidatedInt.Restrict(min = 1, max = 64)
  public int faceSize = 8;
}
