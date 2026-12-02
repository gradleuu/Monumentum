package io.max.monumentum.config;

import com.google.gson.JsonObject;
import io.max.monumentum.config.options.ApiOptions;
import java.util.LinkedHashMap;
import java.util.Map;

public final class MonumentumConfig {
    public ApiOptions api = new ApiOptions();
    public int messageColour = 0x802C62;
    public Map<String, JsonObject> features = new LinkedHashMap<>();
}