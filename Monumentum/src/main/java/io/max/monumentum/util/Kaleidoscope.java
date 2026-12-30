package io.max.monumentum.util;

import net.minecraft.text.Style;
import net.minecraft.text.TextColor;

import java.util.Arrays;
import java.util.Optional;

public enum Kaleidoscope {
  CRIMSON_RED(0xDC143C),
  RED(0xFF5555),
  SCARLET(0xF9361E),
  CORAL_RED(0xD35C56),
  BRICK_RED(0x971607),

  ORANGE(0xEB7114),
  SALMON(0xEB895B),
  AMBER(0xE49B20),
  GOLD(0xFFAA00),

  HONEY_YELLOW(0xFFC300),
  SUNFLOWER_YELLOW(0xF1C40F),
  GOLDEN_YELLOW(0xFFD700),
  PALE_YELLOW(0xFFFA75),
  YELLOW(0xFFFF55),

  GREEN(0x55FF55),
  SOFT_GREEN(0x79EF61),
  SAGE_GREEN(0x70BC6D),
  EMERALD_GREEN(0x00A735),

  TURQUOISE(0x2CBAA8),
  AQUAMARINE(0x28FACC),
  AQUA(0x55FFFF),
  DARK_AQUA(0x00AAAA),

  SKY_BLUE(0x88CCFF),
  ROYAL_BLUE(0x3874FF),
  STEEL_BLUE(0x305070),
  NAVY_BLUE(0x213448),

  LAVENDER(0x9374FF),
  VIVID_PURPLE(0xAA00FF),
  LILAC(0xC8A2C8),
  BERRY(0x802C62),
  PLUM(0x703663),

  LIGHT_GREY(0xCCCCCC),
  MIST_GREY(0xAABBCC),
  BLUE_GREY(0xACBAC4),
  GREY(0xAAAAAA),
  DARK_GREY(0x444444),

  BLACK(0x000000, 0xFF),
  BLACK_TRANSPARENT(0x000, 0x00),
  WHITE(0xFFFFFF, 0xFF),
  WHITE_TRANSPARENT(0xFFFFFF, 0x00);

  private final int rgb;
  private final int alpha;

  Kaleidoscope(int rgb) {
    this(rgb, 0xFF);
  }

  Kaleidoscope(int rgb, int alpha) {
    this.rgb = rgb & 0xFFFFFF;
    this.alpha = alpha & 0xFF;
  }

  public int rgb() {
    return rgb;
  }

  public int argb() {
    return argb(alpha);
  }

  public int argb(int alpha) {
    return ((alpha & 0xFF) << 24) | rgb;
  }

  public int red() {
    return (rgb >> 16) & 0xFF;
  }

  public int green() {
    return (rgb >> 8) & 0xFF;
  }

  public int blue() {
    return rgb & 0xFF;
  }

  public String hex() {
    return String.format("#%06X", rgb);
  }

  public static Optional<Kaleidoscope> fromRgb(int rgb) {
    int normalized = rgb & 0xFFFFFF;

    return Arrays.stream(values()).filter(color -> color.rgb == normalized).findFirst();
  }

  public static int blend(int start, int end, float progress) {
    float t = Math.max(0.0F, Math.min(1.0F, progress));

    int red = interpolate((start >> 16) & 0xFF, (end >> 16) & 0xFF, t);
    int green = interpolate((start >> 8) & 0xFF, (end >> 8) & 0xFF, t);
    int blue = interpolate(start & 0xFF, end & 0xFF, t);

    return (red << 16) | (green << 8) | blue;
  }

  public static int blendArgb(Kaleidoscope start, Kaleidoscope end, float progress) {
    float t = Math.max(0.0F, Math.min(1.0F, progress));

    int rgb = blend(start.rgb, end.rgb, t);
    int blendedAlpha = interpolate(start.alpha, end.alpha, t);

    return ((blendedAlpha & 0xFF) << 24) | rgb;
  }

  public static int blend(Kaleidoscope start, Kaleidoscope end, float progress) {
    return blend(start.rgb, end.rgb, progress);
  }

  private static int interpolate(int start, int end, float progress) {
    return Math.round(start + (end - start) * progress);
  }

  public static int withAlpha(int rgb, int alpha) {
    return ((alpha & 0xFF) << 24) | (rgb & 0xFFFFFF);
  }

  public static Style style(int argb) {
    return Style.EMPTY.withColor(TextColor.fromRgb(argb & 0xFFFFFF));
  }

  public static Style style(Kaleidoscope kaleidoscopeColor) {
    return Style.EMPTY.withColor(TextColor.fromRgb(kaleidoscopeColor.rgb & 0xFFFFFF));
  }
}
