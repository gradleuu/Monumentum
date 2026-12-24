package io.max.monumentum.feature;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.Packet;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

public enum Trigger {
  START(Result.NONE),
  TICK(Result.NONE, ClientPlayerEntity.class),
  LEFT_GAME(Result.NONE),
  HUD_RENDER(Result.NONE, DrawContext.class, float.class),
  SCREEN_OPENED(Result.NONE, Screen.class),
  GAME_MESSAGE(Result.NONE, Text.class),
  COMMAND_SENT(Result.NONE, String.class),
  PACKET_SENT(Result.NONE, Packet.class),
  SLOT_CLICKED(Result.NONE, ScreenHandler.class, int.class, int.class, SlotActionType.class),
  CHAT_LINE(Result.CHAIN, Text.class),
  CHAT_CLEARED(Result.NONE),
  SUGGESTION_HINT(Result.FIRST, String.class),
  KEEP_ON_DROP(Result.ANY, ClientPlayerEntity.class),
  CROSSBOW_CHARGED(Result.ANY, ItemStack.class),
  PLACEMENT_PREVIEW(Result.FIRST, ItemStack.class),
  HIDE_ACTION_BAR(Result.ANY),
  HIDE_HELD_ITEM_TOOLTIP(Result.ANY),
  KEEP_THROWN(Result.ANY, ItemStack.class);

  enum Result {
    NONE,
    ANY,
    FIRST,
    CHAIN
  }

  final Result result;
  final Class<?>[] parameters;

  Trigger(Result result, Class<?>... parameters) {
    this.result = result;
    this.parameters = parameters;
  }
}
