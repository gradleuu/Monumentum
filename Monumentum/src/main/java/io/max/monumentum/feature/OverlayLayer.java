package io.max.monumentum.feature;

public enum OverlayLayer {
  BEHIND(100),
  TOP(180);

  public final int z;

  OverlayLayer(int z) {
    this.z = z;
  }
}