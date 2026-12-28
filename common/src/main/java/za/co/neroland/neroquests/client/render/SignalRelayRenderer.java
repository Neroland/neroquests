package za.co.neroland.neroquests.client.render;

import java.util.Arrays;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
//?} else {
/*import za.co.neroland.neroquests.client.render.compat.BlockEntityRenderState;
import za.co.neroland.neroquests.client.render.compat.CameraRenderState;
import za.co.neroland.neroquests.client.render.compat.LegacyBlockEntityRenderer;
import za.co.neroland.neroquests.client.render.compat.ModelFeatureRenderer;
import za.co.neroland.neroquests.client.render.compat.SubmitNodeCollector;
*///?}
//? if >=26.1 {
import net.minecraft.client.renderer.state.level.CameraRenderState;
//?} else if >=1.21.9 {
/*import net.minecraft.client.renderer.state.CameraRenderState;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import za.co.neroland.nerolandcore.client.hologram.HologramCache;
import za.co.neroland.nerolandcore.client.hologram.HologramRenderer;
import za.co.neroland.nerolandcore.client.hologram.HologramStyle;
import za.co.neroland.nerolandcore.client.mesh.QuadMesh;

import za.co.neroland.neroquests.block.SignalRelayBlock;
import za.co.neroland.neroquests.block.SignalRelayBlockEntity;
import za.co.neroland.neroquests.signal.SignalState;

/**
 * The Signal Relay's hologram: a slowly turning ring with a light for each voice, bright once it was heard, and a ring
 * that swells with the signal: two pulses while it asks, three once it was answered. Client only.
 */
//? if >=1.21.9 {
public final class SignalRelayRenderer implements BlockEntityRenderer<SignalRelayBlockEntity, SignalRelayRenderer.State> {
//?} else {
/*public final class SignalRelayRenderer implements LegacyBlockEntityRenderer<SignalRelayBlockEntity, SignalRelayRenderer.State> {
*///?}

    private static final int RANGE = 48;
    private static final float RADIUS = 0.62F;
    private static final int SIGNAL = 0x52D9F2;
    /** Ticks between two pulses, and of one whole phrase. */
    private static final float BEAT = 14F;
    private static final float PHRASE = 90F;
    private static final int SEGMENTS = 24;

    private static final HologramCache<BlockPos> LIGHTS = new HologramCache<>(32);
    private static final QuadMesh PULSE = pulse();

    /** Per-frame state. */
    public static final class State extends BlockEntityRenderState {
        BlockPos pos = BlockPos.ZERO;
        int[] lights = new int[0];
        int stage;
        float time;
    }

    /** Forgets every relay's shape, on leaving a world. */
    public static void clear() {
        LIGHTS.clear();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public int getViewDistance() {
        return RANGE;
    }

    /** NeoForge frustum hook (inert elsewhere, so no {@code @Override}). */
    public AABB getRenderBoundingBox(SignalRelayBlockEntity relay) {
        return new AABB(relay.getBlockPos()).inflate(1.0, 0, 1.0).expandTowards(0, 1.4, 0);
    }

    @Override
    public boolean shouldRender(SignalRelayBlockEntity relay, Vec3 camera) {
        return Vec3.atCenterOf(relay.getBlockPos()).closerThan(camera, RANGE);
    }

    @Override
    public void extractRenderState(SignalRelayBlockEntity relay, State state, float partialTick, Vec3 camera,
            ModelFeatureRenderer.CrumblingOverlay breaking) {
        //? if >=1.21.9 {
        BlockEntityRenderer.super.extractRenderState(relay, state, partialTick, camera, breaking);
        //?}
        state.pos = relay.getBlockPos();
        state.lights = relay.lights();
        state.stage = relay.getBlockState().hasProperty(SignalRelayBlock.STAGE)
                ? relay.getBlockState().getValue(SignalRelayBlock.STAGE).intValue() : 0;
        state.time = relay.getLevel() == null ? 0F : relay.getLevel().getGameTime() % 72_000L + partialTick;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        float height = state.stage >= SignalState.MAST ? 1.55F : 1.2F;
        if (state.lights.length > 0) {
            QuadMesh lights = LIGHTS.get(state.pos, Arrays.hashCode(state.lights), () -> lights(state.lights));
            pose.pushPose();
            pose.translate(0.5F, height + 0.02F * Mth.sin(state.time * 0.05F), 0.5F);
            pose.rotateDegrees(Axis.YP, state.time * 0.5F % 360F);
            draw(lights, HologramStyle.steady(0xF0FFFFFF), pose, collector);
            pose.popPose();
        }
        int pulses = state.stage >= SignalState.ANSWERED ? 3 : 2;
        float beat = state.time % PHRASE;
        for (int i = 0; i < pulses; i++) {
            float age = (beat - i * BEAT) / 24F;
            if (age <= 0F || age >= 1F) {
                continue;
            }
            float size = 0.2F + 0.75F * age;
            pose.pushPose();
            pose.translate(0.5F, height, 0.5F);
            pose.scale(size, 1F, size);
            draw(PULSE, HologramStyle.steady(Math.round(200F * (1F - age)) << 24 | 0xFFFFFF), pose, collector);
            pose.popPose();
        }
    }

    private static void draw(QuadMesh mesh, HologramStyle style, PoseStack pose, SubmitNodeCollector collector) {
        //? if >=1.21.9 {
        HologramRenderer.submit(mesh, style, HologramRenderer.PLAIN, pose, collector);
        //?} else {
        /*HologramRenderer.submit(mesh, style, HologramRenderer.PLAIN, pose, collector.buffers());
        *///?}
    }

    /** The lights around the middle: a heard voice is a bright cube, the others are faint frames. */
    private static QuadMesh lights(int[] lights) {
        QuadMesh.Builder mesh = QuadMesh.builder(1024);
        for (int i = 0; i < lights.length; i++) {
            double angle = Math.PI * 2 * i / lights.length;
            float x = (float) Math.cos(angle) * RADIUS;
            float z = (float) Math.sin(angle) * RADIUS;
            int colour = lights[i] & 0xFFFFFF;
            boolean heard = lights[i] >>> 24 != 0;
            float half = heard ? 0.042F : 0.026F;
            if (heard) {
                mesh.box(x - half, -half, z - half, x + half, half, z + half, QuadMesh.ALL_FACES, 0xE0000000 | colour);
                float rim = half + 0.012F;
                mesh.edges(x - rim, -rim, z - rim, x + rim, rim, z + rim, 0.005F, 0xFF000000 | colour);
            } else {
                mesh.edges(x - half, -half, z - half, x + half, half, z + half, 0.004F, 0x70000000 | colour);
            }
        }
        return mesh.build();
    }

    /** A flat ring of radius 1, made of small bars. */
    private static QuadMesh pulse() {
        QuadMesh.Builder mesh = QuadMesh.builder(SEGMENTS * 6);
        for (int i = 0; i < SEGMENTS; i++) {
            double angle = Math.PI * 2 * i / SEGMENTS;
            float x = (float) Math.cos(angle);
            float z = (float) Math.sin(angle);
            mesh.box(x - 0.045F, -0.006F, z - 0.045F, x + 0.045F, 0.006F, z + 0.045F, QuadMesh.ALL_FACES,
                    0xFF000000 | SIGNAL);
        }
        return mesh.build();
    }
}
