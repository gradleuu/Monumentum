package io.max.monumentum.feature.type;

import io.max.monumentum.util.TextMatch;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import net.minecraft.item.Item;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ItemTarget {
  // item names, any match counts; empty = any
  String[] name() default {};

  TextMatch match() default TextMatch.EXACT;

  // item registry ids; empty = any
  String[] material() default {};

  Class<? extends Item> type() default Item.class;

  boolean shulker() default false;

  OverlayLayer layer() default OverlayLayer.TOP;
}