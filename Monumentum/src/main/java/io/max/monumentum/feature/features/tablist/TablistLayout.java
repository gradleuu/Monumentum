package io.max.monumentum.feature.features.tablist;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

final class TablistLayout {
  private static final int TOP = 10;
  private static final int FRAME_BORDER = 6;

  private final List<TablistBox> boxes = new ArrayList<>();
  private final int columns;
  private final int spacing;
  private final int screenWidth;
  private final int screenHeight;
  private final boolean backdrop;
  private final int backdropColor;
  private final int padding;
  @Nullable private final Identifier frame;

  private int bgMinX, bgMinY, bgMaxX, bgMaxY;
  private boolean hasBounds;

  TablistLayout(TablistOptions settings, int screenWidth, int screenHeight, @Nullable Identifier frame) {
    this.columns = Math.max(1, settings.columns);
    this.spacing = settings.boxSpacing;
    this.screenWidth = screenWidth;
    this.screenHeight = screenHeight;
    this.backdrop = settings.showBackdrop;
    this.backdropColor = settings.backdropColor;
    this.frame = frame;
    int backdropPadding = Math.max(0, settings.backdropPadding);
    this.padding = frame == null ? backdropPadding : Math.max(backdropPadding, FRAME_BORDER);
  }

  int columns() {
    return columns;
  }

  void add(TablistBox box) {
    boxes.add(box);
  }

  void arrange() {
    int top = TOP + padding;
    int[] heights = new int[columns];
    int[] widths = new int[columns];
    for (TablistBox box : boxes) {
      int column = shortest(heights, box.allowedColumns());
      widths[column] = Math.max(widths[column], box.width());
      heights[column] += box.height() + spacing;
    }

    int total = spacing * (columns - 1);
    for (int w : widths) {
      total += w;
    }
    int startX = (screenWidth - total) / 2;
    Arrays.fill(heights, top - TablistBox.FILL_INSET);

    int minX = Integer.MAX_VALUE;
    int maxX = Integer.MIN_VALUE;
    int bottom = top;
    for (TablistBox box : boxes) {
      int column = shortest(heights, box.allowedColumns());
      int x = startX;
      for (int j = 0; j < column; j++) {
        x += widths[j] + spacing;
      }
      int y = heights[column];
      box.moveTo(x, y);
      heights[column] += box.height() + spacing;

      minX = Math.min(minX, x + TablistBox.FILL_INSET);
      maxX = Math.max(maxX, x + box.width() - TablistBox.FILL_INSET);
      bottom = Math.max(bottom, y + box.height() - TablistBox.FILL_INSET);
    }

    hasBounds = minX <= maxX;
    bgMinX = minX;
    bgMaxX = maxX;
    bgMinY = top;
    bgMaxY = bottom;
  }

  void render(DrawContext context) {
    if (hasBounds) {
      int left = Math.max(0, bgMinX - padding);
      int top = Math.max(0, bgMinY - padding);
      int right = Math.min(screenWidth, bgMaxX + padding);
      int bottom = Math.min(screenHeight, bgMaxY + padding);
      if (backdrop) {
        context.fill(left, top, right, bottom, backdropColor);
      }
      if (frame != null) {
        drawFrame(
            context,
            left - FRAME_BORDER / 2,
            top - FRAME_BORDER / 2,
            right + FRAME_BORDER / 2,
            bottom + FRAME_BORDER / 2);
      }
    }
    TextRenderer font = MinecraftClient.getInstance().textRenderer;
    for (TablistBox box : boxes) {
      box.render(context, font);
    }
  }
  private void drawFrame(DrawContext context, int x1, int y1, int x2, int y2) {
    Sprite sprite = MinecraftClient.getInstance().getGuiAtlasManager().getSprite(frame);
    int texW = sprite.getContents().getWidth();
    int texH = sprite.getContents().getHeight();
    int b = FRAME_BORDER;

    int[] xs = {x1, x1 + b, x2 - b, x2};
    int[] ys = {y1, y1 + b, y2 - b, y2};
    float[] us = {
      sprite.getMinU(), u(sprite, (float) b / texW), u(sprite, (float) (texW - b) / texW), sprite.getMaxU()
    };
    float[] vs = {
      sprite.getMinV(), v(sprite, (float) b / texH), v(sprite, (float) (texH - b) / texH), sprite.getMaxV()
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

  private int shortest(int[] heights, int[] allowed) {
    if (allowed == null) {
      int min = 0;
      for (int c = 1; c < heights.length; c++) {
        if (heights[c] < heights[min]) {
          min = c;
        }
      }
      return min;
    }
    int min = allowed[0];
    for (int c : allowed) {
      if (heights[c] < heights[min]) {
        min = c;
      }
    }
    return min;
  }
}
