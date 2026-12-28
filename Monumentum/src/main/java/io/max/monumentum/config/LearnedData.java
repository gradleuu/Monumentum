package io.max.monumentum.config;

import static io.max.monumentum.Monumentum.LOGGER;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * Data the mod learns while playing, such as channel names seen in chat. It isn't a setting, so it
 * lives in its own file and never shows in the config screen.
 */
public final class LearnedData {
  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
  private static final Type CHANNELS =
      new TypeToken<Map<String, Map<String, String>>>() {}.getType();

  private final Path file;
  // account uuid -> digit -> channel name
  private Map<String, Map<String, String>> channels = new HashMap<>();

  private LearnedData(Path file) {
    this.file = file;
  }

  public static LearnedData load(Path file) {
    LearnedData data = new LearnedData(file);
    if (Files.notExists(file)) {
      return data;
    }
    try {
      Map<String, Map<String, String>> read = GSON.fromJson(Files.readString(file), CHANNELS);
      if (read != null) {
        data.channels = new HashMap<>(read);
      }
    } catch (IOException | RuntimeException e) {
      LOGGER.warn("Can't read {}, starting with no learned channels", file, e);
    }
    return data;
  }

  public synchronized @Nullable String channel(String account, String digit) {
    Map<String, String> forAccount = channels.get(account);
    return forAccount == null ? null : forAccount.get(digit);
  }

  public synchronized void learn(String account, String digit, String name) {
    channels.computeIfAbsent(account, k -> new HashMap<>()).put(digit, name);
    save();
  }

  private void save() {
    try {
      Path temp = file.resolveSibling(file.getFileName() + ".tmp");
      Files.writeString(temp, GSON.toJson(channels));
      Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    } catch (IOException e) {
      LOGGER.error("Can't save {}", file, e);
    }
  }
}
