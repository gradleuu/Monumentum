package io.max.monumentum.feature.features.tablist;

import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.api.effect.Effect;
import io.max.monumentum.client.mixin.accessor.PlayerListHudAccessor;
import io.max.monumentum.config.options.TablistOptions;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.TablistFeature;
import io.max.monumentum.util.ClientUtil;
import io.max.monumentum.util.ResetTimers;
import io.max.monumentum.util.TablistTextUtil;
import io.max.monumentum.util.font.Glyph;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.texture.MissingSprite;
import net.minecraft.text.MutableText;
import net.minecraft.text.PlainTextContent;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

@FeatureInfo(id = "monumentum_tablist", options = TablistOptions.class)
public final class MonumentumTablistFeature extends TablistFeature {
  private static final int LABEL_COLOR = 0xAAAAAA;
  private static final int VALUE_COLOR = 0xFFFFFF;
  private static final int MUTED_COLOR = 0x777777;
  private static final int POSITIVE_COLOR = 0x55FF55;
  private static final int NEGATIVE_COLOR = 0xFF5555;

  @Override
  protected void render(DrawContext context, int scaledWidth, int scaledHeight) {
    ClientPlayNetworkHandler connection = MinecraftClient.getInstance().getNetworkHandler();
    if (connection == null) {
      return;
    }

    TablistOptions settings = options();
    boolean expanded = settings.expandOnSneak && ClientUtil.isReady() && isSneaking();

    TablistTextUtil.Options textOptions =
        new TablistTextUtil.Options(
            settings.showShardEmojis,
            expanded,
            settings.showPing,
            settings.showGuildTag,
            settings.inheritServerColors);
    TablistTextUtil.parse(connection, textOptions);

    List<Text> bossTimers = new ArrayList<>();
    if (!expanded) {
      for (Text segment : splitPiped(currentFooter(), settings.inheritServerColors)) {
        if (!isTotalPlayers(segment)) {
          bossTimers.add(segment);
        }
      }
    }
    fillComposedSections(settings, bossTimers);

    int columns = Math.max(1, settings.columns);
    TablistLayout layout =
        new TablistLayout(columns, settings.boxSpacing, scaledWidth, scaledHeight);
    layout.setBackdrop(settings.showBackdrop, settings.backdropColor, settings.backdropPadding);
    layout.setFrame(frameSprite(settings));

    for (TablistSection section : TablistSection.values()) {
      if (section == TablistSection.UNKNOWN) {
        continue;
      }

      if (expanded) {
        if (section == TablistSection.PLAYERS) {
          TablistBox box = createBox(section, settings, columns);
          box.setOnlineCountOverride(connection.getPlayerList().size());
          layout.addBox(box);
        }
        continue;
      }

      layout.addBox(createBox(section, settings, columns));
    }

    layout.calculateLayout();
    layout.render(context);
  }

  private static TablistBox createBox(
      TablistSection section, TablistOptions settings, int columns) {
    TablistBox box = new TablistBox(section);
    box.setBackgroundColor(settings.backgroundColor);
    box.setMaxEntriesPerColumn(Math.max(1, settings.maxEntriesPerColumn));
    box.setMetrics(settings.boxPadding, settings.lineHeight, settings.columnGap);
    box.setAllowedColumns(allowedColumnsFor(section, columns, settings.groupedColumns));
    box.setShowCapIndicator(settings.showCapIndicator);
    return box;
  }

  private static void fillComposedSections(TablistOptions settings, List<Text> bossTimers) {
    if (settings.showResetTimers) {
      TablistSection.TIMERS.addComposed(timerRow("Next day", ResetTimers.untilNextDay()));
      TablistSection.TIMERS.addComposed(timerRow("Next week", ResetTimers.untilNextWeek()));
    }
    for (Text bossTimer : bossTimers) {
      TablistSection.TIMERS.addComposed(bossTimer);
    }

    List<Effect> effects = MonumentumApi.effects().effects();
    if (!effects.isEmpty()) {
      TablistSection.CUSTOM_EFFECTS.getEntries().clear();
      for (Effect effect : effects) {
        TablistSection.CUSTOM_EFFECTS.addComposed(effectRow(effect));
      }
    }
  }

