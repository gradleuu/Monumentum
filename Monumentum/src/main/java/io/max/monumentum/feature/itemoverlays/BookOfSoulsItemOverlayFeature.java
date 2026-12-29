package io.max.monumentum.feature.itemoverlays;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.ItemOverlayFeature;
import io.max.monumentum.feature.ItemTarget;
import io.max.monumentum.util.Anacosmia;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

@ItemTarget(material = "minecraft:written_book")
public final class BookOfSoulsItemOverlayFeature extends ItemOverlayFeature {
  private static final String TYPE_PREFIX = "Type:";
  private static final String NAME_PREFIX = "Book of Souls - ";

  public BookOfSoulsItemOverlayFeature() {
    super("spawn_egg_overlay", () -> Monumentum.CONFIG.items.spawnEggOverlay);
  }

  @Override
  protected void render(DrawContext context, ItemStack stack, Anacosmia item) {
    ItemStack egg = item.memo(this, BookOfSoulsItemOverlayFeature::egg);
    if (egg != null) {
      context.drawItem(egg, -4, -4);
    }
  }

  private static ItemStack egg(Anacosmia item) {
    String type =
        item.lore().stream()
            .map(String::trim)
            .filter(line -> line.startsWith(TYPE_PREFIX))
            .map(line -> line.substring(TYPE_PREFIX.length()).trim())
            .findFirst()
            .orElse(
                item.name().startsWith(NAME_PREFIX)
                    ? item.name().substring(NAME_PREFIX.length()).trim()
                    : "");
    Identifier id = Identifier.tryParse(type);
    EntityType<?> entity = id == null ? null : Registries.ENTITY_TYPE.getOrEmpty(id).orElse(null);
    if (entity == null) {
      return null;
    }
    Item egg =
        entity == EntityType.ARMOR_STAND ? Items.ARMOR_STAND : SpawnEggItem.forEntity(entity);
    return egg == null ? null : egg.getDefaultStack();
  }
}
