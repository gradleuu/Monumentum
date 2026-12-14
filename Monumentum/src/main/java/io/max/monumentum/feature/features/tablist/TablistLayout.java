package io.max.monumentum.feature.features.tablist;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.client.MinecraftClient;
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

  private final List<TablistBox> boxes;
  private final int columns;
  private final int spacing;
  private final int screenWidth;
  private final int screenHeight;

  private boolean backdropEnabled = false;
  private int backdropColor = 0x80000000;
  private int backdropPadding = -3;
  @Nullable private Identifier frame;

  private int bgMinX, bgMinY, bgMaxX, bgMaxY;
  private boolean hasBackdropBounds;

  TablistLayout(int columns, int spacing, int screenWidth, int screenHeight) {
    this.boxes = new ArrayList<>();
    this.columns = columns;
    this.spacing = spacing;
    this.screenWidth = screenWidth;
    this.screenHeight = screenHeight;
  }

  void setBackdrop(boolean enabled, int color, int padding) {
    this.backdropEnabled = enabled;
    this.backdropColor = color;
    this.backdropPadding = Math.max(0, padding);
  }

  void setFrame(@Nullable Identifier frame) {
    this.frame = frame;
  }

  private int padding() {
    return frame == null ? backdropPadding : Math.max(backdropPadding, FRAME_BORDER);
  }

  void addBox(TablistBox box) {
    boxes.add(box);
  }

  void calculateLayout() {
    List<TablistBox> active = getActiveBoxes();
    int top = TOP + padding();

    int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
    int bottom = top;

    if (!active.isEmpty()) {
      int[] colHeights = new int[columns];
      int[] colWidths = new int[columns];

      for (TablistBox box : active) {
        int col = getShortestColumn(colHeights, box.getAllowedColumns());
        colWidths[col] = Math.max(colWidths[col], box.getWidth());
        colHeights[col] += box.getHeight() + spacing;
      }

      int startX = (screenWidth - getTotalWidth(colWidths)) / 2;
      for (int i = 0; i < columns; i++) {
        colHeights[i] = top - TablistBox.FILL_INSET;
      }

      for (TablistBox box : active) {
        int col = getShortestColumn(colHeights, box.getAllowedColumns());

        int x = startX;
        for (int j = 0; j < col; j++) {
          x += colWidths[j] + spacing;
        }

        int y = colHeights[col];
        box.setPosition(x, y);
        colHeights[col] += box.getHeight() + spacing;

        minX = Math.min(minX, x + TablistBox.FILL_INSET);
        maxX = Math.max(maxX, x + box.getWidth() - TablistBox.FILL_INSET);
        bottom = Math.max(bottom, y + box.getHeight() - TablistBox.FILL_INSET);
      }
    }

    hasBackdropBounds = minX <= maxX;
    if (hasBackdropBounds) {
      bgMinX = minX;
      bgMaxX = maxX;
      bgMinY = top;
      bgMaxY = bottom;
    }
  }

  private int getTotalWidth(int[] colWidths) {
    int total = 0;
    for (int w : colWidths) {
      total += w;
    }
    total += spacing * (colWidths.length - 1);
    return total;
  }

  void render(DrawContext context) {
    if (hasBackdropBounds) {
      int padding = padding();
      int left = Math.max(0, bgMinX - padding);
      int top = Math.max(0, bgMinY - padding);
      int right = Math.min(screenWidth, bgMaxX + padding);
      int bottom = Math.min(screenHeight, bgMaxY + padding);
      if (backdropEnabled) {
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
    for (TablistBox box : getActiveBoxes()) {
      box.render(context);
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

  private int getShortestColumn(int[] colHeights, List<Integer> allowed) {
    List<Integer> candidates =
        allowed != null ? allowed : IntStream.range(0, colHeights.length).boxed().toList();
    int minCol = candidates.get(0);
    for (int c : candidates) {
      if (colHeights[c] < colHeights[minCol]) {
        minCol = c;
      }
    }
    return minCol;
  }

  private List<TablistBox> getActiveBoxes() {
    return boxes.stream().filter(box -> !box.getSection().isEmpty()).toList();
  }
}
