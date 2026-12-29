package io.max.monumentum.util;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.regex.Pattern;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

public final class Anacosmia {
  private static final String MONUMENTA = "Monumenta";
  private static final String DISPLAY = "display";
  private static final String LORE = "Lore";
  private static final String VANITY_SKIN = "Vanity skin:";
  private static final Pattern ROMAN =
      Pattern.compile("M{0,3}(CM|CD|D?C{0,3})(XC|XL|L?X{0,3})(IX|IV|V?I{0,3})");
  private static final List<String> CHARM_RARITIES =
      List.of("common", "uncommon", "rare", "epic", "legendary");
  private static final Object NULL = new Object();

  // weakKeys only makes the lookup go by identity. Anacosmia holds its own tag, so the garbage
  // collector can never free an entry by itself: the limits are what empties the cache.
  private static final Cache<NbtCompound, Anacosmia> CACHE =
      CacheBuilder.newBuilder()
          .weakKeys()
          .maximumSize(2048)
          .expireAfterAccess(1, TimeUnit.MINUTES)
          .build();
  private static final Anacosmia BLANK = new Anacosmia(new NbtCompound());

  private final NbtCompound root;
  private final Map<Object, Object> memos = new ConcurrentHashMap<>();

  private @Nullable String name;
  private @Nullable List<String> lore;
  private @Nullable String tier;
  private @Nullable Map<String, Integer> enchantments;

  private Anacosmia(NbtCompound root) {
    this.root = root;
  }

  public static Anacosmia of(ItemStack stack) {
    return stack.isEmpty() ? BLANK : of(stack.getNbt());
  }

  public static boolean isShulker(ItemStack stack) {
    return stack.getItem() instanceof BlockItem item && item.getBlock() instanceof ShulkerBoxBlock;
  }

  public static Anacosmia of(@Nullable NbtCompound tag) {
    if (tag == null) {
      return BLANK;
    }
    Anacosmia anacosmia = CACHE.getIfPresent(tag);
    if (anacosmia == null) {
      anacosmia = new Anacosmia(tag);
      CACHE.put(tag, anacosmia);
    }
    return anacosmia;
  }

  public NbtCompound monumenta() {
    return at(MONUMENTA);
  }

  public NbtCompound playerModified() {
    return at(MONUMENTA, "PlayerModified");
  }

  public NbtCompound at(String... path) {
    NbtCompound current = root;
    for (String key : path) {
      if (!current.contains(key, NbtElement.COMPOUND_TYPE)) {
        return new NbtCompound();
      }
      current = current.getCompound(key);
    }
    return current;
  }

  public boolean has(String... path) {
    NbtCompound current = root;
    for (String key : path) {
      if (!current.contains(key, NbtElement.COMPOUND_TYPE)) {
        return false;
      }
      current = current.getCompound(key);
    }
    return true;
  }

  public boolean isSkinned() {
    NbtList lore = displayLore();
    return !lore.isEmpty() && lore.getString(0).contains(VANITY_SKIN);
  }

  public String name() {
    String value = name;
    if (value == null) {
      value = plain(root.getCompound(DISPLAY).getString("Name"));
      name = value;
    }
    return value;
  }

  public List<String> lore() {
    List<String> value = lore;
    if (value == null) {
      value = readLore();
      lore = value;
    }
    return value;
  }

  private List<String> readLore() {
    if (!isSkinned()) {
      NbtCompound plainDisplay = at("plain", DISPLAY);
      if (plainDisplay.contains(LORE, NbtElement.LIST_TYPE)) {
        NbtList list = plainDisplay.getList(LORE, NbtElement.STRING_TYPE);
        if (!list.isEmpty()) {
          List<String> out = new ArrayList<>(list.size());
          for (int i = 0; i < list.size(); i++) {
            out.add(list.getString(i));
          }
          return Collections.unmodifiableList(out);
        }
      }
    }
    NbtList list = displayLore();
    List<String> out = new ArrayList<>(list.size());
    for (int i = 0; i < list.size(); i++) {
      out.add(plain(list.getString(i)));
    }
    return Collections.unmodifiableList(out);
  }

  private NbtList displayLore() {
    NbtCompound display = root.getCompound(DISPLAY);
    return display.contains(LORE, NbtElement.LIST_TYPE)
        ? display.getList(LORE, NbtElement.STRING_TYPE)
        : new NbtList();
  }

  private static String plain(String json) {
    if (json.isEmpty()) {
      return json;
    }
    try {
      Text text = Text.Serialization.fromJson(json);
      return text == null ? "" : text.getString();
    } catch (RuntimeException notJson) {
      return json;
    }
  }

  public String tier() {
    String value = tier;
    if (value == null) {
      value = readTier();
      tier = value;
    }
    return value;
  }

