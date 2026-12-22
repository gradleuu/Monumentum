package io.max.monumentum.feature.features.tablist;

import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.api.shard.ShardContext;
import io.max.monumentum.api.shard.ShardId;
import io.max.monumentum.util.font.Glyph;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

final class TablistBox {
  static final int FILL_INSET = 2;
  private static final int MAX_ENTRIES = 200;
  private static final int TITLE_GAP = 3;
  private static final int HEAD_SIZE = 8;
  private static final int HEAD_OFFSET = HEAD_SIZE + 5;
  private static final int ENTRY_COLOR = 0xFFFFFFFF;

  private final TablistSection section;
  private final List<TablistEntry> visible;
  private final Text title;
  private final int titleColor;
  private final int background;
  private final int padding;
  private final int lineHeight;
  private final int columnGap;
  private final int perColumn;
  private final int[] columnWidths;
  private final int[] allowedColumns;
  private final int width;
  private final int height;

  private int x;
  private int y;

  TablistBox(
      TablistSection section,
      TablistModel.Section content,
      @Nullable Text guildTag,
      TablistOptions settings,
      int[] allowedColumns,
      int onlineCount,
      TextRenderer font) {
    this.section = section;
    this.allowedColumns = allowedColumns;
    this.background = settings.backgroundColor;
    this.padding = Math.max(0, settings.boxPadding);
    this.lineHeight = Math.max(1, settings.lineHeight);
    this.columnGap = Math.max(0, settings.columnGap);
    this.visible = visible(content.entries(), settings.showCapIndicator);

    int count = content.entries().size();
    Text guild = section == TablistSection.GUILD ? guildTag : null;
    this.title = title(section, count, guild, onlineCount);
    this.titleColor = titleColor(section, content, guild);

    int max = Math.max(1, settings.maxEntriesPerColumn);
    this.perColumn = visible.isEmpty() ? 1 : max;
    int columns = Math.max(1, (visible.size() + perColumn - 1) / perColumn);
    this.columnWidths = new int[columns];
    int headOffset = section.hasPlayerHeads() ? HEAD_OFFSET : 0;
    for (int i = 0; i < visible.size(); i++) {
      int column = i / perColumn;
      columnWidths[column] =
          Math.max(columnWidths[column], font.getWidth(visible.get(i).displayName()) + headOffset);
    }

    int chrome = 2 * (FILL_INSET + padding);
    int titleWidth = font.getWidth(title);
    if (visible.isEmpty()) {
      this.width = chrome + titleWidth;
      this.height = chrome + font.fontHeight;
    } else {
      int contentWidth = (columns - 1) * columnGap;
      for (int w : columnWidths) {
        contentWidth += w;
      }
      int rows = Math.min(visible.size(), perColumn);
      this.width = chrome + Math.max(contentWidth, titleWidth);
      this.height = chrome + font.fontHeight + TITLE_GAP + (rows - 1) * lineHeight + font.fontHeight;
    }
  }

  int width() {
    return width;
  }

  int height() {
    return height;
  }

  int[] allowedColumns() {
    return allowedColumns;
  }

  void moveTo(int x, int y) {
    this.x = x;
    this.y = y;
  }

  void render(DrawContext context, TextRenderer font) {
    context.getMatrices().push();
    context.getMatrices().translate(0, 0, 300f);
    context.fill(
        x + FILL_INSET, y + FILL_INSET, x + width - FILL_INSET, y + height - FILL_INSET, background);
    int left = x + FILL_INSET + padding;
    int top = y + FILL_INSET + padding;
    context.drawText(font, title, left, top, titleColor, true);

    int entriesTop = top + font.fontHeight + TITLE_GAP;
    int columnX = left;
    boolean heads = section.hasPlayerHeads();
    for (int i = 0; i < visible.size(); i++) {
      int row = i % perColumn;
      if (i > 0 && row == 0) {
        columnX += columnWidths[i / perColumn - 1] + columnGap;
      }
      TablistEntry entry = visible.get(i);
      int entryY = entriesTop + row * lineHeight;
      int textX = columnX;
      if (heads) {
        if (entry.skin() != null) {
          drawFace(context, entry.skin(), columnX, entryY);
        }
        textX += HEAD_OFFSET;
      }
      context.drawText(font, entry.displayName(), textX, entryY, ENTRY_COLOR, true);
    }
    context.getMatrices().pop();
  }

  private static void drawFace(DrawContext context, Identifier skin, int x, int y) {
    context.drawTexture(skin, x, y, HEAD_SIZE, HEAD_SIZE, 8, 8, 8, 8, 64, 64);
    context.drawTexture(skin, x, y, HEAD_SIZE, HEAD_SIZE, 40, 8, 8, 8, 64, 64);
  }

  private static List<TablistEntry> visible(List<TablistEntry> entries, boolean capIndicator) {
    int cap = capIndicator ? MAX_ENTRIES - 1 : MAX_ENTRIES;
    List<TablistEntry> visible = new ArrayList<>(Math.min(entries.size(), MAX_ENTRIES));
    int skipped = 0;
    for (TablistEntry entry : entries) {
      if (entry.displayName().getString().isBlank()) {
        continue;
      }
      if (visible.size() >= cap) {
        skipped++;
      } else {
        visible.add(entry);
      }
    }
    if (skipped > 0 && capIndicator) {
      visible.add(
          new TablistEntry(Text.literal("+" + skipped + " more").formatted(Formatting.GRAY), null));
    }
    return visible;
  }

  private static Text title(
      TablistSection section, int count, @Nullable Text guildTag, int onlineCount) {
    if (section == TablistSection.PLAYERS) {
      return onlineCount >= 0 ? Text.literal("Players Online - " + onlineCount) : shardTitle(count);
    }
    if (guildTag != null) {
      return Text.literal(guildTag.getString() + " • " + count).setStyle(guildTag.getStyle());
    }
    Text title = Text.literal(section.title());
    return section.hasPlayerHeads() ? title.copy().append(" • " + count) : title;
  }

  private static Text shardTitle(int count) {
    ShardContext context = MonumentumApi.shards().context();
    ShardId id = context.shardId();
    String instance = "(" + (id.hasInstance() ? id.instance() : 1) + ")";
    return Text.literal(context.shard().emoji())
        .setStyle(Style.EMPTY.withFont(Glyph.customFont()))
        .append(
            Text.literal(" " + context.shard().displayName() + " ")
                .append(Text.literal(instance).formatted(Formatting.DARK_GRAY))
                .append(" • " + count));
  }

  private static int titleColor(
      TablistSection section, TablistModel.Section content, @Nullable Text guildTag) {
    if (guildTag != null) {
      TextColor color = guildTag.getStyle().getColor();
      if (color != null) {
        return 0xFF000000 | color.getRgb();
      }
    }
    Integer server = content.serverColor();
    return server != null ? server : section.titleColor();
  }
}
