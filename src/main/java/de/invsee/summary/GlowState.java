package de.invsee.summary;

/** Merkt sich im Render-Zustand, in welcher Farbe eine Figur gezeichnet wird. */
public interface GlowState {
	int invsee$getGlow();

	void invsee$setGlow(int color);

	/** true, wenn die Figur du selbst bist. */
	boolean invsee$isSelf();

	void invsee$setSelf(boolean self);
}
