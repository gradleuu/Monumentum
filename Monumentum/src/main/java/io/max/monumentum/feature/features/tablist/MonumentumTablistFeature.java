package io.max.monumentum.feature.features.tablist;

import static io.max.monumentum.feature.Trigger.TICK;

import io.max.monumentum.Monumentum;
import io.max.monumentum.config.MonumentumConfig;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.On;
import io.max.monumentum.feature.type.TablistFeature;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import org.jetbrains.annotations.Nullable;

@FeatureInfo(id = "monumentum_tablist")
public final class MonumentumTablistFeature extends TablistFeature {
  private record Key(int tick, int width, int height) {}

  private static final int TICKS_PER_REBUILD = 10;

  private int tick;

  @Nullable private Key builtFor;
  @Nullable private TablistLayout layout;

  @On(TICK)
  private void countTick(ClientPlayerEntity player) {
    tick++;
  }

  @Override
  protected void render(DrawContext context, int scaledWidth, int scaledHeight) {
    Key key = new Key(tick / TICKS_PER_REBUILD, scaledWidth, scaledHeight);
    if (!key.equals(builtFor)) {
      layout = buildLayout(scaledWidth, scaledHeight);
      builtFor = key;
    }
    if (layout != null) {
      layout.render(context);
    }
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
