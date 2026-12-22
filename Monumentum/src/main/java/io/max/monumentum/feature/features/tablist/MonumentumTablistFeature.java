package io.max.monumentum.feature.features.tablist;

import static io.max.monumentum.feature.Trigger.TICK;

import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.api.effect.Effect;
import io.max.monumentum.client.mixin.accessor.PlayerListHudAccessor;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.On;
import io.max.monumentum.feature.type.TablistFeature;
import io.max.monumentum.util.Teal;
import io.max.monumentum.util.EffectFormat;
import io.max.monumentum.util.font.Glyph;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.texture.MissingSprite;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

@FeatureInfo(id = "monumentum_tablist", options = TablistOptions.class, enabledByDefault = false)
public final class MonumentumTablistFeature extends TablistFeature {
  private static final int LABEL_COLOR = 0xAAAAAA;
  private static final int VALUE_COLOR = 0xFFFFFF;
  private static final int MUTED_COLOR = 0x777777;
  private static final int POSITIVE_COLOR = 0x55FF55;
  private static final int NEGATIVE_COLOR = 0xFF5555;

  private int tick;
  private int builtAt = -1;
  private int builtWidth;
  private int builtHeight;
  private @Nullable TablistLayout layout;

  @On(TICK)
  private void tick(ClientPlayerEntity player) {
    tick++;
  }

  @Override
  protected void render(DrawContext context, int scaledWidth, int scaledHeight) {
    if (builtAt != tick || builtWidth != scaledWidth || builtHeight != scaledHeight) {
      layout = build(scaledWidth, scaledHeight);
      builtAt = tick;
      builtWidth = scaledWidth;
      builtHeight = scaledHeight;
    }
    if (layout != null) {
      layout.render(context);
    }
  }

  private @Nullable TablistLayout build(int width, int height) {
    MinecraftClient client = MinecraftClient.getInstance();
    ClientPlayNetworkHandler connection = client.getNetworkHandler();
    if (connection == null) {
      return null;
    }
    TablistOptions settings = options();
    ClientPlayerEntity player = client.player;
    boolean expanded = settings.expandOnSneak && player != null && player.isSneaking();

    TablistText.Options textOptions =
        new TablistText.Options(
            settings.showShardEmojis,
            expanded,
            settings.showPing,
            settings.showGuildTag,
            settings.inheritServerColors);
    TablistModel model = TablistModel.read(connection, textOptions);
    if (!expanded) {
      addOwnLines(model, settings);
    }

    TablistLayout layout = new TablistLayout(settings, width, height, frameSprite(settings));
    TextRenderer font = client.textRenderer;
    int online = expanded ? connection.getPlayerList().size() : -1;
    for (TablistSection section : TablistSection.values()) {
      if (section == TablistSection.UNKNOWN
          || (expanded && section != TablistSection.PLAYERS)) {
        continue;
      }
      TablistModel.Section content = model.section(section);
      if (content.entries().isEmpty()) {
        continue;
      }
      layout.add(
          new TablistBox(
              section,
              content,
              model.guildTag(),
              settings,
              allowedColumns(section, layout.columns(), settings.groupedColumns),
              online,
              font));
    }
    layout.arrange();
    return layout;
  }

  private static void addOwnLines(TablistModel model, TablistOptions settings) {
    if (settings.showResetTimers) {
      model.addLine(TablistSection.TIMERS, timerRow("Next day", Teal.untilNextDay()));
      model.addLine(TablistSection.TIMERS, timerRow("Next week", Teal.untilNextWeek()));
    }
    for (Text bossTimer : TablistText.footerTimers(footer(), settings.inheritServerColors)) {
      model.addLine(TablistSection.TIMERS, bossTimer);
    }
    List<Effect> effects = MonumentumApi.effects().effects();
    if (!effects.isEmpty()) {
      List<Text> rows = new ArrayList<>(effects.size());
      for (Effect effect : effects) {
        rows.add(effectRow(effect));
      }
      model.replaceLines(TablistSection.CUSTOM_EFFECTS, rows);
    }
  }

  private static Text timerRow(String label, String value) {
    return Text.empty()
        .append(Glyph.CLOCK.text(0xFFFFFF))
        .append(Text.literal(" "))
        .append(Text.literal(label + ": ").styled(s -> s.withColor(LABEL_COLOR)))
        .append(Text.literal(value).styled(s -> s.withColor(VALUE_COLOR)));
  }

  private static Text effectRow(Effect effect) {
    MutableText line =
        Text.literal(effect.name())
            .styled(s -> s.withColor(effect.positive() ? POSITIVE_COLOR : NEGATIVE_COLOR));
    if (effect.power() != 0) {
      String power = EffectFormat.power(effect.power(), effect.percentage());
      line.append(Text.literal(" " + power).styled(s -> s.withColor(VALUE_COLOR)));
    }
    line.append(
        Text.literal(" " + Teal.ticks(effect.remainingTicks()))
            .styled(s -> s.withColor(MUTED_COLOR)));
    return line;
  }

  private static Text footer() {
    Text footer =
        ((PlayerListHudAccessor) MinecraftClient.getInstance().inGameHud.getPlayerListHud())
            .monumentum$getFooter();
    return footer == null ? Text.empty() : footer;
  }

  private static int[] allowedColumns(
      TablistSection section, int columns, boolean grouped) {
    if (!grouped || columns <= 1) {
      return null;
    }
    int right = columns - 1;
    return switch (section) {
      case TIMERS, PATREON_SHRINE, CUSTOM_EFFECTS -> new int[] {0};
      case PLAYERS -> new int[] {right};
      default -> columns == 2 ? new int[] {right} : IntStream.range(1, right).toArray();
    };
  }

  private static @Nullable Identifier frameSprite(TablistOptions settings) {
    String style = settings.frameStyle;
    if (style == null || style.isBlank() || style.equalsIgnoreCase("none")) {
      return null;
    }
    if (settings.shardBasedFrame) {
      Identifier shardFrame = frameId(MonumentumApi.shards().context().shardId().name());
      if (spriteExists(shardFrame)) {
        return shardFrame;
      }
    }
    Identifier styleFrame = frameId(style.toLowerCase(Locale.ROOT));
    return spriteExists(styleFrame) ? styleFrame : null;
  }

  private static Identifier frameId(String name) {
    return new Identifier("monumentum", "tablist/frame/" + name);
  }

  private static boolean spriteExists(Identifier sprite) {
    return !MinecraftClient.getInstance()
        .getGuiAtlasManager()
        .getSprite(sprite)
        .getContents()
        .getId()
        .equals(MissingSprite.getMissingSpriteId());
  }
}
