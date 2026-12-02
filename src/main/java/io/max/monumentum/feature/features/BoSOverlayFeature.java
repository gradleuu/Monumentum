package io.max.monumentum.feature.features;

import com.google.common.collect.MapMaker;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

@FeatureInfo(id = "spawn_egg_overlay")
@ItemTarget(material = "minecraft:written_book")
public final class BoSOverlayFeature extends ItemOverlayFeature {
  private static final String TYPE_PREFIX = "Type:";
  private static final String NAME_PREFIX = "Book of Souls - ";

  private final Map<NbtCompound, ItemStack> cache = new MapMaker().weakKeys().makeMap();

  @Override
  protected void render(DrawContext context, ItemStack stack, NbtCompound tag) {
    ItemStack icon = cache.get(tag);
    if (icon == null) {
      icon = resolve(stack, tag);
      cache.put(tag, icon);
    }
    if (!icon.isEmpty()) {
      context.drawItem(icon, -4, -4);
    }
  }

  private static ItemStack resolve(ItemStack stack, NbtCompound tag) {
    String type = null;
    NbtList lore = tag.getCompound("display").getList("Lore", NbtElement.STRING_TYPE);
    for (int i = 0; i < lore.size() && type == null; i++) {
      try {
        String line = Text.Serialization.fromJson(lore.getString(i)).getString().trim();
        if (line.startsWith(TYPE_PREFIX)) {
          type = line.substring(TYPE_PREFIX.length()).trim();
        }
      } catch (RuntimeException ignored) {
        // Ignore malformed lore
      }
    }

    if (type == null) {
      String name = stack.getName().getString();
      if (!name.startsWith(NAME_PREFIX)) {
        return ItemStack.EMPTY;
      }
      type = name.substring(NAME_PREFIX.length()).trim();
    }

    Identifier id = Identifier.tryParse(type);
    if (id == null) {
      return ItemStack.EMPTY;
    }

    EntityType<?> entity = Registries.ENTITY_TYPE.getOrEmpty(id).orElse(null);
    Item item =
        entity == EntityType.ARMOR_STAND ? Items.ARMOR_STAND : SpawnEggItem.forEntity(entity);
    return item == null ? ItemStack.EMPTY : item.getDefaultStack();
  }
}
