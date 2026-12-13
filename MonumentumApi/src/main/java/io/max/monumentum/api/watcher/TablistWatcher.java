package io.max.monumentum.api.watcher;

import io.max.monumentum.api.shard.ShardId;
import io.max.monumentum.api.client.event.TablistHeaderCallback;
import io.max.monumentum.api.client.event.WorldChangeCallback;
import io.max.monumentum.api.util.Signal;
import io.max.monumentum.api.util.TablistUtil;

public final class TablistWatcher extends Signal<ShardId> {
  public TablistWatcher() {
    super(ShardId.UNKNOWN);
  }

  public void register() {
    TablistHeaderCallback.EVENT.register(
        header -> emit(TablistUtil.parseShard(header == null ? null : header.getString())));
    WorldChangeCallback.EVENT.register(
        world -> {
          if (world == null) {
            emit(ShardId.UNKNOWN);
          }
        });
  }
}
