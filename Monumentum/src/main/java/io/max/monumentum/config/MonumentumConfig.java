package io.max.monumentum.config;

import io.max.monumentum.Monumentum;
import io.max.monumentum.hud.HudBackground;
import io.max.monumentum.hud.HudPosition;
import java.awt.Color;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BooleanSupplier;
import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava;
import me.fzzyhmstrs.fzzy_config.api.RegisterType;
import me.fzzyhmstrs.fzzy_config.config.Config;
import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.util.AllowableStrings;
import me.fzzyhmstrs.fzzy_config.util.EnumTranslatable;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedDouble;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;
import net.minecraft.util.Identifier;

public final class MonumentumConfig extends Config {
  public ValidatedColor messageColour = colour(0xFF802C62, false);

  public Items items = new Items();
  public Chat chat = new Chat();
  public Hiding hiding = new Hiding();
  public Misc misc = new Misc();

  public EffectsHud effectsHud = new EffectsHud();
  public MultiLoadHud multiLoadHud = new MultiLoadHud();
  public StrikeChests strikeChests = new StrikeChests();
  public InventoryButtons inventoryButtons = new InventoryButtons();
  public Compass compass = new Compass();
  public PlayerVitals playerVitals = new PlayerVitals();
  public CrimsonContract crimsonContract = new CrimsonContract();
  public Multitool multitool = new Multitool();
  public Tablist tablist = new Tablist();

  public MonumentumConfig() {
    super(new Identifier(Monumentum.MOD_ID, "config"), "", "", "monumentum-settings");
  }

  public static MonumentumConfig load() {
    return ConfigApiJava.registerAndLoadConfig(MonumentumConfig::new, RegisterType.CLIENT);
  }

  public BooleanSupplier toggleOf(String featureId) {
    return switch (featureId) {
      case "rarity_background" -> () -> items.rarityBackground;
      case "lime_tesseract_anvil_count" -> () -> items.limeTesseractAnvilCount;
      case "injectors_overlay" -> () -> items.injectorsOverlay;
      case "lootbox_item_overlay" -> () -> items.lootboxItemOverlay;
      case "loom_firmament_count" -> () -> items.loomFirmamentCount;
      case "gui_placeholder_count_item_overlay" -> () -> items.placeholderCountItemOverlay;
      case "treasure_tree" -> () -> items.treasureTree;
      case "charm_power" -> () -> items.charmPower;
      case "celestial_gem_used_overlay" -> () -> items.celestialGemUsedOverlay;
      case "cz_ascension_overlay" -> () -> items.czAscensionOverlay;
      case "spawn_egg_overlay" -> () -> items.spawnEggOverlay;
      case "chat_enhancer" -> () -> chat.enhancer;
      case "channel_shortcuts" -> () -> chat.channelShortcuts;
      case "hide_action_bar" -> () -> hiding.actionBar;
      case "hide_held_item_tooltip" -> () -> hiding.heldItemTooltip;
      case "firmament_placement" -> () -> misc.firmamentPlacement;
      case "infinite_potion_display" -> () -> misc.infinitePotion;
      case "optigui_monumenta_fix" -> () -> misc.optiguiMonumentaFix;
      case "effects_hud" -> () -> effectsHud.enabled.get();
      case "multi_load_hud" -> () -> multiLoadHud.enabled.get();
      case "strike_chests" -> () -> strikeChests.enabled.get();
      case "inventory_buttons" -> () -> inventoryButtons.enabled;
      case "compass_waypoint" -> () -> compass.enabled;
      case "player_vitals" -> () -> playerVitals.enabled;
      case "crimson_contract_switch_reminder" -> () -> crimsonContract.enabled;
      case "multitool_prediction" -> () -> multitool.enabled;
      case "monumentum_tablist" -> () -> tablist.enabled;
      default ->
          throw new IllegalArgumentException("no toggle for " + featureId + " in MonumentumConfig");
    };
  }

  private static ValidatedColor colour(int argb, boolean alpha) {
    return new ValidatedColor(new Color(argb, true), alpha);
  }

  public static final class Items extends ConfigSection {
    public boolean rarityBackground = true;
    public boolean injectorsOverlay = true;
    public boolean lootboxItemOverlay = true;
    public boolean treasureTree = true;
    public boolean charmPower = true;
    public boolean celestialGemUsedOverlay = true;
    public boolean czAscensionOverlay = true;
    public boolean spawnEggOverlay = true;
    public boolean limeTesseractAnvilCount = true;
    public boolean loomFirmamentCount = true;
    public boolean placeholderCountItemOverlay = true;
  }

  public static final class Chat extends ConfigSection {
    public boolean enhancer = true;
    public boolean channelShortcuts = true;
  }

  public static final class Hiding extends ConfigSection {
    public boolean actionBar = false;
    public boolean heldItemTooltip = false;
  }

  public static final class Misc extends ConfigSection {
    public boolean firmamentPlacement = true;
    public boolean infinitePotion = true;
    public boolean optiguiMonumentaFix = true;
  }

  public abstract static class HudSection extends ConfigSection {
    public ValidatedBoolean enabled = new ValidatedBoolean(true);
    public Placement position;

    protected HudSection(float anchorX, float anchorY, int offsetX, int offsetY) {
      position = new Placement(anchorX, anchorY, offsetX, offsetY);
    }
  }

  public static final class Placement extends ConfigSection {
    public ValidatedFloat anchorX;
    public ValidatedFloat anchorY;
    public ValidatedInt offsetX;
    public ValidatedInt offsetY;

