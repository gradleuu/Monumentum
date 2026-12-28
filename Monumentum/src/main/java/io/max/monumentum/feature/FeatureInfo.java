package io.max.monumentum.feature;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface FeatureInfo {
  // the feature's name, its identifier and its key in the config (see MonumentumConfig)
  String id();

  // mods that must be loaded for the feature to start
  String[] requires() default {};
}
