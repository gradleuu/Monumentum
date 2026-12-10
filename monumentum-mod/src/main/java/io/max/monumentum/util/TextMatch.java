package io.max.monumentum.util;

import org.apache.commons.lang3.StringUtils;

public enum TextMatch {
  EXACT,
  CONTAINS;

  public boolean test(String pattern, String text) {
    return this == EXACT
        ? text.trim().equalsIgnoreCase(pattern)
        : StringUtils.containsIgnoreCase(text, pattern);
  }
}
