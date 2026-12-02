package io.max.monumentum.util.nbt;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;

public final class LoreHelper {
  private static final String DISPLAY = "display";
  private static final String LORE = "Lore";
  private static final String PLAIN = "plain";

  private LoreHelper() {}

  public static List<String> getLoreLines(NbtCompound root) {
    if (isSkinned(root)) return readDisplayLore(root);

    List<String> plain = readPlainLore(root);
    return plain.isEmpty() ? readDisplayLore(root) : plain;
  }

  private static List<String> readPlainLore(NbtCompound root) {
    if (!root.contains(PLAIN, NbtElement.COMPOUND_TYPE)) return List.of();

    NbtCompound plain = root.getCompound(PLAIN);
    if (!plain.contains(DISPLAY, NbtElement.COMPOUND_TYPE)) return List.of();

    NbtCompound display = plain.getCompound(DISPLAY);
    if (!display.contains(LORE, NbtElement.LIST_TYPE)) return List.of();

    return toStringList(display.getList(LORE, NbtElement.STRING_TYPE), false);
  }

  private static List<String> readDisplayLore(NbtCompound root) {
    if (!root.contains(DISPLAY, NbtElement.COMPOUND_TYPE)) return List.of();

    NbtCompound display = root.getCompound(DISPLAY);
    if (!display.contains(LORE, NbtElement.LIST_TYPE)) return List.of();

    return toStringList(display.getList(LORE, NbtElement.STRING_TYPE), true);
  }

  private static List<String> toStringList(NbtList list, boolean flatten) {
    List<String> out = new ArrayList<>(list.size());
    for (int i = 0; i < list.size(); i++) {
      String line = list.getString(i);
      out.add(flatten ? flattenJson(line) : line);
    }
    return out;
  }

  public static String flattenJson(String json) {
    try {
      StringBuilder builder = new StringBuilder();
      flattenElement(JsonParser.parseString(json), builder);
      return builder.toString();
    } catch (Exception ignored) {
      return json;
    }
  }

  private static void flattenElement(JsonElement element, StringBuilder builder) {
    if (element.isJsonPrimitive()) {
      builder.append(element.getAsString());
      return;
    }

    if (element.isJsonObject()) {
      JsonObject object = element.getAsJsonObject();
      JsonElement text = object.get("text");
      if (text != null && text.isJsonPrimitive()) builder.append(text.getAsString());

      JsonElement extra = object.get("extra");
      if (extra != null && extra.isJsonArray()) {
        for (JsonElement child : extra.getAsJsonArray()) flattenElement(child, builder);
      }
      return;
    }

    if (element.isJsonArray()) {
      for (JsonElement child : element.getAsJsonArray()) flattenElement(child, builder);
    }
  }

  public static boolean isSkinned(NbtCompound root) {
    if (!root.contains(DISPLAY, NbtElement.COMPOUND_TYPE)) return false;

    NbtCompound display = root.getCompound(DISPLAY);
    if (!display.contains(LORE, NbtElement.LIST_TYPE)) return false;

    NbtList lore = display.getList(LORE, NbtElement.STRING_TYPE);
    return !lore.isEmpty() && lore.getString(0).contains("Vanity skin:");
  }
}
