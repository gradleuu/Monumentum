package io.max.monumentum.config.options;

import io.max.monumentum.config.FeatureOptions;
import java.util.HashMap;
import java.util.Map;

public class ChannelShortcutsOptions extends FeatureOptions {
  public Map<String, Map<String, String>> channels = new HashMap<>();
}
