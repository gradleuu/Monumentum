package io.max.monumentum.feature.tablist;

import com.mojang.blaze3d.systems.RenderSystem;
import io.max.monumentum.Monumentum;
import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.api.shard.ShardContext;
import io.max.monumentum.api.shard.ShardId;
import io.max.monumentum.config.TablistConfig;
import io.max.monumentum.util.Kaleidoscope;
import io.max.monumentum.util.Sprites;
import io.max.monumentum.util.TablistMosaic;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.Sprite;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

final class TablistLayout {
  private static final int TOP = 10;
  private static final int FRAME_BORDER = 6;
  private static final int INSET = 2;
  private static final int MAX_ENTRIES = 200;
  private static final int TITLE_GAP = 3;
  private static final int HEAD = 8;
  private static final float Z = 300f;
  private static final int HEAD_OFFSET = HEAD + 5;

  private final List<TablistSectionBox> boxes = new ArrayList<>();
  private final int columns;
  private final int spacing;
  private final int screenWidth;
  private final int screenHeight;
  private final boolean backdrop;
  private final int backdropColor;
  private final int padding;
  @Nullable private final Identifier frame;

  @Nullable private int[] bounds;

  TablistLayout(
      TablistConfig settings, int screenWidth, int screenHeight, @Nullable Identifier frame) {
    this.columns = settings.columns;
    this.spacing = settings.boxSpacing;
    this.screenWidth = screenWidth;
    this.screenHeight = screenHeight;
    this.backdrop = settings.showBackdrop;
    this.backdropColor = settings.backdropColor.toInt();
    this.frame = frame;
    this.padding =
        frame == null
            ? settings.backdropPadding
            : Math.max(settings.backdropPadding, FRAME_BORDER);
  }

  int columns() {
    return columns;
  }

  void add(TablistSectionBox box) {
    boxes.add(box);
  }

  void arrange() {
    int top = TOP + padding;

    int[] column = new int[boxes.size()];
    int[] widths = new int[columns];
    int[] heights = new int[columns];
    for (int b = 0; b < boxes.size(); b++) {
      TablistSectionBox box = boxes.get(b);
      int c = shortest(heights, box.allowed);
      column[b] = c;
      widths[c] = Math.max(widths[c], box.width);
      heights[c] += box.height + spacing;
    }

    int total = spacing * (columns - 1);
    for (int w : widths) {
      total += w;
    }
    int x0 = (screenWidth - total) / 2;
    int[] bottoms = new int[columns];
    Arrays.fill(bottoms, top - INSET);

    int minX = Integer.MAX_VALUE;
    int maxX = Integer.MIN_VALUE;
    int bottom = top;
    for (int b = 0; b < boxes.size(); b++) {
      TablistSectionBox box = boxes.get(b);
      int c = column[b];
      int x = x0;
      for (int j = 0; j < c; j++) {
        x += widths[j] + spacing;
      }
      int y = bottoms[c];
      box.x = x;
      box.y = y;
      bottoms[c] += box.height + spacing;
      minX = Math.min(minX, x + INSET);
      maxX = Math.max(maxX, x + box.width - INSET);
      bottom = Math.max(bottom, y + box.height - INSET);
    }
    bounds = boxes.isEmpty() ? null : new int[] {minX, top, maxX, bottom};
  }

  void render(DrawContext context) {
    if (bounds != null) {
      int left = Math.max(0, bounds[0] - padding);
      int top = Math.max(0, bounds[1] - padding);
      int right = Math.min(screenWidth, bounds[2] + padding);
      int bottom = Math.min(screenHeight, bounds[3] + padding);
      if (backdrop) {
        context.fill(left, top, right, bottom, backdropColor);
      }
      if (frame != null) {
        int half = FRAME_BORDER / 2;
        drawFrame(context, left - half, top - half, right + half, bottom + half);
      }
    }
    TextRenderer font = MinecraftClient.getInstance().textRenderer;
    for (TablistSectionBox box : boxes) {
      box.renderBackground(context);
    }
    // one batch, otherwise every single text is its own draw call
    context.draw(
        () -> {
          for (TablistSectionBox box : boxes) {
            box.renderText(context, font);
          }
        });
  }

