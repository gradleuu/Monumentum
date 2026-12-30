package io.max.monumentum.config;

import io.max.monumentum.Monumentum;
import java.awt.Color;
import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava;
import me.fzzyhmstrs.fzzy_config.api.RegisterType;
import me.fzzyhmstrs.fzzy_config.config.Config;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor;
import net.minecraft.util.Identifier;

public final class MonumentumConfig extends Config {
  public ValidatedColor messageColour = colour(0xFF802C62, false);

  public ItemsConfig items = new ItemsConfig();
  public EffectsHudConfig effectsHud = new EffectsHudConfig();
  public StrikeChestsConfig strikeChests = new StrikeChestsConfig();
  public PoiStopwatchConfig poiStopwatch = new PoiStopwatchConfig();
  public CompassConfig compass = new CompassConfig();
  public PlayersConfig players = new PlayersConfig();
  public TablistConfig tablist = new TablistConfig();
  public InventoryButtonsConfig inventoryButtons = new InventoryButtonsConfig();
  public RightClickPreventionConfig rightClickPrevention = new RightClickPreventionConfig();
  public ChatConfig chat = new ChatConfig();
  public VanillaConfig vanilla = new VanillaConfig();
  public MiscConfig misc = new MiscConfig();

  public MonumentumConfig() {
    super(new Identifier(Monumentum.MOD_ID, "config"), "", "", "monumentum-settings");
  }

  public static MonumentumConfig load() {
    return ConfigApiJava.registerAndLoadConfig(MonumentumConfig::new, RegisterType.CLIENT);
  }

  static ValidatedColor colour(int argb, boolean alpha) {
    return new ValidatedColor(new Color(argb, true), alpha);
  }
}
