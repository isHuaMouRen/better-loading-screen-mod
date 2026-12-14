package me.mouren.better_loading_screen.mixin;

import me.hua.gridium.controls.GradientRectangle;
import me.hua.gridium.controls.Rectangle;
import me.hua.gridium.controls.Text;
import me.hua.gridium.controls.TextureRectangle;
import me.hua.gridium.core.HorizontalAlignment;
import me.hua.gridium.core.RenderTransform;
import me.hua.gridium.core.Thickness;
import me.hua.gridium.core.VerticalAlignment;
import me.hua.gridium.layout.Grid;
import me.mouren.better_loading_screen.Main;
import me.mouren.better_loading_screen.gui.LoadingScreenRender;
import me.mouren.better_loading_screen.models.ScreenSize;
import me.mouren.better_loading_screen.models.animation.AnimationInfo;
import me.mouren.better_loading_screen.models.animation.Animations;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.LevelLoadTracker;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelLoadingScreen.class)
public class LevelLoadingScreenMixin extends Screen {
    protected LevelLoadingScreenMixin(Component title) {
        super(title);
    }

    private Grid grid;
    private Rectangle rect_progress;
    private TextureRectangle rect_animation;
    private Text text_progress;
    private TextureRectangle rect_minecraft_logo;

    private AnimationInfo animation = Animations.ANIMATION;

    @Shadow
    private float smoothedProgress;
    @Shadow
    private LevelLoadTracker loadTracker;

    @Override
    protected void init() {
        grid = new Grid();

        rect_progress = new Rectangle(width, 2, 0xFF00FF00);
        var loadingText = Main.config.i18n_loading_text ? Component.translatable("string.betterloadingscreen.loading") : Component.literal("§lLOADING...");

        rect_animation = new TextureRectangle(
                animation.resource(),
                32,
                32,
                0.0F,
                1.0F,
                0.0F,
                1.0F / animation.frame()
        );
        text_progress = new Text(font, Component.literal(String.format("%.2f%%", smoothedProgress * 100.0F)), 0xFFFFFFFF, true);

        rect_minecraft_logo = new TextureRectangle(Identifier.withDefaultNamespace("textures/gui/title/minecraft.png"), 256, 64, 0, 1, 0, 1);
        rect_minecraft_logo.setVisible(Main.config.draw_minecraft_logo);

        grid
                //Background
                .add(new GradientRectangle(width, height * 2 / 3.0, 0x00000000, 0x80000000)
                        .setHorizontalAlignment(HorizontalAlignment.STRETCH)
                        .setVerticalAlignment(VerticalAlignment.BOTTOM)
                )
                //LOADING text
                .add(new Text(font, loadingText, 0xFFFFFFFF, true)
                        .setVerticalAlignment(VerticalAlignment.BOTTOM)
                        .setMargin(new Thickness(10))
                        .setRenderTransformOrigin(0, 1)
                        .setRenderTransform(new RenderTransform(1, 1, 3, 3, 0))
                )
                //Progress bar
                .add(rect_progress
                        .setHorizontalAlignment(HorizontalAlignment.LEFT)
                        .setVerticalAlignment(VerticalAlignment.BOTTOM)
                )
                //Loading animation
                .add(rect_animation
                        .setHorizontalAlignment(HorizontalAlignment.RIGHT)
                        .setVerticalAlignment(VerticalAlignment.BOTTOM)
                        .setMargin(new Thickness(10))
                )
                //Progress text
                .add(text_progress
                        .setHorizontalAlignment(HorizontalAlignment.RIGHT)
                        .setVerticalAlignment(VerticalAlignment.BOTTOM)
                        .setMargin(new Thickness(0, 0, 10 + 32 + 10, 10))
                )


                //Minecraft logo
                .add(rect_minecraft_logo
                        .setHorizontalAlignment(HorizontalAlignment.CENTER)
                        .setVerticalAlignment(VerticalAlignment.TOP)
                        .setMargin(new Thickness(25))
                )
        ;


    }

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void onExtractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        // 取消原版渲染
        ci.cancel();

        if (smoothedProgress > 0.0F) {
            //update progressbar
            rect_progress.setWidth(Mth.clamp((int) (width * smoothedProgress), 0, width))
                    .setVisible(true);
            //update progress text
            text_progress.setComponent(Component.literal(String.format("%.2f%%", smoothedProgress * 100.0F)))
                    .setVisible(true);
        } else {
            rect_progress.setVisible(false);
            text_progress.setVisible(false);
        }

        //update animation
        long frameTime = Math.max(
                1L,
                (long) (40 * animation.frame_interval_scale())
        );
        int currentFrame = (int) ((System.currentTimeMillis() / frameTime) % animation.frame());
        float v0 = (float) currentFrame / animation.frame();
        float v1 = (float) (currentFrame + 1) / animation.frame();
        rect_animation.setUvRegion(new TextureRectangle.UvRegion(0.0F, 1.0F, v0, v1));

        //DRAW
        grid.draw(graphics, mouseX, mouseY, partialTick);


        /*//布局
        var screenSize = new ScreenSize(this.width, this.height);
        boolean hasProgress = smoothedProgress > 0.0F;

        final int barHeight = 4;
        final float textScale = 3.0F;
        int bottom = height;
        int top = bottom - barHeight;

        int scaledTextHeight = (int) (9 * textScale);
        int textY = top - scaledTextHeight - 5;

        int scaledAnimationWidth = (int) (animation.width() * textScale);
        int animationX = width - scaledAnimationWidth - 6;

        // 背景
        LoadingScreenRender.renderBackground(graphics, screenSize, height * 2 / 3);

        //LOADING
        var loadingText = Main.config.i18n_loading_text ? Component.translatable("string.betterloadingscreen.loading") : LoadingScreenRender.DEFAULT_LOADING_TEXT;
        LoadingScreenRender.renderText(graphics, screenSize, this.font, loadingText, textScale, 6, textY);

        // 动画
        LoadingScreenRender.renderAnimation(
                graphics,
                screenSize,
                animation,
                animationX,
                textY,
                textScale
        );

        // 进度条&百分比
        if (hasProgress) {
            LoadingScreenRender.renderProgressBar(graphics, screenSize, this.smoothedProgress, top);
            LoadingScreenRender.renderPercentText(graphics, screenSize, smoothedProgress, this.font, animationX, textY);
        }

        // Minecraft logo
        if (Main.config.draw_minecraft_logo)
            LoadingScreenRender.renderMinecraftLogo(graphics, screenSize);

        // Vanilla loading animation
        if (Main.config.draw_vanilla_chunks)
            LoadingScreenRender.renderVanillaAnimation(graphics, loadTracker, textY);*/
    }

    /**
     * 获取当前配置选择的动画。
     */
    /*private AnimationInfo getAnimation() {
        return switch (Main.config.animation_type) {
            case ANIMATION -> Animations.ANIMATION;
            case SPIN -> Animations.SPIN;
        };
    }*/
}