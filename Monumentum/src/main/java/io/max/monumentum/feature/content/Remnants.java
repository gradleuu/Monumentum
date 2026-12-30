package io.max.monumentum.feature.content;

import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.api.shard.Shard;
import io.max.monumentum.api.shard.ShardType;
import io.max.monumentum.util.TablistMosaic;
import java.util.OptionalInt;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

final class Remnants {
  private static final String TITLE = "Silver Knight Remnant";
  private static final long TITLE_BEFORE_WORLD_NANOS = 1_000_000_000L;

  private @Nullable String name;
  private long enteredNanos;

  void titleShown(Text title, @Nullable Text subtitle) {
    if (!TITLE.equalsIgnoreCase(plain(title))) {
      return;
    }
    if (name == null) {
      enteredNanos = System.nanoTime();
      name = TITLE;
    }
    String place = subtitle == null ? "" : plain(subtitle);
    if (name.equals(TITLE) && !place.isEmpty()) {
      name = place;
    }
  }

  void worldChanged() {
    if (System.nanoTime() - enteredNanos > TITLE_BEFORE_WORLD_NANOS) {
      name = null;
    }
  }

  @Nullable Shard current() {
    if (name == null) {
      return null;
    }
    String emoji = MonumentumApi.shards().byId("skt").emoji();
    return new Shard("skr:" + name, name, ShardType.DUNGEON, OptionalInt.empty(), emoji);
  }

  private static String plain(Text text) {
    return TablistMosaic.stripLegacy(text.getString()).trim();
  }
}
