package io.max.monumentum.config;

import me.fzzyhmstrs.fzzy_config.config.ConfigSection;

public final class InventoriesConfig extends ConfigSection {
  public InventoryButtonsConfig inventoryButtons = new InventoryButtonsConfig();
  public RightClickPreventionConfig rightClickPrevention = new RightClickPreventionConfig();

  public boolean enderChestSearch = false;
}
