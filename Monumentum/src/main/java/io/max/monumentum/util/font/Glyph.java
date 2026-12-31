package io.max.monumentum.util.font;

import io.max.monumentum.Monumentum;
import io.max.monumentum.util.Kaleidoscope;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("NonAsciiCharacters")
public enum Glyph {
  MONUMENTUM_LOGO('\uEC00'),
  GLYPH_EC01('\uEC01'),
  DEBUG('\uEC02'),
  API('\uEC03'),
  GITHUB('\uEC04'),
  WEB('\uEC05'),
  GLYPH_EC06('\uEC06'),

  GLYPH_EC07('\uEC07'),
  GLYPH_EC08('\uEC08'),
  GLYPH_EC09('\uEC09'),
  GLYPH_EC0A('\uEC0A'),
  GLYPH_EC0B('\uEC0B'),
  GLYPH_EC0C('\uEC0C'),
  GLYPH_EC0D('\uEC0D'),

  CHEST('\uEC0E', Kaleidoscope.SUNFLOWER_YELLOW),
  SPAWNER('\uEC0F', Kaleidoscope.ROYAL_BLUE),
  HOURGLASS('\uEC10'),
  GLYPH_EC11('\uEC11'),
  MAP_MARKER('\uEC12'),
  MINIMAP('\uEC13'),
  DOOR('\uEC14'),

  CHARM_POWER('\uEC15'),
  TROPHY('\uEC16'),
  GLYPH_EC17('\uEC17'),
  GLYPH_EC18('\uEC18'),
  GLYPH_EC19('\uEC19'),
  GLYPH_EC1A('\uEC1A'),
  GLYPH_EC1B('\uEC1B'),

  SKULL('\uEC1C'),
  ANCHOR('\uEC1D'),
  RIFT('\uEC1E'),
  SPIDER('\uEC1F'),
  EMERALD('\uEC20'),
  TOTEM('\uEC21'),
  BEACON('\uEC22'),

  GLYPH_EC23('\uEC23'),
  GLYPH_EC24('\uEC24'),
  GLYPH_EC25('\uEC25'),
  GLYPH_EC26('\uEC26'),
  GLYPH_EC27('\uEC27'),
  GLYPH_EC28('\uEC28'),
  CLOCK('\uEC29'),

  BUST('\uEC2A'),
  SHINE('\uEC2B'),
  SHIELD('\uEC2C'),
  HAMMER('\uEC2D'),
  RHOMBUS('\uEC2E'),
  PATREON('\uEC2F'),
  GLYPH_EC30('\uEC30');

  private static final Identifier FONT_ID = new Identifier(Monumentum.MOD_ID, "custom");
  private static final String THIN_SPACE = " \u200D\u200D";
  private final char character;
  @Nullable private final TextColor defaultColor;

  public static Identifier customFont() {
    return FONT_ID;
  }

  public static MutableText thinSpace() {
    return Text.literal(THIN_SPACE).setStyle(Style.EMPTY.withFont(FONT_ID));
  }

  Glyph(char character) {
    this(character, (TextColor) null);
  }

  Glyph(char character, Kaleidoscope color) {
    this(character, TextColor.fromRgb(color.rgb()));
  }

  Glyph(char character, Formatting formatting) {
    this(character, TextColor.fromFormatting(formatting));
  }

  Glyph(char character, @Nullable TextColor defaultColor) {
    this.character = character;
    this.defaultColor = defaultColor;
  }

  /** Glyph with its default configured color */
  public MutableText get() {
    return text();
  }

  /**
   * @return Uncolored Glyph
   */
  public MutableText rawText() {
    return Text.literal(String.valueOf(character)).setStyle(Style.EMPTY.withFont(FONT_ID));
  }

  /**
   * @return Glyph with color of hex RGB integer
   * @param hexRgb RGB integer
   */
  public MutableText text(int hexRgb) {
    return Text.literal(String.valueOf(character))
        .setStyle(Style.EMPTY.withFont(FONT_ID).withColor(TextColor.fromRgb(hexRgb)));
  }

  public MutableText text(Kaleidoscope kaleidoscope) {
    return Text.literal(String.valueOf(character))
            .setStyle(Style.EMPTY.withFont(FONT_ID).withColor(TextColor.fromRgb(kaleidoscope.rgb())));
  }

  /**
   * @return Glyph overridden with a specific Formatting
   * @param formatting Formatting to override with
   */
  public MutableText text(Formatting formatting) {
    return Text.literal(String.valueOf(character))
        .setStyle(Style.EMPTY.withFont(FONT_ID).withColor(formatting));
  }

  public char getCharacter() {
    return character;
  }

  private MutableText text() {
    MutableText text =
        Text.literal(String.valueOf(character)).setStyle(Style.EMPTY.withFont(FONT_ID));
    if (defaultColor != null) {
      return text.styled(style -> style.withColor(defaultColor));
    }
    return text;
  }
}
