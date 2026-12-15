package io.max.monumentum.feature.features.chat;

import io.max.monumentum.Monumentum;
import io.max.monumentum.config.options.ChannelShortcutsOptions;
import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.FeatureInfo;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.jetbrains.annotations.Nullable;

@FeatureInfo(id = "channel_shortcuts", options = ChannelShortcutsOptions.class)
public final class ChannelShortcutsFeature extends Feature {
  private static final Pattern SENT = Pattern.compile("c([0-9])");
  private static final Pattern TYPED = Pattern.compile("/c([0-9])");
  private static final Pattern JOINED = Pattern.compile("Joined channel (.+)\\.");
  private static final Pattern ASSIGNED = Pattern.compile("\\s*Set c([0-9]) to (.+)\\.");
  private static final long REPLY_WINDOW_MS = 3000;

  private record Pending(String digit, long sentAt) {}

  private static volatile ChannelShortcutsFeature instance;

  private final Deque<Pending> pending = new ArrayDeque<>();

  public static @Nullable String nameFor(String digit) {
    ChannelShortcutsFeature feature = instance;
    if (feature == null) {
      return null;
    }
    return feature.getOrDisableFeature(
        "lookup",
        null,
        () -> {
          String account = account();
          return account == null ? null : feature.lookup(account, digit);
        });
  }

  @Override
  protected void hook() {
    instance = this;
    ClientSendMessageEvents.COMMAND.register(
        command -> runOrDisableFeature("send", () -> onSent(command)));
    ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
      if (!overlay) {
        runOrDisableFeature("receive", () -> onReceived(message.getString()));
      }
    });
    ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
      if (screen instanceof ChatScreen chat) {
        ScreenEvents.afterRender(screen)
            .register((s, context, mouseX, mouseY, delta) ->
                runOrDisableFeature("render", () -> renderHint(chat, context)));
      }
    });
  }

  private void onSent(String command) {
    Matcher m = SENT.matcher(command);
    if (m.matches()) {
      pending.addLast(new Pending(m.group(1), System.currentTimeMillis()));
    }
  }

  private void onReceived(String message) {
    Matcher assigned = ASSIGNED.matcher(message);
    if (assigned.matches()) {
      remember(assigned.group(1), assigned.group(2));
      return;
    }
    Matcher m = JOINED.matcher(message);
    if (pending.isEmpty() || !m.matches()) {
      return;
    }
    long now = System.currentTimeMillis();
    while (!pending.isEmpty() && now - pending.peekFirst().sentAt() > REPLY_WINDOW_MS) {
      pending.pollFirst();
    }
    Pending p = pending.pollFirst();
    if (p != null) {
      remember(p.digit(), m.group(1));
    }
  }

  private void remember(String digit, String name) {
    String account = account();
    if (account == null || name.equals(lookup(account, digit))) {
      return;
    }
    Monumentum.CONFIG.edit(() -> {
      ChannelShortcutsOptions o = options();
      if (o.channels == null) {
        o.channels = new HashMap<>();
      }
      o.channels.computeIfAbsent(account, k -> new HashMap<>()).put(digit, name);
    });
  }

  private void renderHint(ChatScreen screen, DrawContext context) {
    TextFieldWidget field = screen.chatField;
    Matcher m = TYPED.matcher(field.getText());
    String account = account();
    if (!m.matches() || account == null) {
      return;
    }
    String name = lookup(account, m.group(1));
    Text hint =
        name == null
            ? Text.literal(" ?").formatted(Formatting.DARK_GRAY)
            : Text.literal(" " + name).formatted(Formatting.GRAY);
    TextRenderer font = MinecraftClient.getInstance().textRenderer;
    String drawn = field.getText() + (field.suggestion == null ? "" : field.suggestion);
    context.drawTextWithShadow(
        font, hint, field.getX() + font.getWidth(drawn), field.getY(), 0xFFFFFF);
  }

  private @Nullable String lookup(String account, String digit) {
    ChannelShortcutsOptions o = options();
    if (o.channels == null) {
      return null;
    }
    Map<String, String> forAccount = o.channels.get(account);
    return forAccount == null ? null : forAccount.get(digit);
  }

  private static @Nullable String account() {
    ClientPlayerEntity player = MinecraftClient.getInstance().player;
    return player == null ? null : player.getUuidAsString();
  }
}
