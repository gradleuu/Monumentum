package io.max.monumentum.feature.features.tablist;

import io.max.monumentum.config.FeatureOptions;

public class TablistOptions extends FeatureOptions {
  public TablistOptions() {
    enabled = false;
  }

  public int columns = 2;

  public int backgroundColor = 0x20FFFFFF;

  public boolean showShardEmojis = false;

  public boolean expandOnSneak = false;

  public int maxEntriesPerColumn = 18;

  public boolean groupedColumns = true;

  public boolean showBackdrop = true;

  public int backdropColor = 0x80000000;

  public int backdropPadding = 4;

  public int boxPadding = 5;

  public int columnGap = 8;

  public int lineHeight = 10;

  public int boxSpacing = 1;

  public boolean showPing = false;

  public boolean showGuildTag = false;

  public boolean showResetTimers = true;

  public boolean showCapIndicator = true;

  public boolean inheritServerColors = true;

  public String frameStyle = "metal";

  public boolean shardBasedFrame = true;
}
