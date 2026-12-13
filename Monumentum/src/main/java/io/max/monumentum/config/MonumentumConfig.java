package io.max.monumentum.config;

import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.Map;

public final class MonumentumConfig {
    public int messageColour = 0x802C62;
    public Map<String, JsonObject> features = new LinkedHashMap<>();
}