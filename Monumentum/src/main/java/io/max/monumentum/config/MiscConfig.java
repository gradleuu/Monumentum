package io.max.monumentum.config;

import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;

public final class MiscConfig extends ConfigSection {
  public CrimsonContract crimsonContract = new CrimsonContract();
  public VanillaConfig vanilla = new VanillaConfig();

  public boolean firmamentAntighost = true;
  public boolean hideSpawnerEntities = false;
  public boolean infinitePotion = true;
  public boolean optiguiFix = true;
  public boolean teamRemovalFix = true;

  public static final class CrimsonContract extends ConfigSection {
    public boolean enabled = true;
    @ValidatedInt.Restrict(min = 0, max = 1000)
    public int remindAboveLevel = 30;
  }
}
