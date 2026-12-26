package io.max.monumentum.feature.type;

import io.max.monumentum.feature.Feature;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import org.jetbrains.annotations.Nullable;

public abstract class TablistFeature extends Feature {
  private static TablistFeature active;

  protected abstract void render(DrawContext context, int scaledWidth, int scaledHeight);

  public static void use(TablistFeature feature) {
    active = feature;
  }

  public static boolean dispatch(
      DrawContext context,
      int scaledWidth,
      int scaledHeight,
      @Nullable Scoreboard scoreboard,
      @Nullable ScoreboardObjective objective) {
    TablistFeature feature = active;
    if (feature == null || !feature.isTurnedOnAndNotBroken()) {
      return false;
    }
    feature.runOrDisableFeature("render", () -> feature.render(context, scaledWidth, scaledHeight));
    return true;
  }
}
