package io.max.monumentum.feature.content;

import java.util.HashMap;
import java.util.Map;

final class CounterValues {
  private final Map<String, Integer> values = new HashMap<>();

  int get(String name) {
    return values.getOrDefault(name, 0);
  }

  void set(String name, int value) {
    values.put(name, value);
  }

  void add(String name) {
    values.merge(name, 1, Integer::sum);
  }
}
