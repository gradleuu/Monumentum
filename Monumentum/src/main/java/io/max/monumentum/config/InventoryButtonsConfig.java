package io.max.monumentum.config;

import java.util.List;
import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.util.EnumTranslatable;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;
import org.jetbrains.annotations.NotNull;

public final class InventoryButtonsConfig extends ConfigSection {
  public boolean enabled = true;
  /** One per line: {@code label | command | icon | closeInventory}. Icon and close are optional. */
  public List<String> buttons =
      List.of(
          "Charms | /vc | minecraft:nether_star",
          "Zenith Charms | /vzc | minecraft:sculk_catalyst",
          "Dailies | /dailies | minecraft:clock",
          "Dungeons | /dungeons | minecraft:spawner",
          "Statistics | /ps | minecraft:shield");

  public InventorySide side = InventorySide.ABOVE;
  @ValidatedInt.Restrict(min = 4, max = 256)
  public int buttonWidth = 20;
  @ValidatedInt.Restrict(min = 4, max = 256)
  public int buttonHeight = 16;
  @ValidatedInt.Restrict(min = 0, max = 64)
  public int gap = 2;
  @ValidatedInt.Restrict(min = 0, max = 64)
  public int perLine = 0;
  @ValidatedInt.Restrict(min = -256, max = 256)
  public int offsetX = 0;
  @ValidatedInt.Restrict(min = -256, max = 256)
  public int offsetY = 0;

  public enum InventorySide implements EnumTranslatable {
    ABOVE,
    BELOW,
    LEFT,
    RIGHT;

    @Override
    public @NotNull String prefix() {
      return "monumentum.config.enum.InventorySide";
    }
  }
}
