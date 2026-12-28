package io.max.monumentum.feature.type;

import io.max.monumentum.Monumentum;
import io.max.monumentum.config.MonumentumConfig;
import io.max.monumentum.feature.Feature;
import io.max.monumentum.hud.HudPosition;
import io.max.monumentum.hud.HudWidget;

public abstract class GeneralGuiFeature extends Feature implements HudWidget {
  private volatile Runnable redrawRequest = () -> {};

  // the HUD element's section in MonumentumConfig, where its position is stored
  protected abstract MonumentumConfig.HudSection placement();

  protected abstract boolean hasSomethingToShow();

  protected final void requestRedraw() {
    redrawRequest.run();
  }

  @Override
  public final boolean isVisibleNow() {
    return isTurnedOnAndNotBroken() && hasSomethingToShow();
  }

  @Override
  public String editorLabel() {
    return id().getPath().replace('_', ' ');
  }

  @Override
  public final void setTurnedOn(boolean turnedOn) {
    placement().enabled.validateAndSet(turnedOn);
    Monumentum.CONFIG.save();
  }

  @Override
  public final HudPosition position() {
    return placement().position.get();
  }

  @Override
  public final void setPosition(HudPosition position) {
    placement().position.set(position);
  }

  @Override
  public final void setRedrawRequest(Runnable redrawRequest) {
    this.redrawRequest = redrawRequest;
  }
}
