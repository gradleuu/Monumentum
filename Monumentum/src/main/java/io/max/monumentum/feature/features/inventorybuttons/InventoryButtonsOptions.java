package io.max.monumentum.feature.features.inventorybuttons;

import io.max.monumentum.config.FeatureOptions;
import java.util.ArrayList;
import java.util.List;

public class InventoryButtonsOptions extends FeatureOptions {
  public enum Side {
    ABOVE,
    BELOW,
    LEFT,
    RIGHT
  }

  public static class Entry {
    public String label = "";
    public String command = "";
    public String icon = "";
    public boolean closeInventory = false;

    public Entry() {}

    public Entry(String label, String command, String icon) {
      this.label = label;
      this.command = command;
      this.icon = icon;
    }
  }

  public Side side = Side.ABOVE;
  public int buttonWidth = 20;
  public int buttonHeight = 16;
  public int gap = 2;
  public int perLine = 0;
  public int offsetX = 0;
  public int offsetY = 0;
  public List<Entry> buttons =
      new ArrayList<>(
          List.of(
              new Entry("Charms", "/vc", "minecraft:nether_star"),
              new Entry("Zenith Charms", "/vzc", "minecraft:sculk_catalyst"),
              new Entry("Dailies", "/dailies", "minecraft:clock"),
              new Entry("Dungeons", "/dungeons", "minecraft:spawner"),
              new Entry("Statistics", "/ps", "minecraft:shield")));
}
