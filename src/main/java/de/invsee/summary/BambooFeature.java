package de.invsee.summary;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/** Rückenschmuck: ein Bambus-Stab schräg auf dem Rücken, gezeichnet mit den Bambus-Bildern von Minecraft. */
public class BambooFeature extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
	private static final Identifier STALK = Identifier.of("minecraft", "textures/block/bamboo_stalk.png");
	private static final Identifier LEAVES = Identifier.of("minecraft", "textures/block/bamboo_large_leaves.png");
	private static final float PIXEL = 1f / 16f;

	public BambooFeature(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
		super(context);
	}

	@Override
	public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light, PlayerEntityRenderState state,
			float limbAngle, float limbDistance) {
		// Nur an der eigenen Figur
		if (!Settings.active() || !Settings.getBool("cosBamboo", false) || state.invisible
				|| !((GlowState) state).invsee$isSelf()) return;
		matrices.push();
		getContextModel().body.applyTransform(matrices); // macht Ducken und Drehen mit
		// Im Modell zeigt y nach unten und +z nach hinten
		matrices.translate(0f, 6 * PIXEL, 4.4f * PIXEL);
		matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(38));
		queue.submitCustom(matrices, RenderLayers.entityCutoutNoCull(STALK), (entry, buffer) -> {
			float r = 1.25f * PIXEL, top = -11 * PIXEL, bottom = 11 * PIXEL, middle = 0;
			stalk(entry, buffer, light, r, top, middle);
			stalk(entry, buffer, light, r, middle, bottom);
			// Deckel oben und unten
			for (float y : new float[]{top, bottom}) {
				quad(entry, buffer, light, 0, y == top ? -1 : 1, 0,
						-r, y, -r, r, y, -r, r, y, r, -r, y, r, 13 * PIXEL, 0, 1, 3 * PIXEL);
			}
		});
		queue.submitCustom(matrices, RenderLayers.entityCutoutNoCull(LEAVES), (entry, buffer) -> {
			float z = 1.4f * PIXEL;
			leaf(entry, buffer, light, -8 * PIXEL, -13 * PIXEL, 0, -6 * PIXEL, z);
			leaf(entry, buffer, light, 8 * PIXEL, -11 * PIXEL, 0, -4 * PIXEL, z);
		});
		matrices.pop();
	}

	/** Ein Halm-Stück: vier Seiten mit dem Bambus-Bild. */
	private static void stalk(MatrixStack.Entry entry, VertexConsumer buffer, int light, float r, float top, float bottom) {
		float u = 3 * PIXEL;
		quad(entry, buffer, light, 0, 0, 1, -r, top, r, r, top, r, r, bottom, r, -r, bottom, r, 0, 0, u, 1);
		quad(entry, buffer, light, 0, 0, -1, r, top, -r, -r, top, -r, -r, bottom, -r, r, bottom, -r, 0, 0, u, 1);
		quad(entry, buffer, light, 1, 0, 0, r, top, r, r, top, -r, r, bottom, -r, r, bottom, r, 0, 0, u, 1);
		quad(entry, buffer, light, -1, 0, 0, -r, top, -r, -r, top, r, -r, bottom, r, -r, bottom, -r, 0, 0, u, 1);
	}

	private static void leaf(MatrixStack.Entry entry, VertexConsumer buffer, int light, float x1, float y1, float x2,
			float y2, float z) {
		quad(entry, buffer, light, 0, 0, 1, x1, y1, z, x2, y1, z, x2, y2, z, x1, y2, z, 0, 0, 1, 1);
	}

	/** Vier Ecken im Uhrzeigersinn ab oben links, dazu der Bildausschnitt u1/v1 bis u2/v2. */
	private static void quad(MatrixStack.Entry entry, VertexConsumer buffer, int light, float nx, float ny, float nz,
			float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy,
			float dz, float u1, float v1, float u2, float v2) {
		corner(entry, buffer, light, ax, ay, az, u1, v1, nx, ny, nz);
		corner(entry, buffer, light, bx, by, bz, u2, v1, nx, ny, nz);
		corner(entry, buffer, light, cx, cy, cz, u2, v2, nx, ny, nz);
		corner(entry, buffer, light, dx, dy, dz, u1, v2, nx, ny, nz);
	}

	private static void corner(MatrixStack.Entry entry, VertexConsumer buffer, int light, float x, float y, float z,
			float u, float v, float nx, float ny, float nz) {
		buffer.vertex(entry, x, y, z).color(0xFFFFFFFF).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(light)
				.normal(entry, nx, ny, nz);
	}
}
