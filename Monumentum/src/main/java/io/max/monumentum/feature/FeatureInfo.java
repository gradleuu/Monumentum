package io.max.monumentum.feature;

import io.max.monumentum.config.FeatureOptions;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface FeatureInfo {
  // the feature's name and also its id and its key in the config
  String id();

  Class<? extends FeatureOptions> options() default FeatureOptions.class;

  boolean enabledByDefault() default true;

  String[] requires() default {};

  Anchor anchor() default @Anchor;

  @Retention(RetentionPolicy.RUNTIME)
  @Target({})
  @interface Anchor {
    float x() default 0f;

    float y() default 0f;

    int offsetX() default 0;

    int offsetY() default 0;
  }
}
