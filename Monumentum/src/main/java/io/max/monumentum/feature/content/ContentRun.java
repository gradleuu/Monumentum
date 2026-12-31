package io.max.monumentum.feature.content;

import io.max.monumentum.api.shard.Shard;
import io.max.monumentum.api.shard.ShardContext;
import io.max.monumentum.api.shard.ShardId;
import io.max.monumentum.api.shard.WorldId;
import io.max.monumentum.api.strike.StrikeChests;
import io.max.monumentum.feature.LootedChests;
import java.util.List;
import java.util.OptionalInt;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

final class ContentRun {
  record Place(String content, ShardId shard, WorldId world) {
    static Place of(Shard content, ShardContext context) {
      return new Place(content.id(), context.shardId(), context.world());
    }
  }

  private static final String CHESTS = "chests";

  private final Place place;
  private final List<Counter> counters;
  private final CounterValues values = new CounterValues();
  private final LootedChests looted = new LootedChests();
  private OptionalInt maxChests = OptionalInt.empty();
  private boolean countedByServer;
  private StrikeChests lastFromServer = StrikeChests.NONE;

  ContentRun(Place place) {
    this.place = place;
    this.counters = Contents.of(place.content());
  }

  Place place() {
    return place;
  }

  List<Counter> counters() {
    return counters;
  }

  CounterValues values() {
    return values;
  }

  int chests() {
    return values.get(CHESTS);
  }

  OptionalInt maxChests() {
    return maxChests;
  }

  void setMaxChests(int max) {
    maxChests = OptionalInt.of(max);
  }

  boolean isCountedByServer() {
    return countedByServer;
  }

  void setChestsFromServer(int total) {
    countedByServer = true;
    values.set(CHESTS, total);
  }

  void serverChests(StrikeChests chests) {
    if (chests.limit() != lastFromServer.limit() && chests.limit() > 0) {
      setMaxChests(chests.limit());
    }
    if (!chests.count().equals(lastFromServer.count())) {
      chests.count().ifPresent(this::setChestsFromServer);
    }
    lastFromServer = chests;
  }

  void chestLooted(BlockPos pos, BlockState chest) {
    if (looted.add(pos, chest) && !countedByServer) {
      values.add(CHESTS);
    }
  }
}
