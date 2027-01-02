package de.invsee.summary;

import de.invsee.summary.mixin.LivingEntityAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.TintedParticleEffect;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.UUID;

/**
 * Färbt andere Spieler ein, die man ohnehin sieht (kein Leuchten durch Wände):
 * blau bei Turtle Master, gold nach einem verzauberten goldenen Apfel.
 */
public final class EnemyGlow {
	private static final int BLUE = 0xFF3C7CFF;
	private static final int GOLD = 0xFFFFC928;
	private static final int EAT_TICKS = 30; // Essen dauert 32 Ticks, etwas Spielraum wegen Lag

	private static final Map<UUID, Integer> EATING = new HashMap<>();
	private static final Set<UUID> GAPPLE_TRACKED = new HashSet<>();
	private static final Map<UUID, Boolean> MATES = new HashMap<>(); // nur für einen Tick gemerkt

	private EnemyGlow() {}

	/** Jeden Tick: beobachten, wer gerade einen verzauberten Apfel fertig isst. */
	public static void tick(MinecraftClient client) {
		MATES.clear();
		if (client.world == null || client.player == null) {
			EATING.clear();
			GAPPLE_TRACKED.clear();
			return;
		}
		for (PlayerEntity player : client.world.getPlayers()) {
			if (player == client.player) continue;
			UUID id = player.getUuid();
			if (!player.isAlive()) {
				EATING.remove(id);
				GAPPLE_TRACKED.remove(id);
				continue;
			}
			if (player.isUsingItem() && player.getActiveItem().getItem() == Items.ENCHANTED_GOLDEN_APPLE) {
				EATING.merge(id, 1, Integer::sum);
			} else {
				Integer ticks = EATING.remove(id);
				if (ticks != null && ticks >= EAT_TICKS && player.getAbsorptionAmount() > 0.0F) {
					GAPPLE_TRACKED.add(id);
				}
			}
			// Gold bleibt aktiv, solange die durch den Apfel erhaltene Absorption vorhanden ist.
			if (GAPPLE_TRACKED.contains(id) && player.getAbsorptionAmount() <= 0.0F) {
				GAPPLE_TRACKED.remove(id);
			}
		}
	}

	/** Farbe für diese Figur, 0 = normal. */
	public static int colorOf(LivingEntity entity) {
		MinecraftClient client = MinecraftClient.getInstance();
		// Sind beide Farben aus, gibt es nichts zu prüfen (läuft für jede Figur in jedem Bild)
		if (!Feature.GAPPLE_GOLD.on() && !Feature.TURTLE_BLUE.on()) return 0;
		if (!Settings.active() || client.player == null || entity == client.player || !(entity instanceof PlayerEntity)
				|| MATES.computeIfAbsent(entity.getUuid(), id -> Teams.isMate(client, (PlayerEntity) entity))) {
			return 0;
		}
		if (Feature.GAPPLE_GOLD.on() && GAPPLE_TRACKED.contains(entity.getUuid())
				&& entity.getAbsorptionAmount() > 0.0F) return GOLD;
		if (Feature.TURTLE_BLUE.on() && hasTurtleMaster(entity)) return BLUE;
		return 0;
	}

	/** Turtle Master = Langsamkeit und Resistenz zugleich, erkennbar an den Effekt-Partikeln. */
	private static boolean hasTurtleMaster(LivingEntity entity) {
		int slowness = StatusEffects.SLOWNESS.value().getColor() & 0xFFFFFF;
		int resistance = StatusEffects.RESISTANCE.value().getColor() & 0xFFFFFF;
		boolean slow = false;
		boolean resist = false;
		for (ParticleEffect particle : entity.getDataTracker().get(LivingEntityAccessor.invsee$potionSwirls())) {
			if (!(particle instanceof TintedParticleEffect tinted)) continue;
			int color = (Math.round(tinted.getRed() * 255) << 16) | (Math.round(tinted.getGreen() * 255) << 8)
					| Math.round(tinted.getBlue() * 255);
			slow |= color == slowness;
			resist |= color == resistance;
		}
		return slow && resist;
	}
}
