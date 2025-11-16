package cowaug.simplehud.mixin.client;

import cowaug.simplehud.helper.Helper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Colors;
import net.minecraft.world.LightType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = InGameHud.class)
public abstract class InGameHudMixin {
    private final int padding = 2;
    private MinecraftClientMixin minecraftClientMixin;
    private int lineSpacing;

    @Shadow
    @Final
    private MinecraftClient client;


    @Shadow
    public abstract TextRenderer getTextRenderer();

    @Inject(method = "<init>", at = @At(value = "RETURN"))
    private void onInit(MinecraftClient client, CallbackInfo ci) {
        minecraftClientMixin = Helper.CastFrom(client);
        lineSpacing = client.textRenderer.fontHeight + 2;
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void onDraw(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (client.getDebugHud().shouldShowDebugHud()) {
            return;
        }

        drawLeftElements(context);
        drawCenterElements(context);
    }

    @Unique
    private void drawLeftElements(DrawContext context) {
        assert client.player != null;
        assert client.world != null;

        Object[][] elementsToDraw = new Object[][]{
                // fps
                new Object[]{
                        minecraftClientMixin.getCurrentFps() + " fps",
                        Colors.WHITE
                },

                // game time
                new Object[]{
                        "🕗 " + gameTimeToWorldTime(client.world.getTimeOfDay()),
                        Colors.WHITE
                },
                // light level
                new Object[]{
                        "💡 " + client.world.getLightLevel(LightType.BLOCK, client.player.getBlockPos()),
                        client.world.getLightLevel(LightType.BLOCK, client.player.getBlockPos()) <= 7 ?
                                Colors.YELLOW
                                : Colors.WHITE
                }
        };

        for (int i = 0, elementsToDrawLeftLength = elementsToDraw.length; i < elementsToDrawLeftLength; i++) {
            String text = String.valueOf(elementsToDraw[i][0]);
            Integer color = (Integer) elementsToDraw[i][1];
            context.drawText(client.textRenderer, text, padding, padding + lineSpacing * i, color, false);
        }
    }

    @Unique
    private void drawCenterElements(DrawContext context) {
        assert client.player != null;
        assert client.world != null;

        Object[][] elementsToDraw = new Object[][]{
                // position
                new Object[]{
                        client.player.getBlockX() + " · " + client.player.getBlockY() + " · " + client.player.getBlockZ(),
                        Colors.WHITE
                },
        };

        for (int i = 0, elementsToDrawLeftLength = elementsToDraw.length; i < elementsToDrawLeftLength; i++) {
            String text = String.valueOf(elementsToDraw[i][0]);
            Integer color = (Integer) elementsToDraw[i][1];
            context.drawText(client.textRenderer, text, context.getScaledWindowWidth() / 2 - client.textRenderer.getWidth(text) / 2, padding + lineSpacing * i, color, false);
        }
    }

    @Unique
    private static String gameTimeToWorldTime(long time) {
        long hours = (time / 1000 + 6) % 24;
        long minutes = (time % 1000) * 60 / 1000;

        return String.format("%02d", hours) + ":" + String.format("%02d", minutes);
    }
}