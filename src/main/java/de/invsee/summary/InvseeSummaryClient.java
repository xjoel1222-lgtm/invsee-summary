package de.invsee.summary;

import de.invsee.summary.mixin.HandledScreenAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class InvseeSummaryClient implements ClientModInitializer {
	static KeyBinding openKey;

	@Override
	public void onInitializeClient() {
		KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("invseesummary", "main"));
		openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.invseesummary.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, category));

		// Items erst laden, wenn alle Mods ihre Items registriert haben
		boolean[] loaded = {false};
		// Erst im nächsten Tick öffnen, sonst landet der Buchstabe in der Suchleiste
		HandledScreen<?>[] pending = {null};
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (!loaded[0]) {
				SummaryConfig.load();
				loaded[0] = true;
			}
			if (pending[0] != null) {
				if (client.currentScreen == pending[0]) client.setScreen(new MainMenuScreen(pending[0]));
				pending[0] = null;
			}
			while (openKey.wasPressed()) {
				if (client.currentScreen == null) client.setScreen(new MainMenuScreen(null));
			}
		});

		HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, Identifier.of("invseesummary", "locks"),
				(context, tickCounter) -> DropLock.drawHotbarLocks(context));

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

			Screens.getButtons(screen).add(ButtonWidget
					.builder(Settings.lit("Summary-Menü"), b -> client.setScreen(new MainMenuScreen(container)))
					.dimensions(4, 4, 90, 20)
					.build());

			ScreenKeyboardEvents.afterKeyPress(screen).register((s, input) -> {
				if (openKey.matchesKey(input)) pending[0] = container;
			});

			ScreenEvents.afterRender(screen).register((s, context, mouseX, mouseY, delta) ->
					SummaryPanel.render(context, container));
		});
	}
}
