package io.max.monumentum.api.service;

import io.max.monumentum.api.client.event.WorldEnterCallback;
import io.max.monumentum.api.shard.ShardApi;
import io.max.monumentum.api.shard.ShardContext;
import io.max.monumentum.api.shard.ShardType;
import io.max.monumentum.api.shard.WorldId;
import io.max.monumentum.api.shard.event.ShardChangeCallback;
import io.max.monumentum.api.strike.StrikeApi;
import io.max.monumentum.api.strike.StrikeChests;
import io.max.monumentum.api.strike.event.StrikeChestsChangeCallback;
import io.max.monumentum.api.net.MessageRouter;
import io.max.monumentum.api.net.ServerMessage;
import java.util.OptionalInt;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

@ApiStatus.Internal
public final class StrikeChestService implements StrikeApi {
  // how long before the player arrives the numbers for a place can be sent
  private static final long HOLD_MS = 5_000;

  private final ShardApi shards;
  private volatile StrikeChests chests = StrikeChests.NONE;

  private @Nullable StrikeChests pending;
  private long pendingAtMs;

  private StrikeChestService(ShardApi shards) {
    this.shards = shards;
  }

  public static StrikeChestService create(ShardApi shards, MessageRouter router) {
    StrikeChestService service = new StrikeChestService(shards);
    router.subscribe(ServerMessage.StrikeChest.class, service::onMessage);
    ShardChangeCallback.EVENT.register(service::onContextChange);
    WorldEnterCallback.EVENT.register(service::onWorldEnter);
    return service;
  }

  private void onMessage(ServerMessage.StrikeChest message) {
    StrikeChests sent = from(message);
    // a missing count means that it didn't change
    StrikeChests merged =
        sent.count().isPresent() ? sent : new StrikeChests(sent.limit(), chests.count());

    if (sent.limit() != chests.limit()) {
      // may be for a place the player is about to enter
      pending = sent;
      pendingAtMs = nowMs();
    } else if (pending != null) {
      pending = merged;
    }
    set(merged);
  }

  private void onContextChange(ShardContext previous, ShardContext current) {
    if (previous.world().equals(current.world())) {
      return;
    }
    if (WorldId.UNKNOWN.equals(current.world())) {
      pending = null;
    }
    set(recentPending());
    pending = null;
  }

  /** Some places, like Silver Knight Remnants, share their world's name with the one outside */
  private void onWorldEnter() {
    if (!inStrike(shards.context())) {
      set(recentPending());
    }
  }

  private StrikeChests recentPending() {
    return pending != null && nowMs() - pendingAtMs <= HOLD_MS ? pending : StrikeChests.NONE;
  }

  private static boolean inStrike(ShardContext context) {
    return !context.content().isUnknown() && context.content().type() == ShardType.STRIKE;
  }

  private static StrikeChests from(ServerMessage.StrikeChest message) {
    Integer count = message.count();
    return new StrikeChests(
        message.newLimit(), count == null ? OptionalInt.empty() : OptionalInt.of(count));
  }

  private void set(StrikeChests next) {
    StrikeChests previous = chests;
    if (next.equals(previous)) {
      return;
    }
    chests = next;
    StrikeChestsChangeCallback.EVENT.invoker().onChange(previous, next);
  }

  private static long nowMs() {
    return System.nanoTime() / 1_000_000L;
  }

  @Override
  public StrikeChests chests() {
    return chests;
  }
}
