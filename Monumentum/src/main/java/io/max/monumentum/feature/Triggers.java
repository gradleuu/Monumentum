package io.max.monumentum.feature;

import io.max.monumentum.util.Teal;
import java.lang.invoke.MethodType;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import org.jetbrains.annotations.Nullable;

public final class Triggers {
  private static final Map<Trigger, List<Binding>> BOUND = new EnumMap<>(Trigger.class);
  private static boolean inGame;

  private Triggers() {}

  public static void install() {
    ClientTickEvents.END_CLIENT_TICK.register(
        client -> {
          boolean nowInGame = client.player != null && client.world != null;
          if (inGame && !nowInGame) {
            fire(Trigger.LEFT_GAME);
          }
          inGame = nowInGame;
        });
    HudRenderCallback.EVENT.register(
        (context, tickDelta) -> fire(Trigger.HUD_RENDER, context, tickDelta));
    ScreenEvents.AFTER_INIT.register(
        (client, screen, width, height) -> fire(Trigger.SCREEN_OPENED, screen));
    ClientReceiveMessageEvents.GAME.register(
        (message, overlay) -> {
          if (!overlay) {
            fire(Trigger.GAME_MESSAGE, message);
          }
        });
    ClientSendMessageEvents.COMMAND.register(command -> fire(Trigger.COMMAND_SENT, command));
  }

  public static void fire(Trigger trigger, Object... args) {
    for (Binding binding : bound(trigger)) {
      binding.call(args);
    }
  }

  public static boolean any(Trigger trigger, Object... args) {
    boolean any = false;
    for (Binding binding : bound(trigger)) {
      any |= Boolean.TRUE.equals(binding.call(args));
    }
    return any;
  }

  @Nullable
  @SuppressWarnings("unchecked")
  public static <T> T first(Trigger trigger, Object... args) {
    for (Binding binding : bound(trigger)) {
      Object result = binding.call(args);
      if (result != null) {
        return (T) result;
      }
    }
    return null;
  }

  @SuppressWarnings("unchecked")
  public static <T> T chain(Trigger trigger, T value) {
    for (Binding binding : bound(trigger)) {
      Object result = binding.call(value);
      if (result != null) {
        value = (T) result;
      }
    }
    return value;
  }

  static void bind(Feature feature) {
    for (Class<?> type = feature.getClass(); type != Feature.class; type = type.getSuperclass()) {
      for (Method method : type.getDeclaredMethods()) {
        On on = method.getAnnotation(On.class);
        if (on == null) {
          continue;
        }
        Binding binding = new Binding(feature, method, on.value());
        switch (on.value()) {
          case START -> binding.start();
          case TICK -> Teal.everyNTicks(on.every(), binding::call);
          default -> BOUND.computeIfAbsent(on.value(), t -> new ArrayList<>()).add(binding);
        }
      }
    }
  }

  private static List<Binding> bound(Trigger trigger) {
    return BOUND.getOrDefault(trigger, List.of());
  }

  private static final class Binding {
    private final Feature feature;
    private final Method method;
    private final Class<?>[] accepted;

    Binding(Feature feature, Method method, Trigger trigger) {
      this.feature = feature;
      this.method = method;
      this.accepted = method.getParameterTypes();
      String name = feature.getClass().getSimpleName() + "." + method.getName();
      if (accepted.length != trigger.parameters.length) {
        throw new IllegalStateException(name + " needs " + trigger.parameters.length + " parameters");
      }
      for (int i = 0; i < accepted.length; i++) {
        if (!trigger.parameters[i].isAssignableFrom(accepted[i])) {
          throw new IllegalStateException(name + " can't take " + trigger.parameters[i].getName());
        }
        accepted[i] = boxed(accepted[i]);
      }
      Class<?> returned = method.getReturnType();
      boolean fits =
          switch (trigger.result) {
            case NONE -> returned == void.class;
            case ANY -> returned == boolean.class;
            case FIRST -> !returned.isPrimitive();
            case CHAIN -> returned == trigger.parameters[0];
          };
      if (!fits) {
        throw new IllegalStateException(name + " has the wrong return type for " + trigger);
      }
      method.setAccessible(true);
    }

    // hot path: runs for every frame and packet, so no lambdas here
    @Nullable
    Object call(Object... args) {
      if (!feature.isTurnedOnAndNotBroken()) {
        return null;
      }
      for (int i = 0; i < accepted.length; i++) {
        if (!accepted[i].isInstance(args[i])) {
          return null;
        }
      }
      try {
        return invoke(args);
      } catch (RuntimeException e) {
        feature.disable(method.getName(), e);
        return null;
      }
    }

    // runs even when the feature is off, so that it still works when turned on later
    void start() {
      try {
        invoke();
      } catch (RuntimeException e) {
        feature.disable(method.getName(), e);
      }
    }

    private Object invoke(Object... args) {
      try {
        return method.invoke(feature, args);
      } catch (InvocationTargetException e) {
        if (e.getCause() instanceof RuntimeException cause) {
          throw cause;
        }
        if (e.getCause() instanceof Error cause) {
          throw cause;
        }
        throw new IllegalStateException(e.getCause());
      } catch (IllegalAccessException e) {
        throw new IllegalStateException(e);
      }
    }

    private static Class<?> boxed(Class<?> type) {
      return MethodType.methodType(type).wrap().returnType();
    }
  }
}