  private static boolean isTotalPlayers(Text segment) {
    return segment.getString().toLowerCase(Locale.ROOT).contains("total players");
  }

  private static Text row(String label, String value) {
    return Text.empty()
        .append(Text.literal(label + ": ").styled(s -> s.withColor(LABEL_COLOR)))
        .append(Text.literal(value).styled(s -> s.withColor(VALUE_COLOR)));
  }

  private static Text timerRow(String label, String value) {
    return Text.empty()
        .append(Glyph.CLOCK.text(0xFFFFFF))
        .append(Text.literal(" "))
        .append(row(label, value));
  }

  private static Text effectRow(Effect effect) {
    MutableText line =
        Text.literal(effect.name())
            .styled(s -> s.withColor(effect.positive() ? POSITIVE_COLOR : NEGATIVE_COLOR));
    if (effect.power() != 0) {
      String power = formatPower(effect.power()) + (effect.percentage() ? "%" : "");
      line.append(Text.literal(" " + power).styled(s -> s.withColor(VALUE_COLOR)));
    }
    long seconds = (effect.remainingTicks() + 19) / 20;
    line.append(
        Text.literal(" " + ResetTimers.format(seconds)).styled(s -> s.withColor(MUTED_COLOR)));
    return line;
  }

  private static String formatPower(double power) {
    if (power == Math.rint(power)) {
      return String.valueOf((long) power);
    }
    return String.format(Locale.ROOT, "%.1f", power);
  }

  private static Text currentFooter() {
    PlayerListHud hud = MinecraftClient.getInstance().inGameHud.getPlayerListHud();
    Text footer = ((PlayerListHudAccessor) hud).monumentum$getFooter();
    return footer == null ? Text.empty() : footer;
  }

  private static List<Text> splitPiped(Text text, boolean keepStyle) {
    List<MutableText> segments = new ArrayList<>();
    MutableText[] current = {Text.empty()};
    splitPipedSegments(text, Style.EMPTY, keepStyle, segments, current);
    segments.add(current[0]);

    List<Text> result = new ArrayList<>();
    for (MutableText segment : segments) {
      if (!segment.getString().isBlank()) {
        result.add(segment);
      }
    }
    return result;
  }

  private static void splitPipedSegments(
      Text node,
      Style parent,
      boolean keepStyle,
      List<MutableText> segments,
      MutableText[] current) {
    Style style = node.getStyle().withParent(parent);
    if (node.getContent() instanceof PlainTextContent.Literal literal) {
      String[] parts = literal.string().replace(":", "").split("\\s*\\|\\s*", -1);
      for (int i = 0; i < parts.length; i++) {
        if (i > 0) {
          segments.add(current[0]);
          current[0] = Text.empty();
        }
        if (!parts[i].isEmpty()) {
          MutableText piece = Text.literal(parts[i]);
          current[0].append(keepStyle ? piece.setStyle(style) : piece);
        }
      }
    }

    for (Text sibling : node.getSiblings()) {
      splitPipedSegments(sibling, style, keepStyle, segments, current);
    }
  }

  private static List<Integer> allowedColumnsFor(
      TablistSection section, int columns, boolean grouped) {
    if (!grouped || columns <= 1) {
      return null;
    }

    int right = columns - 1;
    return switch (section) {
      case TIMERS, PATREON_SHRINE, CUSTOM_EFFECTS -> List.of(0);
      case PLAYERS -> List.of(right);
      default -> columns == 2 ? List.of(right) : IntStream.range(1, right).boxed().toList();
    };
  }

  @Nullable
  private static Identifier frameSprite(TablistOptions settings) {
    String style = settings.frameStyle;
    if (style == null || style.isBlank() || style.equalsIgnoreCase("none")) {
      return null;
    }
    if (settings.shardBasedFrame) {
      String shard = MonumentumApi.shards().context().shardId().name();
      Identifier shardFrame = frameId(shard);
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

  private static boolean isSneaking() {
    return MinecraftClient.getInstance().player.isSneaking();
  }
}