  private String readTier() {
    NbtCompound monumenta = monumenta();
    String tier = isSkinned() ? "" : monumenta.getString("Tier");
    if (tier.equals("zenithcharm")) {
      int rarity = playerModified().getInt("DEPTHS_CHARM_RARITY");
      if (rarity >= 1 && rarity <= CHARM_RARITIES.size()) {
        tier = CHARM_RARITIES.get(rarity - 1);
      }
    }
    if (!tier.isEmpty() && !tier.equals("zenithcharm")) {
      return tier;
    }
    String value = null;
    for (String line : lore()) {
      if (line.startsWith("When ")) {
        break;
      }
      int colon = line.indexOf(" : ");
      if (colon < 0 || line.startsWith(VANITY_SKIN)) {
        continue;
      }
      if (line.startsWith("Charm Power")) {
        value = line.substring(line.lastIndexOf('-') + 1).trim();
        break;
      }
      if (value == null) {
        value = line.substring(colon + 3).trim();
      }
    }
    if (value == null) {
      return tier;
    }
    int paren = value.indexOf('(');
    if (paren >= 0) {
      value = value.substring(0, paren).trim();
    }
    if (value.startsWith("Tier ")) {
      int level = roman(value.substring(5).trim());
      return level > 0 ? String.valueOf(level) : tier;
    }
    return value.isEmpty() ? tier : value.toLowerCase(Locale.ROOT).replace(' ', '_');
  }

  public int charmPower() {
    if (isSkinned()) {
      return 0;
    }
    NbtCompound monumenta = monumenta();
    return monumenta.contains("CharmPower", NbtElement.NUMBER_TYPE)
        ? monumenta.getInt("CharmPower")
        : 0;
  }

  public Map<String, Integer> enchantments() {
    Map<String, Integer> value = enchantments;
    if (value == null) {
      value = readEnchantments();
      enchantments = value;
    }
    return value;
  }

  public int level(String enchantment) {
    return enchantments().getOrDefault(enchantment, 0);
  }

  private Map<String, Integer> readEnchantments() {
    if (root.isEmpty()) {
      return Map.of();
    }
    Map<String, Integer> out = new HashMap<>();
    NbtCompound stored = at(MONUMENTA, "Stock", "Enchantments");
    for (String key : stored.getKeys()) {
      NbtCompound enchantment = stored.getCompound(key);
      if (enchantment.contains("Level", NbtElement.NUMBER_TYPE)) {
        int level = enchantment.getInt("Level");
        if (level > 0) {
          out.put(key, level);
        }
      }
    }
    for (String raw : lore()) {
      String line = raw.trim();
      if (line.isEmpty() || startsDescription(line)) {
        break;
      }
      if (!line.startsWith(VANITY_SKIN)) {
        parseEnchantment(line, out);
      }
    }
    return Map.copyOf(out);
  }

  private static void parseEnchantment(String line, Map<String, Integer> out) {
    int details = line.indexOf('(');
    if (details >= 0) {
      line = line.substring(0, details).trim();
    }
    line = line.replaceAll("[^a-zA-Z0-9 ]+$", "").trim();
    if (line.isEmpty()) {
      return;
    }
    int lastSpace = line.lastIndexOf(' ');
    if (lastSpace < 0) {
      out.putIfAbsent(line, 1);
      return;
    }
    String last = line.substring(lastSpace + 1);
    if (!last.matches("[IVXLCDM]+")) {
      out.putIfAbsent(line, 1);
      return;
    }
    int level = roman(last);
    String name = line.substring(0, lastSpace).trim();
    if (level > 0 && !name.isEmpty()) {
      out.putIfAbsent(name, level);
    }
  }

  private static boolean startsDescription(String line) {
    return line.regionMatches(true, 0, "Architect's", 0, "Architect's".length())
        || line.regionMatches(true, 0, "When ", 0, "When ".length());
  }

  private static int roman(@Nullable String numeral) {
    if (numeral == null || numeral.isEmpty()) {
      return 0;
    }
    String upper = numeral.toUpperCase(Locale.ROOT);
    if (!ROMAN.matcher(upper).matches()) {
      return 0;
    }
    int total = 0;
    int previous = 0;
    for (int i = upper.length() - 1; i >= 0; i--) {
      int value =
          switch (upper.charAt(i)) {
            case 'I' -> 1;
            case 'V' -> 5;
            case 'X' -> 10;
            case 'L' -> 50;
            case 'C' -> 100;
            case 'D' -> 500;
            case 'M' -> 1000;
            default -> 0;
          };
      total += value < previous ? -value : value;
      previous = value;
    }
    return total;
  }

  @Nullable
  public <T> T memo(Object key, Function<Anacosmia, T> derive) {
    if (this == BLANK) {
      return derive.apply(this);
    }
    Object cached = memos.get(key);
    if (cached == null) {
      T computed = derive.apply(this);
      Object raced = memos.putIfAbsent(key, computed == null ? NULL : computed);
      cached = raced != null ? raced : computed == null ? NULL : computed;
    }
    @SuppressWarnings("unchecked")
    T value = cached == NULL ? null : (T) cached;
    return value;
  }
}
