package io.max.monumentum.api.client;

import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.api.MonumentumEntrypoint;
import io.max.monumentum.api.ability.AbilityApi;
import io.max.monumentum.api.config.ApiConfig;
import io.max.monumentum.api.config.ApiConfigStore;
import io.max.monumentum.api.data.ApF;
import io.max.monumentum.api.data.ApiHost;
import io.max.monumentum.api.data.ApiLocation;
import io.max.monumentum.api.data.ApiSources;
import io.max.monumentum.api.data.ShardCatalog;
import io.max.monumentum.api.data.SourceRegistry;
import io.max.monumentum.api.effect.EffectApi;
import io.max.monumentum.api.net.ClientChannel;
import io.max.monumentum.api.net.MessageRouter;
import io.max.monumentum.api.playerclass.ClassApi;
import io.max.monumentum.api.server.ServerInfoApi;
import io.max.monumentum.api.service.AbilityService;
import io.max.monumentum.api.service.ClassService;
import io.max.monumentum.api.service.EffectService;
import io.max.monumentum.api.service.ServerInfoService;
import io.max.monumentum.api.service.ShardService;
import io.max.monumentum.api.service.StatusService;
import io.max.monumentum.api.service.StrikeChestService;
import io.max.monumentum.api.shard.ShardApi;
import io.max.monumentum.api.status.StatusApi;
import io.max.monumentum.api.strike.StrikeApi;
import io.max.monumentum.api.watcher.LocationWatcher;
import io.max.monumentum.api.watcher.TablistWatcher;
import io.max.monumentum.api.watcher.WorldWatcher;
import java.net.URI;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;
import net.minecraft.client.MinecraftClient;

public final class MonumentumApiClient implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    MessageRouter router = new MessageRouter();
    new ClientChannel(router).start();

    MonumentumApi.register(ServerInfoApi.class, ServerInfoService.create(router));
    MonumentumApi.register(EffectApi.class, EffectService.create(router));
    MonumentumApi.register(ClassApi.class, ClassService.create(router));
    MonumentumApi.register(AbilityApi.class, AbilityService.create(router));
    MonumentumApi.register(StatusApi.class, StatusService.create(router));

    initShards(router);
  }

  private static ApiHost createHost(String baseUrlOverride, List<String> shardMirrors) {
    SourceRegistry sources = new SourceRegistry();

    // sorted by mod id so the order of sources is the same on every run
    FabricLoader.getInstance()
        .getEntrypointContainers(MonumentumApi.MOD_ID, MonumentumEntrypoint.class)
        .stream()
        .sorted(
            Comparator.comparing(
                (EntrypointContainer<MonumentumEntrypoint> c) ->
                    c.getProvider().getMetadata().getId()))
        .forEach(
            c -> {
              String modId = c.getProvider().getMetadata().getId();
              try {
                c.getEntrypoint().configureSources(sources.forMod(modId));
              } catch (RuntimeException | LinkageError e) {
                MonumentumApi.LOGGER.error(
                    "Mod '{}' failed in its monumentum-api entrypoint", modId, e);
              }
            });

    // -Dmonumentum.api=http://localhost:8080/ points a dev client at a local server
    ApiSources user = sources.forMod("monumentum-api-config");
    for (String mirror : shardMirrors) {
      try {
        user.append(ApF.SHARDS, URI.create(mirror.trim()));
      } catch (IllegalArgumentException e) {
        MonumentumApi.LOGGER.warn("Ignoring invalid shard mirror in config: {}", mirror);
      }
    }
    sources.freeze();

    return new ApiHost(ApiLocation.resolve(baseUrlOverride), "/data/monumentum/", sources);
  }

  private static void initShards(MessageRouter router) {
    ApiConfig config = ApiConfigStore.load();
    MinecraftClient mc = MinecraftClient.getInstance();
    ApiHost host = createHost(config.baseUrl, config.shardMirrors);
    ShardCatalog catalog = new ShardCatalog(host, mc);
    WorldWatcher world = new WorldWatcher();
    LocationWatcher location = new LocationWatcher();
    TablistWatcher tablist = new TablistWatcher();

    ShardService shards = ShardService.create(catalog, world, location, tablist);

    MonumentumApi.register(ShardApi.class, shards);
    MonumentumApi.register(StrikeApi.class, StrikeChestService.create(shards, router));

    world.register();
    location.register(router);
    tablist.register();
    catalog
        .load()
        .exceptionally(
            t -> {
              MonumentumApi.LOGGER.error("No shard data available", t);
              return null;
            });
  }
}
