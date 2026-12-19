package io.max.monumentum.feature.features.vitals;

import io.max.monumentum.config.FeatureOptions;
import java.util.List;

public class PlayerVitalsOptions extends FeatureOptions {
  public double range = 64;
  public float maxHealthCutoff = 200;
  public float anchorHeight = 1 / 1.5f;
  public int faceSize = 8;
  public boolean onlyForClasses = false;
  public List<String> classes = List.of("Cleric", "Dawnbringer");

  public PlayerVitalsOptions() {
    enabled = false;
  }
}
