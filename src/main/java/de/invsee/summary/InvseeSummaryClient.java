package de.invsee.summary;

import de.invsee.summary.mixin.HandledScreenAccessor;
import de.invsee.summary.mixin.RecipeBookScreenAccessor;
import de.invsee.summary.mixin.RecipeBookWidgetAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.ingame.RecipeBookScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class InvseeSummaryClient implements ClientModInitializer {
	static KeyBinding openKey;
	static KeyBinding quickKey;
	static KeyBinding mateKey;
	static KeyBinding toggleKey;
	static KeyBinding freecamKey;

	@Override
	public void onInitializeClient() {
		KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("invseesummary", "main"));
		openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.invseesummary.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, category));
		quickKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.invseesummary.quick", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_X, category));
		mateKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.invseesummary.mate", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));
		toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.invseesummary.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));

		freecamKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.invseesummary.freecam", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));

		Updater.check();

		// Bambus-Stab auf dem Rücken (nur an der eigenen Figur)
		LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
			if (renderer instanceof PlayerEntityRenderer<?> player) helper.register(new BambooFeature(player));
		});

		// Items erst laden, wenn alle Mods ihre Items registriert haben
		boolean[] loaded = {false};
		// Erst im nächsten Tick öffnen, sonst landet der Buchstabe in der Suchleiste
		HandledScreen<?>[] pending = {null};
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (!loaded[0]) {
				SummaryConfig.load();
				loaded[0] = true;
			}
			EnemyGlow.tick(client);
			HitColor.tick(client);
			AutoSprint.tick(client);
			Freecam.tick(client);
			BlockView.tick(client);
			Cosmetics.tick(client);
			while (freecamKey.wasPressed()) {
				if (client.currentScreen == null) Freecam.toggle(client);
			}
			if (pending[0] != null) {
				if (client.currentScreen == pending[0]) client.setScreen(new MainMenuScreen(pending[0]));
				pending[0] = null;
			}
			while (quickKey.wasPressed()) {
				if (client.currentScreen == null) QuickInvsee.run(client);
			}
			while (mateKey.wasPressed()) {
				if (client.currentScreen == null) QuickInvsee.markMate(client);
			}
			while (toggleKey.wasPressed()) {
				if (client.currentScreen != null || client.player == null) continue;
				Settings.setBool("modEnabled", !Settings.active());
				client.player.sendMessage(Settings.t(Settings.active() ? "§aMod AN" : "§cMod AUS",
						Settings.active() ? "§aMod ON" : "§cMod OFF"), true);
			}
			while (openKey.wasPressed()) {
				if (client.currentScreen == null) client.setScreen(new MainMenuScreen(null));
			}
		});

		HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, Identifier.of("invseesummary", "locks"),
				(context, tickCounter) -> DropLock.drawHotbarLocks(context));

		HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, Identifier.of("invseesummary", "armor"),
				(context, tickCounter) -> ArmorWarning.hud(context));

		HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, Identifier.of("invseesummary", "counter"),
				(context, tickCounter) -> SummaryPanel.hud(context));

		// Eigenes Fadenkreuz ersetzt das von Minecraft, solange es eingeschaltet ist
		HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (context, tickCounter) -> {
			if (Settings.active() && Crosshair.on()) Crosshair.hud(context);
			else original.render(context, tickCounter);
		});

		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			// Schloss-Symbole in allen Inventar-Fenstern (nicht im Kreativmenü)
			if (screen instanceof HandledScreen<?> handled && !(screen instanceof CreativeInventoryScreen)) {
				ScreenEvents.afterRender(screen).register((s, context, mouseX, mouseY, delta) -> {
					HandledScreenAccessor gui = (HandledScreenAccessor) handled;
					DropLock.drawLocks(context, handled, gui.invsee$getX(), gui.invsee$getY());
				});
			}
			// Kisten und /invsee sowie das eigene Inventar
			if (!(screen instanceof GenericContainerScreen || screen instanceof InventoryScreen)) return;
			HandledScreen<?> container = (HandledScreen<?>) screen;
			SummaryPanel.openedAt = System.currentTimeMillis();
			if (container instanceof GenericContainerScreen) QuickInvsee.claim(container);

			ScreenKeyboardEvents.afterKeyPress(screen).register((s, input) -> {
				if (openKey.matchesKey(input) && !typing(container)) pending[0] = container;
				// Im per Taste geöffneten InvSee: nochmal drücken = nächster Spieler
				if (quickKey.matchesKey(input) && QuickInvsee.opened(container)) QuickInvsee.next(client);
				if (mateKey.matchesKey(input) && QuickInvsee.opened(container)) QuickInvsee.markViewed(client);
			});

			// Dasselbe für Maustasten; Links- und Rechtsklick bleiben fürs Inventar
			ScreenMouseEvents.allowMouseClick(screen).register((s, click) -> {
				if (click.button() < 2) return true;
				if (openKey.matchesMouse(click) && !typing(container)) pending[0] = container;
				if (quickKey.matchesMouse(click) && QuickInvsee.opened(container)) QuickInvsee.next(client);
				if (mateKey.matchesMouse(click) && QuickInvsee.opened(container)) QuickInvsee.markViewed(client);
				return true;
			});

			ScreenEvents.afterRender(screen).register((s, context, mouseX, mouseY, delta) -> {
				SummaryPanel.render(context, container);
				if (Settings.active() && QuickInvsee.opened(container)) {
					String hint = mateKey.isUnbound()
							? Settings.s("Dein Mate? Lege im Menü eine Mate-Taste fest.", "Your mate? Set a mate key in the menu.")
							: Settings.s("Dein Mate? Drück ", "Your mate? Press ") + mateKey.getBoundKeyLocalizedText().getString();
					context.drawText(client.textRenderer, Settings.lit(hint),
							(context.getScaledWindowWidth() - client.textRenderer.getWidth(Settings.lit(hint))) / 2, 6,
							0xFFFFD21E, true);
				}
			});
		});
	}

	/** Wird gerade in der Rezeptbuch-Suche geschrieben? Dann ist die Taste nur ein Buchstabe. */
	private static boolean typing(HandledScreen<?> screen) {
		if (!(screen instanceof RecipeBookScreen<?>)) return false;
		var book = ((RecipeBookScreenAccessor) screen).invsee$getRecipeBook();
		RecipeBookWidgetAccessor widget = (RecipeBookWidgetAccessor) book;
		if (!widget.invsee$isOpen()) return false;
		var field = widget.invsee$getSearchField();
		return field != null && field.isFocused();
	}
}
