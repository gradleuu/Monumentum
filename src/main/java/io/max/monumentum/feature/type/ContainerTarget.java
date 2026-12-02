package io.max.monumentum.feature.type;

import io.max.monumentum.util.TextMatch;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ContainerTarget {
  // screen handler registry id, e.g. "minecraft:generic_9x6"; empty = any
  String type() default "";

  // empty = any
  String title() default "";

  TextMatch match() default TextMatch.EXACT;
}
