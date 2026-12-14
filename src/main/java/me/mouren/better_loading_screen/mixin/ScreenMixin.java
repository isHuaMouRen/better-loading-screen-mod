package me.mouren.better_loading_screen.mixin;

import me.hua.gridium.controls.Text;
import me.hua.gridium.controls.TextureRectangle;
import me.hua.gridium.core.HorizontalAlignment;
import me.hua.gridium.core.Thickness;
import me.hua.gridium.core.VerticalAlignment;
import me.hua.gridium.layout.Grid;
import me.mouren.better_loading_screen.models.animation.AnimationInfo;
import me.mouren.better_loading_screen.models.animation.Animations;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
	@Unique
	private Grid betterLoadingScreen$grid;
	@Unique
	private TextureRectangle betterLoadingScreen$animationControl;
	@Unique
	private AnimationInfo betterLoadingScreen$animationInfo;

	@Inject(method = "init", at = @At("TAIL"))
	private void betterLoadingScreen$onInit(CallbackInfo ci) {
		Screen screen = (Screen) (Object) this;
		if (!betterLoadingScreen$isSavingScreen(screen)) {
			return;
		}

		betterLoadingScreen$animationInfo = Animations.ANIMATION;
		betterLoadingScreen$animationControl = new TextureRectangle(
				betterLoadingScreen$animationInfo.resource(),
				32,
				32,
				0.0F,
				1.0F,
				0.0F,
				1.0F / betterLoadingScreen$animationInfo.frame()
		);

		betterLoadingScreen$grid = new Grid()
				.add(betterLoadingScreen$animationControl
						.setHorizontalAlignment(HorizontalAlignment.CENTER)
						.setVerticalAlignment(VerticalAlignment.CENTER)
				)
				.add(new Text(
						screen.getFont(),
						Component.literal("§l").append(Component.translatable("menu.savingLevel")),
						0xFFFFFFFF,
						true
				)
						.setHorizontalAlignment(HorizontalAlignment.CENTER)
						.setVerticalAlignment(VerticalAlignment.CENTER)
						.setMargin(new Thickness(
								0,
								32 + 2 * 10 + screen.getFont().lineHeight,
								0,
								0
						))
				);
	}

	@Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
	private void betterLoadingScreen$onExtractRenderState(
			GuiGraphicsExtractor graphics,
			int mouseX,
			int mouseY,
			float partialTick,
			CallbackInfo ci
	) {
		Screen screen = (Screen) (Object) this;
		if (!betterLoadingScreen$isSavingScreen(screen) || betterLoadingScreen$grid == null) {
			return;
		}

		long frameTime = Math.max(
				1L,
				(long) (40 * betterLoadingScreen$animationInfo.frame_interval_scale())
		);
		int currentFrame = (int) (
				(System.currentTimeMillis() / frameTime) % betterLoadingScreen$animationInfo.frame()
		);
		float v0 = (float) currentFrame / betterLoadingScreen$animationInfo.frame();
		float v1 = (float) (currentFrame + 1) / betterLoadingScreen$animationInfo.frame();
		betterLoadingScreen$animationControl.setUvRegion(
				new TextureRectangle.UvRegion(0.0F, 1.0F, v0, v1)
		);

		betterLoadingScreen$grid.draw(graphics, mouseX, mouseY, partialTick);
		ci.cancel();
	}

	@Unique
	private boolean betterLoadingScreen$isSavingScreen(Screen screen) {
		return screen instanceof GenericMessageScreen generic
				&& generic.getTitle().equals(Component.translatable("menu.savingLevel"));
	}
}
