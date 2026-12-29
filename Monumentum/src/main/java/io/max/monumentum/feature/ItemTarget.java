package io.max.monumentum.feature;

import io.max.monumentum.util.TextMatch;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ItemTarget {
  // item names, any match counts; empty = any
  String[] name() default {};

  TextMatch match() default TextMatch.EXACT;

  // item registry ids; empty = any
  String[] material() default {};

  boolean shulker() default false;

  OverlayLayer layer() default OverlayLayer.TOP;
}