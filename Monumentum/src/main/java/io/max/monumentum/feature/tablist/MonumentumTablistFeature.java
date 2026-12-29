package io.max.monumentum.feature.tablist;

import io.max.monumentum.Monumentum;
import io.max.monumentum.config.MonumentumConfig;
import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.Hooks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.jetbrains.annotations.Nullable;

public final class MonumentumTablistFeature extends Feature {
  private record Key(int tick, int width, int height) {}

  private static final int TICKS_PER_REBUILD = 10;

  private int tick;

  @Nullable private Key builtFor;
  @Nullable private TablistLayout layout;

  public MonumentumTablistFeature() {
    super("monumentum_tablist", () -> Monumentum.CONFIG.tablist.enabled);
    onTick(player -> tick++);
    on(Hooks.TABLIST_RENDER, this::render);
  }

  private boolean render(DrawContext context, int scaledWidth, int scaledHeight) {
    Key key = new Key(tick / TICKS_PER_REBUILD, scaledWidth, scaledHeight);
    if (!key.equals(builtFor)) {
      layout = buildLayout(scaledWidth, scaledHeight);
      builtFor = key;
    }
    if (layout != null) {
      layout.render(context);
    }
    return true;
  }

  private @Nullable TablistLayout buildLayout(int width, int height) {
    MinecraftClient client = MinecraftClient.getInstance();
    ClientPlayNetworkHandler connection = client.getNetworkHandler();
    if (connection == null) {
      return null;
    }
    MonumentumConfig.Tablist settings = Monumentum.CONFIG.tablist;
    TablistModel model = TablistModel.build(connection, settings);

    TablistLayout layout =
        new TablistLayout(settings, width, height, TablistLayout.frameOf(settings));
    for (TablistSection section : TablistSection.values()) {
      TablistModel.TablistSectionRows content = model.section(section);
      if (section != TablistSection.UNKNOWN && !content.entries.isEmpty()) {
        int[] columns = section.columnsFor(layout.columns(), settings.groupedColumns);
        layout.add(
            new TablistLayout.TablistSectionBox(
                section, content, model.guildTag, settings, columns, client.textRenderer));
      }
    }
    layout.arrange();
    return layout;
  }
}
