package io.max.monumentum.config;

import me.fzzyhmstrs.fzzy_config.config.ConfigSection;

public final class PlayersConfig extends ConfigSection {
  public boolean middleClick = true;
  public PlayerVitalsConfig vitals = new PlayerVitalsConfig();
}
