package io.max.monumentum.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.MissingSprite;
import net.minecraft.util.Identifier;

public final class Sprites {
  private Sprites() {}

  public static boolean exists(Identifier sprite) {
    return !MinecraftClient.getInstance()
        .getGuiAtlasManager()
        .getSprite(sprite)
        .getContents()
        .getId()
        .equals(MissingSprite.getMissingSpriteId());
  }
}
