package io.max.monumentum.util.nbt;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;

public final class MonumentaEnchantmentParser {
  private static final Pattern ROMAN_NUMERAL =
      Pattern.compile("M{0,3}(CM|CD|D?C{0,3})(XC|XL|L?X{0,3})(IX|IV|V?I{0,3})");

  private MonumentaEnchantmentParser() {}

  public static Map<String, Integer> parse(ItemStack stack) {
    if (stack.isEmpty()) return Map.of();

    NbtCompound root = stack.getNbt();
    if (root == null) return Map.of();

    Map<String, Integer> enchantments = new HashMap<>();
    parseStructuredEnchantments(root, enchantments);
    parseLoreEnchantments(root, enchantments);

    return Map.copyOf(enchantments);
  }

  public static int getLevel(ItemStack stack, String enchantment) {
    if (stack.isEmpty()) return 0;

    NbtCompound root = stack.getNbt();
    if (root == null) return 0;

    int storedLevel = getStructuredLevel(root, enchantment);
    if (storedLevel > 0) return storedLevel;

    return getLoreLevel(root, enchantment);
  }

  public static int parseRomanLevel(String numeral) {
    if (numeral == null || numeral.isEmpty()) return 0;

    String roman = numeral.toUpperCase(Locale.ROOT);
    if (!ROMAN_NUMERAL.matcher(roman).matches()) return 0;

    int total = 0;
    int previous = 0;

    for (int i = roman.length() - 1; i >= 0; i--) {
      int value = switch (roman.charAt(i)) {
        case 'I' -> 1;
        case 'V' -> 5;
        case 'X' -> 10;
        case 'L' -> 50;
        case 'C' -> 100;
        case 'D' -> 500;
        case 'M' -> 1000;
        default -> 0;
      };

      if (value < previous) total -= value;
      else total += value;
      previous = value;
    }

    return total;
  }

  private static void parseStructuredEnchantments(
      NbtCompound root, Map<String, Integer> enchantments) {
    NbtCompound storedEnchantments = getStoredEnchantments(root);
    if (storedEnchantments == null) return;

    for (String name : storedEnchantments.getKeys()) {
      if (!storedEnchantments.contains(name, NbtElement.COMPOUND_TYPE)) continue;

      NbtCompound enchantment = storedEnchantments.getCompound(name);
      if (!enchantment.contains("Level", NbtElement.NUMBER_TYPE)) continue;

      int level = enchantment.getInt("Level");
      if (level > 0) enchantments.put(name, level);
    }
  }

  private static int getStructuredLevel(NbtCompound root, String name) {
    NbtCompound storedEnchantments = getStoredEnchantments(root);
    if (storedEnchantments == null
        || !storedEnchantments.contains(name, NbtElement.COMPOUND_TYPE)) return 0;

    NbtCompound enchantment = storedEnchantments.getCompound(name);
    if (!enchantment.contains("Level", NbtElement.NUMBER_TYPE)) return 0;

    return Math.max(0, enchantment.getInt("Level"));
  }

  private static NbtCompound getStoredEnchantments(NbtCompound root) {
    if (!root.contains("Monumenta", NbtElement.COMPOUND_TYPE)) return null;

    NbtCompound monumenta = root.getCompound("Monumenta");
    if (!monumenta.contains("Stock", NbtElement.COMPOUND_TYPE)) return null;

    NbtCompound stock = monumenta.getCompound("Stock");
    if (!stock.contains("Enchantments", NbtElement.COMPOUND_TYPE)) return null;

    return stock.getCompound("Enchantments");
  }

  private static void parseLoreEnchantments(
      NbtCompound root, Map<String, Integer> enchantments) {
    for (String rawLine : LoreHelper.getLoreLines(root)) {
      String line = LoreHelper.flattenJson(rawLine).trim();
      if (line.isEmpty() || startsLoreDescription(line)) break;
      if (line.startsWith("Vanity skin:")) continue;

      ParsedLoreEnchantment parsed = parseLoreLine(line);
      if (parsed != null) enchantments.putIfAbsent(parsed.name(), parsed.level());
    }
  }

  private static int getLoreLevel(NbtCompound root, String enchantment) {
    for (String rawLine : LoreHelper.getLoreLines(root)) {
      String line = LoreHelper.flattenJson(rawLine).trim();
      if (line.isEmpty() || startsLoreDescription(line)) break;
      if (line.startsWith("Vanity skin:")) continue;

      ParsedLoreEnchantment parsed = parseLoreLine(line);
      if (parsed != null && parsed.name().equals(enchantment)) return parsed.level();
    }

    return 0;
  }

  private static ParsedLoreEnchantment parseLoreLine(String line) {
    int detailsIndex = line.indexOf('(');
    if (detailsIndex >= 0) line = line.substring(0, detailsIndex).trim();
    line = line.replaceAll("[^a-zA-Z0-9 ]+$", "").trim();
    if (line.isEmpty()) return null;

    int lastSpace = line.lastIndexOf(' ');
    if (lastSpace < 0) return new ParsedLoreEnchantment(line, 1);

    String lastToken = line.substring(lastSpace + 1).trim();
    if (lastToken.matches("[IVXLCDM]+")) {
      int level = parseRomanLevel(lastToken);
      if (level <= 0) return null;

      String name = line.substring(0, lastSpace).trim();
      return name.isEmpty() ? null : new ParsedLoreEnchantment(name, level);
    }

    return new ParsedLoreEnchantment(line, 1);
  }

  private record ParsedLoreEnchantment(String name, int level) {}

  private static boolean startsLoreDescription(String line) {
    return line.regionMatches(true, 0, "Architect's", 0, "Architect's".length())
        || line.regionMatches(true, 0, "When ", 0, "When ".length());
  }
}