  private void drawFrame(DrawContext context, int x1, int y1, int x2, int y2) {
    Sprite sprite = MinecraftClient.getInstance().getGuiAtlasManager().getSprite(frame);
    int texW = sprite.getContents().getWidth();
    int texH = sprite.getContents().getHeight();
    int b = FRAME_BORDER;

    int[] xs = {x1, x1 + b, x2 - b, x2};
    int[] ys = {y1, y1 + b, y2 - b, y2};
    float[] us = {
      sprite.getMinU(),
      u(sprite, (float) b / texW),
      u(sprite, (float) (texW - b) / texW),
      sprite.getMaxU()
    };
    float[] vs = {
      sprite.getMinV(),
      v(sprite, (float) b / texH),
      v(sprite, (float) (texH - b) / texH),
      sprite.getMaxV()
    };

    RenderSystem.setShaderTexture(0, sprite.getAtlasId());
    RenderSystem.setShader(GameRenderer::getPositionTexProgram);
    RenderSystem.enableBlend();
    RenderSystem.defaultBlendFunc();
    Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
    BufferBuilder buffer = Tessellator.getInstance().getBuffer();
    buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 3; col++) {
        float qx1 = xs[col], qx2 = xs[col + 1], qy1 = ys[row], qy2 = ys[row + 1];
        float u1 = us[col], u2 = us[col + 1], v1 = vs[row], v2 = vs[row + 1];
        buffer.vertex(matrix, qx1, qy1, 0).texture(u1, v1).next();
        buffer.vertex(matrix, qx1, qy2, 0).texture(u1, v2).next();
        buffer.vertex(matrix, qx2, qy2, 0).texture(u2, v2).next();
        buffer.vertex(matrix, qx2, qy1, 0).texture(u2, v1).next();
      }
    }
    BufferRenderer.drawWithGlobalProgram(buffer.end());
    RenderSystem.disableBlend();
  }

  private static float u(Sprite sprite, float fraction) {
    return sprite.getMinU() + (sprite.getMaxU() - sprite.getMinU()) * fraction;
  }

  private static float v(Sprite sprite, float fraction) {
    return sprite.getMinV() + (sprite.getMaxV() - sprite.getMinV()) * fraction;
  }

  static @Nullable Identifier frameOf(TablistConfig settings) {
    if (settings.shardBasedFrame) {
      Identifier shardFrame = frameId(MonumentumApi.shards().context().shardId().name());
      if (Sprites.exists(shardFrame)) {
        return shardFrame;
      }
    }
    String style = settings.frameStyle.get();
    if (style.isBlank() || style.equalsIgnoreCase("none")) {
      return null;
    }
    Identifier styleFrame = frameId(style.toLowerCase(Locale.ROOT));
    return Sprites.exists(styleFrame) ? styleFrame : null;
  }

  private static Identifier frameId(String name) {
    return new Identifier(Monumentum.MOD_ID, "tablist/frame/" + name);
  }

  private static int shortest(int[] heights, int[] candidates) {
    int min = candidates[0];
    for (int c : candidates) {
      if (heights[c] < heights[min]) {
        min = c;
      }
    }
    return min;
  }

  static final class TablistSectionBox {
    final int[] allowed;
    final int width;
    final int height;
    int x;
    int y;

    private final List<TablistEntry> rows;
    @Nullable private final Text title;
    private final int titleColor;
    private final int background;
    private final int padding;
    private final int lineHeight;
    private final int perColumn;
    private final int titleHeight;
    private final int[] columnOffsets;
    private final boolean heads;

    TablistSectionBox(
        TablistSection section,
        TablistModel.TablistSectionRows content,
        @Nullable Text guildTag,
        TablistConfig settings,
        int[] allowed,
        TextRenderer font) {
      this.allowed = allowed;
      this.heads = section.hasPlayerHeads();
      this.background = settings.backgroundColor.toInt();
      this.padding = settings.boxPadding;
      this.lineHeight = settings.lineHeight;
      int columnGap = settings.columnGap;
      this.rows = visible(content.entries);

      Text guild = section == TablistSection.GUILD ? guildTag : null;
      this.title = title(section, content.entries.size(), guild);
      this.titleColor = titleColor(section, content, guild);

      this.perColumn = settings.maxEntriesPerColumn;
      int count = Math.max(1, (rows.size() + perColumn - 1) / perColumn);
      int[] columnWidths = new int[count];
      this.titleHeight = title == null ? 0 : font.fontHeight + TITLE_GAP;
      int headOffset = heads ? HEAD_OFFSET : 0;
      for (int i = 0; i < rows.size(); i++) {
        int column = i / perColumn;
        columnWidths[column] =
            Math.max(columnWidths[column], font.getWidth(rows.get(i).displayName()) + headOffset);
      }

      this.columnOffsets = new int[count];
      for (int i = 1; i < count; i++) {
        columnOffsets[i] = columnOffsets[i - 1] + columnWidths[i - 1] + columnGap;
      }

      int chrome = 2 * (INSET + padding);
      int titleWidth = title == null ? 0 : font.getWidth(title);
      if (rows.isEmpty()) {
        this.width = chrome + titleWidth;
        this.height = chrome + font.fontHeight;
      } else {
        int contentWidth = (count - 1) * columnGap;
        for (int w : columnWidths) {
          contentWidth += w;
        }
        int shown = Math.min(rows.size(), perColumn);
        this.width = chrome + Math.max(contentWidth, titleWidth);
        this.height =
            chrome + titleHeight + (shown - 1) * lineHeight + font.fontHeight;
      }
    }

    void renderBackground(DrawContext context) {
      context.getMatrices().push();
      try {
        context.getMatrices().translate(0, 0, Z);
        context.fill(x + INSET, y + INSET, x + width - INSET, y + height - INSET, background);
        for (int i = 0; heads && i < rows.size(); i++) {
          Identifier skin = rows.get(i).skin();
          if (skin != null) {
            drawFace(context, skin, rowX(i), rowY(i));
          }
        }
      } finally {
        context.getMatrices().pop();
      }
    }

    void renderText(DrawContext context, TextRenderer font) {
      context.getMatrices().push();
      try {
        context.getMatrices().translate(0, 0, Z);
        int left = x + INSET + padding;
        if (title != null) {
          context.drawText(font, title, left, y + INSET + padding, titleColor, true);
        }
        int headOffset = heads ? HEAD_OFFSET : 0;
        for (int i = 0; i < rows.size(); i++) {
          Text name = rows.get(i).displayName();
          context.drawText(
              font, name, rowX(i) + headOffset, rowY(i), Kaleidoscope.WHITE.argb(), true);
        }
      } finally {
        context.getMatrices().pop();
      }
    }

    private int rowX(int i) {
      return x + INSET + padding + columnOffsets[i / perColumn];
    }

    private int rowY(int i) {
      return y + INSET + padding + titleHeight + i % perColumn * lineHeight;
    }

    private static void drawFace(DrawContext context, Identifier skin, int x, int y) {
      context.drawTexture(skin, x, y, HEAD, HEAD, 8, 8, 8, 8, 64, 64);
      context.drawTexture(skin, x, y, HEAD, HEAD, 40, 8, 8, 8, 64, 64);
    }

    private static List<TablistEntry> visible(List<TablistEntry> entries) {
      int cap = MAX_ENTRIES - 1;
      List<TablistEntry> out = new ArrayList<>(Math.min(entries.size(), MAX_ENTRIES));
      int skipped = 0;
      for (TablistEntry entry : entries) {
        if (entry.displayName().getString().isBlank()) {
          continue;
        }
        if (out.size() >= cap) {
          skipped++;
        } else {
          out.add(entry);
        }
      }
      if (skipped > 0) {
        out.add(
            new TablistEntry(
                Text.literal("+" + skipped + " more").formatted(Formatting.GRAY), null));
      }
      return out;
    }

    private static @Nullable Text title(TablistSection section, int count, @Nullable Text guildTag) {
      if (section == TablistSection.PLAYERS) {
        return shardTitle(count);
      }
      if (guildTag != null) {
        return Text.literal(guildTag.getString() + " • " + count).setStyle(guildTag.getStyle());
      }
      if (section.title() == null) {
        return null;
      }
      Text title = Text.literal(section.title());
      return section.hasPlayerHeads() && section != TablistSection.PATREON_SHRINE ? title.copy().append(" • " + count) : title;
    }

    private static Text shardTitle(int count) {
      ShardContext context = MonumentumApi.shards().context();
      ShardId id = context.shardId();
      String instance = "(" + (id.hasInstance() ? id.instance() : 1) + ")";
      return TablistMosaic.shardEmoji(context.shard())
          .append(
              Text.literal(" " + context.shard().displayName() + " ")
                  .append(Text.literal(instance).formatted(Formatting.DARK_GRAY))
                  .append(" • " + count));
    }

    private static int titleColor(
        TablistSection section, TablistModel.TablistSectionRows content, @Nullable Text guildTag) {
      TextColor guildColor = guildTag == null ? null : guildTag.getStyle().getColor();
      if (guildColor != null) {
        return Kaleidoscope.withAlpha(guildColor.getRgb(), 0xFF);
      }
      Integer server = content.serverColor;
      return server != null ? server : section.titleColor();
    }
  }
}
