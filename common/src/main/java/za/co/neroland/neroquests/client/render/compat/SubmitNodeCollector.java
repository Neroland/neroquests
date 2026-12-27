package za.co.neroland.neroquests.client.render.compat;

// Stand-in for 1.21.9's SubmitNodeCollector below 1.21.9 (see LegacyBlockEntityRenderer): text is drawn immediately
// into the frame's MultiBufferSource. Compiled only below 1.21.9.
//? if <1.21.9 {
/*import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FormattedCharSequence;

public final class SubmitNodeCollector {

    private final MultiBufferSource buffers;

    public SubmitNodeCollector(MultiBufferSource buffers) {
        this.buffers = buffers;
    }

    public MultiBufferSource buffers() {
        return this.buffers;
    }

    public void submitText(PoseStack poseStack, float x, float y, FormattedCharSequence text, boolean shadow,
            Font.DisplayMode mode, int light, int color, int background, int outline) {
        Minecraft.getInstance().font.drawInBatch(text, x, y, color, shadow, poseStack.last().pose(), this.buffers,
                mode, background, light);
    }
}
*///?}
