package io.max.monumentum.hud;

import net.minecraft.client.gui.DrawContext;

public enum HudBackground {
  NONE {
    @Override
    public void draw(DrawContext context, int left, int top, int width, int height) {}
  },
  TRANSLUCENT {
    @Override
    public void draw(DrawContext context, int left, int top, int width, int height) {
      context.fillGradient(left, top, left + width, top + height, 0xC0_10_10_10, 0xD0_10_10_10);
    }
  };

  public abstract void draw(DrawContext context, int left, int top, int width, int height);
}
