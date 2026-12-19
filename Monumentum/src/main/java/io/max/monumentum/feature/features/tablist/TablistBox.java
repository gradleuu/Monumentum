package io.max.monumentum.feature.features.tablist;

import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.api.shard.ShardContext;
import io.max.monumentum.api.shard.ShardId;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import io.max.monumentum.util.font.Glyph;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

final class TablistBox {
  private static final int MAX_ENTRIES = 200;
  static final int FILL_INSET = 2;
  private static final int TITLE_GAP = 3;
  private static final int HEAD_SIZE = 8;
  private static final int HEAD_PADDING = 6;
  private static final int ENTRY_COLOR = 0xFFFFFFFF;

  private final TablistSection section;
  private final List<Integer> colWidths = new ArrayList<>();

  private int x, y;
  private int width, height, cols = 1;
  private int bgColor = 0xFF000000;
  private int maxPerCol = 40;
  private int onlineCountOverride = -1;

  private int padding = 7;
  private int lineHeight = 12;
  private int columnGap = 12;

  private List<Integer> allowedColumns;

  private boolean showCapIndicator = true;

  private int layoutHash;
  private boolean layoutValid;

  TablistBox(TablistSection section) {
    this.section = section;
  }

  void setPosition(int x, int y) {
    this.x = x;
    this.y = y;
  }

  void setMaxEntriesPerColumn(int max) {
    this.maxPerCol = Math.max(0, max);
  }

  void setBackgroundColor(int color) {
    this.bgColor = color;
  }

  void setMetrics(int padding, int lineHeight, int columnGap) {
    this.padding = Math.max(0, padding);
    this.lineHeight = Math.max(1, lineHeight);
    this.columnGap = Math.max(0, columnGap);
  }

  void setOnlineCountOverride(int onlineCount) {
    this.onlineCountOverride = onlineCount;
  }

  void setAllowedColumns(List<Integer> allowedColumns) {
    this.allowedColumns = allowedColumns;
  }

  void setShowCapIndicator(boolean showCapIndicator) {
    this.showCapIndicator = showCapIndicator;
  }

  List<Integer> getAllowedColumns() {
    return allowedColumns;
  }

  int getWidth() {
    calcDimensions();
    return width;
  }

  int getHeight() {
    calcDimensions();
    return height;
  }

  TablistSection getSection() {
    return section;
  }

  void render(DrawContext context) {
    calcDimensions();
    TextRenderer font = MinecraftClient.getInstance().textRenderer;

    context.getMatrices().push();
    context.getMatrices().translate(0, 0, 300f);
    context.fill(
        x + FILL_INSET, y + FILL_INSET, x + width - FILL_INSET, y + height - FILL_INSET, bgColor);
    renderTitle(context, font);
    renderEntries(context, font);
    context.getMatrices().pop();
  }

  private void renderTitle(DrawContext context, TextRenderer font) {
    Text title = buildTitleComponent();
    int titleX = x + FILL_INSET + padding;
    int titleY = y + FILL_INSET + padding;

    context.drawText(font, title, titleX, titleY, titleColor(), true);
  }

  private int titleColor() {
    if (section == TablistSection.GUILD && section.getDetectedTag() != null) {
      var color = section.getDetectedTag().getStyle().getColor();
      if (color != null) {
        return 0xFF000000 | color.getRgb();
      }
    }
    return section.getTitleColor();
  }

  private void renderEntries(DrawContext context, TextRenderer font) {
    List<TablistEntry> visible = getVisibleEntries();
    int perCol = entriesPerColumn(visible.size());
    int baseY = y + FILL_INSET + padding + font.fontHeight + TITLE_GAP;
    for (int col = 0; col < cols; col++) {
      renderColumn(context, font, visible, col, perCol, baseY);
    }
  }

  private void renderColumn(
      DrawContext context,
      TextRenderer font,
      List<TablistEntry> visible,
      int col,
      int perCol,
      int baseY) {
    int colX = columnX(col);
    int start = col * perCol;
    int end = Math.min(visible.size(), start + perCol);
    boolean hasHeads = section.hasPlayerHeads();
    int headOffset = headOffset();

    for (int i = start; i < end; i++) {
      int entryY = baseY + (i - start) * lineHeight;
      TablistEntry entry = visible.get(i);

      if (hasHeads) {
        if (entry.skin() != null) {
          drawPlayerFace(context, entry.skin(), colX, entryY, HEAD_SIZE);
        }
        context.drawText(font, entry.displayName(), colX + headOffset, entryY, ENTRY_COLOR, true);
      } else {
        context.drawText(font, entry.displayName(), colX, entryY, ENTRY_COLOR, true);
      }
    }
  }

  private int headOffset() {
    return HEAD_SIZE + HEAD_PADDING - 1;
  }

  private static void drawPlayerFace(DrawContext context, Identifier skin, int x, int y, int size) {
    context.drawTexture(skin, x, y, size, size, 8, 8, 8, 8, 64, 64);
    context.drawTexture(skin, x, y, size, size, 40, 8, 8, 8, 64, 64);
  }

