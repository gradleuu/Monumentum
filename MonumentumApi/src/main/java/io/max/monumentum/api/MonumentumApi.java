package io.max.monumentum.api;

import io.max.monumentum.api.ability.AbilityApi;
import io.max.monumentum.api.effect.EffectApi;
import io.max.monumentum.api.playerclass.ClassApi;
import io.max.monumentum.api.server.ServerInfoApi;
import io.max.monumentum.api.shard.ShardApi;
import io.max.monumentum.api.status.StatusApi;
import io.max.monumentum.api.strike.StrikeApi;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.ApiStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MonumentumApi {
  public static final String MOD_ID = "monumentum-api";
  public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

  private static final Map<Class<?>, Object> SERVICES = new ConcurrentHashMap<>();

  private MonumentumApi() {}

  /**
   * @throws IllegalStateException if the service is not registered (yet).
   */
  public static <T> T get(Class<T> type) {
    return find(type)
        .orElseThrow(
            () ->
                new IllegalStateException(
                    type.getSimpleName() + " is not available (too early, or a dedicated server?)"));
  }

  public static <T> Optional<T> find(Class<T> type) {
    return Optional.ofNullable(type.cast(SERVICES.get(type)));
  }

  /**
   * @return the shards service, never {@code null}
   * @throws IllegalStateException if MonumentumApi has not finished starting yet
   */
  public static ShardApi shards() {
    return get(ShardApi.class);
  }

  /**
   * @return the strikes service, never {@code null}
   * @throws IllegalStateException if MonumentumApi has not finished starting yet
   */
  public static StrikeApi strikes() {
    return get(StrikeApi.class);
  }

  /**
   * @return the server information service, never {@code null}
   * @throws IllegalStateException if MonumentumApi has not finished starting yet
   */
  public static ServerInfoApi serverInfo() {
    return get(ServerInfoApi.class);
  }

  /**
   * @return the effect service, never {@code null}
   * @throws IllegalStateException if MonumentumApi has not finished starting yet
   */
  public static EffectApi effects() {
    return get(EffectApi.class);
  }

  /**
   * @return the class service, never {@code null}
   * @throws IllegalStateException if MonumentumApi has not finished starting yet
   */
  public static ClassApi playerClass() {
    return get(ClassApi.class);
  }

  /**
   * @return the ability service, never {@code null}
   * @throws IllegalStateException if MonumentumApi has not finished starting yet
   */
  public static AbilityApi abilities() {
    return get(AbilityApi.class);
  }

  /**
   * @return the status service, never {@code null}
   * @throws IllegalStateException if MonumentumApi has not finished starting yet
   */
  public static StatusApi status() {
    return get(StatusApi.class);
  }

  @ApiStatus.Internal
  public static <T> void register(Class<T> type, T service) {
    Objects.requireNonNull(service, "service");
    if (!type.isInterface()) {
      throw new IllegalArgumentException("Only interfaces can be exposed: " + type.getName());
    }
    if (SERVICES.putIfAbsent(type, service) != null) {
      throw new IllegalStateException("Already registered: " + type.getName());
    }
  }
}