    private Placement(float anchorX, float anchorY, int offsetX, int offsetY) {
      this.anchorX = new ValidatedFloat(anchorX, 1f, 0f);
      this.anchorY = new ValidatedFloat(anchorY, 1f, 0f);
      this.offsetX = new ValidatedInt(offsetX, 1000, -1000);
      this.offsetY = new ValidatedInt(offsetY, 1000, -1000);
    }

    public HudPosition get() {
      return new HudPosition(anchorX.get(), anchorY.get(), offsetX.get(), offsetY.get());
    }

    public void set(HudPosition position) {
      anchorX.validateAndSet(position.anchorX());
      anchorY.validateAndSet(position.anchorY());
      offsetX.validateAndSet(position.offsetX());
      offsetY.validateAndSet(position.offsetY());
    }
  }

  public static final class EffectsHud extends HudSection {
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

    private EffectsHud() {
      super(0f, 0.45f, 2, 0);
    }

    /** The parsed {@link #combineModes} lines. Malformed lines are skipped. */
    public Map<String, CombineMode> combineModeMap() {
      Map<String, CombineMode> modes = new LinkedHashMap<>();
      for (String line : combineModes) {
        String[] parts = line.split("\\|");
        if (parts.length != 2) {
          continue;
        }
        try {
          modes.put(
              parts[0].trim(), CombineMode.valueOf(parts[1].trim().toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException ignored) {
          // not a mode name, skip the line
        }
      }
      return modes;
    }
  }

  public static final class MultiLoadHud extends HudSection {
    public boolean showLoaded = true;

    private MultiLoadHud() {
      super(0.5f, 0.05f, 0, 0);
    }
  }

  public static final class StrikeChests extends HudSection {
    private StrikeChests() {
      super(0.5f, 0.05f, 0, 18);
    }
  }

  public static final class InventoryButtons extends ConfigSection {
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
  }

  public static final class Compass extends ConfigSection {
    public boolean enabled = true;
    public boolean showIcon = true;
    public boolean showWhenInInventory = false;
    public ValidatedColor textColor = colour(0xFFFFFFFF, false);
  }

  public static final class PlayerVitals extends ConfigSection {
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

  public static final class CrimsonContract extends ConfigSection {
    public boolean enabled = true;
    @ValidatedInt.Restrict(min = 0, max = 1000)
    public int levelCapAfterWhichPlayerGetsReminded = 30;
  }

  public static final class Multitool extends ConfigSection {
    public boolean enabled = true;
    public MultitoolTrigger trigger = MultitoolTrigger.RIGHT_CLICK;
    public ValidatedBoolean autoSwap = new ValidatedBoolean(true);
    @ValidatedInt.Restrict(min = 0, max = 1200)
    public int revertAfterTicks = 20;
  }

  public static final class Tablist extends ConfigSection {
    private static final List<String> FRAMES =
        List.of(
            "none", "blue", "brown", "build", "corridors", "cyan", "depths", "forum", "gallery",
            "gray", "guildplots", "hexfall", "indigo", "isles", "labs", "lightblue", "lightgray",
            "lime", "magenta", "orange", "pink", "playerplots", "plots", "purgatory", "purple",
            "reverie", "ring", "rush", "shiftingcity", "skt", "teal", "tutorial", "valley",
            "white", "willows", "yellow", "zenith");

    public boolean enabled = false;

    @ValidatedInt.Restrict(min = 1, max = 8)
    public int columns = 2;
    @ValidatedInt.Restrict(min = 1, max = 100)
    public int maxEntriesPerColumn = 18;
    public boolean groupedColumns = true;
    @ValidatedInt.Restrict(min = 0, max = 64)
    public int columnGap = 8;
    @ValidatedInt.Restrict(min = 1, max = 64)
    public int lineHeight = 10;
    @ValidatedInt.Restrict(min = 0, max = 64)
    public int boxSpacing = 1;
    @ValidatedInt.Restrict(min = 0, max = 64)
    public int boxPadding = 5;

    public ValidatedColor backgroundColor = colour(0x20FFFFFF, true);
    public boolean inheritServerColors = true;
    public boolean showBackdrop = true;
    public ValidatedColor backdropColor = colour(0x80000000, true);
    @ValidatedInt.Restrict(min = 0, max = 64)
    public int backdropPadding = 4;

    public boolean showShardEmojis = false;
    public boolean showGuildTag = false;
    public boolean showResetTimers = true;

    /** Name of a frame sprite under tablist/frame, or "none". */
    public ValidatedString frameStyle =
        new ValidatedString("metal", new AllowableStrings(name -> true, () -> FRAMES));

    public boolean shardBasedFrame = true;
  }

  public enum MultitoolTrigger implements EnumTranslatable {
    RIGHT_CLICK,
    SWAP_HANDS,
    DROP,
    DISABLED;

    @Override
    public String prefix() {
      return "monumentum.config.enum.MultitoolTrigger";
    }
  }

  public enum InventorySide implements EnumTranslatable {
    ABOVE,
    BELOW,
    LEFT,
    RIGHT;

    @Override
    public String prefix() {
      return "monumentum.config.enum.InventorySide";
    }
  }

  public enum CombineMode {
    // a + b
    ADDITIVE,
    // (1 + a)(1 + b) - 1
    MULTIPLICATIVE,
    // 1 - (1 - a)(1 - b)
    INVERSE_MULTIPLICATIVE
  }
}