  private void calcDimensions() {
    int currentHash = computeLayoutHash();
    if (layoutValid && currentHash == layoutHash) {
      return;
    }

    TextRenderer font = MinecraftClient.getInstance().textRenderer;
    List<TablistEntry> visible = getVisibleEntries();
    int titleW = font.getWidth(buildTitleComponent());

    if (visible.isEmpty()) {
      layoutEmpty(font, titleW);
    } else {
      layoutWithEntries(font, visible, titleW);
    }

    layoutHash = currentHash;
    layoutValid = true;
  }

  private void layoutEmpty(TextRenderer font, int titleW) {
    this.cols = 1;
    this.width = chrome() + titleW;
    this.height = chrome() + font.fontHeight;
  }

  private int chrome() {
    return 2 * (FILL_INSET + padding);
  }

  private void layoutWithEntries(TextRenderer font, List<TablistEntry> visible, int titleW) {
    int count = visible.size();
    int perCol = entriesPerColumn(count);
    this.cols = Math.max(1, (int) Math.ceil((double) count / perCol));
    recomputeColWidths(font, visible, count, perCol);

    int sumW = colWidths.stream().mapToInt(Integer::intValue).sum();
    int contentW = sumW + (cols - 1) * columnGap;
    int rows = Math.min(count, perCol);

    this.width = chrome() + Math.max(contentW, titleW);
    this.height =
        chrome() + font.fontHeight + TITLE_GAP + (rows - 1) * lineHeight + font.fontHeight;
  }

  private void recomputeColWidths(
      TextRenderer font, List<TablistEntry> visible, int count, int perCol) {
    colWidths.clear();
    boolean hasHeads = section.hasPlayerHeads();
    int headOffset = headOffset();
    for (int col = 0; col < cols; col++) {
      int start = col * perCol;
      int end = Math.min(count, start + perCol);
      int maxW =
          visible.subList(start, end).stream()
              .mapToInt(e -> font.getWidth(e.displayName()))
              .max()
              .orElse(0);
      colWidths.add(maxW + (hasHeads ? headOffset : 0));
    }
  }

  private int columnX(int col) {
    int colX = x + FILL_INSET + padding;
    for (int i = 0; i < col; i++) {
      colX += colWidths.get(i) + columnGap;
    }
    return colX;
  }

  private int entriesPerColumn(int totalCount) {
    return maxPerCol > 0 ? maxPerCol : totalCount;
  }

  private Text buildTitleComponent() {
    if (section == TablistSection.PLAYERS) {
      return buildShardTitleComponent();
    }
    if (section == TablistSection.GUILD && section.getDetectedTag() != null) {
      return buildGuildTitleComponent();
    }
    return buildDefaultTitleComponent();
  }

  private Text buildDefaultTitleComponent() {
    Text title = Text.literal(section.getTitle());
    if (!section.hasPlayerHeads()) {
      return title;
    }
    String countSuffix = " • " + section.getEntries().size();
    return title.copy().append(Text.literal(countSuffix));
  }

  private Text buildGuildTitleComponent() {
    String tag = section.getDetectedTag().getString();
    String text = tag + " • " + section.getEntries().size();
    return Text.literal(text).setStyle(section.getDetectedTag().getStyle());
  }

  private Text buildShardTitleComponent() {
    if (onlineCountOverride >= 0) {
      return Text.literal("Players Online - " + onlineCountOverride);
    }

    ShardContext context = MonumentumApi.shards().context();
    String shardName = context.shard().displayName();
    int entryCount = section.getEntries().size();
    String instanceId = "(" + normalizedInstance(context.shardId()) + ")";

    return Text.literal(context.shard().emoji())
        .setStyle(Style.EMPTY.withFont(Glyph.customFont()))
        .append(
            Text.literal(" " + shardName)
                .append(" ")
                .append(Text.literal(instanceId).formatted(Formatting.DARK_GRAY))
                .append(" • " + entryCount));
  }

  private static int normalizedInstance(ShardId shardId) {
    return shardId.hasInstance() ? shardId.instance() : 1;
  }

  private List<TablistEntry> getVisibleEntries() {
    int realCap = showCapIndicator ? MAX_ENTRIES - 1 : MAX_ENTRIES;
    List<TablistEntry> visible =
        new ArrayList<>(Math.min(section.getEntries().size(), MAX_ENTRIES));
    int skipped = 0;
    for (TablistEntry entry : section.getEntries()) {
      if (entry.displayName().getString().isBlank()) {
        continue;
      }
      if (visible.size() >= realCap) {
        skipped++;
        continue;
      }
      visible.add(entry);
    }
    if (skipped > 0 && showCapIndicator) {
      visible.add(
          new TablistEntry(Text.literal("+" + skipped + " more").formatted(Formatting.GRAY), null));
    }
    return visible;
  }

  private int computeLayoutHash() {
    ShardContext context = MonumentumApi.shards().context();
    return Objects.hash(
        section.getTitle(),
        context.shard().displayName(),
        context.shardId().name(),
        context.shardId().instance(),
        onlineCountOverride,
        section.getDetectedTag(),
        entriesTextHash(),
        maxPerCol,
        padding,
        lineHeight,
        columnGap,
        showCapIndicator);
  }

  private int entriesTextHash() {
    int hash = 1;
    for (TablistEntry entry : section.getEntries()) {
      hash = 31 * hash + entry.displayName().getString().hashCode();
    }
    return hash;
  }
}
