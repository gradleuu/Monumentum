package io.max.monumentum.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public interface HudWidget {
	Identifier id();

	String editorLabel();

	boolean isTurnedOn();

	void setTurnedOn(boolean turnedOn);

	boolean isVisibleNow();

	void refresh();

	int width();

	int height();

	void render(DrawContext context, int left, int top);

	HudPosition position();

	/** Takes effect at once, but is not written to disk until {@code Monumentum.CONFIG.save()}. */
	void setPosition(HudPosition position);

	void setRedrawRequest(Runnable redrawRequest);
}
