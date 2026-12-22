package io.max.monumentum.feature.features.bos;

import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import io.max.monumentum.util.Probe;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

@FeatureInfo(id = "spawn_egg_overlay")
@ItemTarget(material = "minecraft:written_book")
public final class BookOfSoulsItemOverlayFeature extends ItemOverlayFeature {
  private static final String TYPE_PREFIX = "Type:";
  private static final String NAME_PREFIX = "Book of Souls - ";

  @Override
  protected void render(DrawContext context, ItemStack stack, Probe item) {
    ItemStack egg = item.memo(this, BookOfSoulsItemOverlayFeature::egg);
    if (egg != null) {
      context.drawItem(egg, -4, -4);
    }
  }

  private static ItemStack egg(Probe item) {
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
