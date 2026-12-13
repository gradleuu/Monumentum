package io.max.monumentum.api.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import io.max.monumentum.api.MonumentumApi;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class ApiConfigStore {
  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

  private ApiConfigStore() {}

  public static ApiConfig load() {
    Path file = FabricLoader.getInstance().getConfigDir().resolve(MonumentumApi.MOD_ID + ".json");
    if (Files.notExists(file)) {
      return new ApiConfig();
    }
    try {
      ApiConfig config = GSON.fromJson(Files.readString(file), ApiConfig.class);
      return config != null ? config : new ApiConfig();
    } catch (IOException | JsonParseException e) {
      MonumentumApi.LOGGER.warn("Can't read {}, using defaults", file, e);
      return new ApiConfig();
    }
  }
}
