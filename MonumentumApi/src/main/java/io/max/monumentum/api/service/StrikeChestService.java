package io.max.monumentum.api.service;

import io.max.monumentum.api.client.event.WorldEnterCallback;
import io.max.monumentum.api.shard.ShardApi;
import io.max.monumentum.api.shard.ShardContext;
import io.max.monumentum.api.shard.ShardType;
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
  private static final long HOLD_MS = 200;

  private final ShardApi shards;
  private volatile StrikeChests chests = StrikeChests.NONE;

  private ServerMessage.@Nullable StrikeChest pending;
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
    if (inStrike(shards.context())) {
      pending = null;
    } else {
      // the numbers for a place can arrive just before the player does
      pending = message;
      pendingAtMs = nowMs();
    }
    set(from(message));
  }

  private void onContextChange(ShardContext previous, ShardContext current) {
    boolean worldChanged = !previous.world().equals(current.world());

    if (inStrike(current)) {
      if (worldChanged // always replaces the old numbers, never keeps them
          || !chests.isKnown() // for example the shard list just finished loading
      ) {
        set(takePending(current.content().maxChests()));
      }
    } else if (worldChanged) {
      set(takePending(OptionalInt.empty()));
    }
  }

  /** Some places, like Silver Knight Remnants, share their world's name with the one outside */
  private void onWorldEnter() {
    if (!inStrike(shards.context())) {
      set(pendingIsRecent() ? from(pending) : StrikeChests.NONE);
    }
  }

  private StrikeChests takePending(OptionalInt expectedLimit) {
    StrikeChests candidate = pendingIsRecent() ? from(pending) : StrikeChests.NONE;
    pending = null;
    if (expectedLimit.isPresent() && expectedLimit.getAsInt() != candidate.limit()) {
      return StrikeChests.NONE;
    }
    return candidate;
  }

  private boolean pendingIsRecent() {
    return pending != null && nowMs() - pendingAtMs <= HOLD_MS;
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
