package io.max.monumentum.feature.type;

import io.max.monumentum.Monumentum;
import io.max.monumentum.config.HudFeatureOptions;
import io.max.monumentum.feature.Feature;
import io.max.monumentum.hud.HudPosition;
import io.max.monumentum.hud.HudWidget;

public abstract class GeneralGuiFeature extends Feature implements HudWidget {
  private volatile Runnable redrawRequest = () -> {};

  protected abstract boolean hasSomethingToShow();

  protected abstract void listenForChanges();

  protected final void requestRedraw() {
    redrawRequest.run();
  }

  @Override
  protected final void hook() {
    hud().addWidget(this);
    listenForChanges();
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
  public final HudPosition position() {
    HudFeatureOptions o = options();
    return new HudPosition(o.anchorX, o.anchorY, o.offsetX, o.offsetY);
  }

  @Override
  public final void setPosition(HudPosition position) {
    Monumentum.CONFIG.edit(
        () -> {
          HudFeatureOptions o = options();
          o.anchorX = position.anchorX();
          o.anchorY = position.anchorY();
          o.offsetX = position.offsetX();
          o.offsetY = position.offsetY();
        });
  }

  @Override
  public final void setRedrawRequest(Runnable redrawRequest) {
    this.redrawRequest = redrawRequest;
  }
}