/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package de.guntram.mcmod.advancementinfo.mixin;

import de.guntram.mcmod.advancementinfo.AdvancementInfo;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.advancements.AdvancementTab;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static de.guntram.mcmod.advancementinfo.AdvancementInfo.config;

/**
 * @author gbl
 */
@Mixin(AdvancementTab.class)
public class AdvancementTabMixin {

    @Shadow
    @Final
    private AdvancementsScreen screen;
    @Shadow
    private boolean centered;

    @Shadow
    private int minX;
    @Shadow
    private int maxX;
    @Shadow
    private int minY;
    @Shadow
    private int maxY;
    @Shadow
    private double scrollX;
    @Shadow
    private double scrollY;
    @Unique
    private int currentInfoWidth;
    @Unique
    private int screenWidth = -1;
    @Unique
    private int screenHeight = -1;
    @Unique
    private int contentWidth = -1;
    @Unique
    private int contentHeight = -1;

    @Unique
    private void updateLayout() {
        if (screen != null) {
            if (screen.width != screenWidth || screen.height != screenHeight) {
                centered = false; // make tab recalculate origin

                currentInfoWidth = config.infoWidth.calculate(screen.width);
                screenWidth = screen.width;
                screenHeight = screen.height;
                contentWidth = screen.width - config.marginX * 2 - 2 * 9 - currentInfoWidth;
                contentHeight = screen.height - config.marginY * 2 - 3 * 9;
            }
        }
    }


    @Inject(method = "extractContents", at = @At("HEAD"))
    private void updateLayoutOnExtract(GuiGraphicsExtractor graphics, int windowLeft, int windowTop, CallbackInfo ci) {
        updateLayout();
    }

    // space of the whole internal advancements widget
    @ModifyConstant(method = {"extractContents", "tick", "scroll", "canScrollHorizontally", "extractTooltips"}, constant = @Constant(intValue = AdvancementsScreen.WINDOW_INSIDE_WIDTH), require = 1)
    private int getAdvTreeXSize(int orig) {
        return contentWidth;
    }

    @ModifyConstant(method = {"extractContents", "tick", "scroll", "canScrollVertically", "extractTooltips"}, constant = @Constant(intValue = AdvancementsScreen.WINDOW_INSIDE_HEIGHT), require = 1)
    private int getAdvTreeYSize(int orig) {
        return contentHeight;
    }

    // origin of the shown tree within the scrollable space

    @Inject(method = "centerIfNeeded", at = @At("HEAD"))
    private void updateLayoutBeforeCentering(CallbackInfo ci) {
        updateLayout();
    }

    @ModifyConstant(method = "centerIfNeeded", constant = @Constant(intValue = 117), require = 1)
    private int getAdvTreeXOrig(int orig) {
        return contentWidth / 2;
    }

    @ModifyConstant(method = "centerIfNeeded", constant = @Constant(intValue = 56), require = 1)
    private int getAdvTreeYOrig(int orig) {
        return contentHeight / 2;
    }

    // need to repeat the texture inside the scrollable space more

    @ModifyConstant(method = "extractContents", constant = @Constant(intValue = 15), require = 1)
    private int getXTextureRepeats(int orig) {
        return (screen.width - config.marginX * 2 - currentInfoWidth) / 16 + 1;
    }

    @ModifyConstant(method = "extractContents", constant = @Constant(intValue = 8), require = 1)
    private int getYTextureRepeats(int orig) {
        return (screen.height - config.marginY * 2) / 16 + 1;
    }

    @Inject(method = "extractTooltips", at = @At("HEAD"))
    private void forgetMouseOver(GuiGraphicsExtractor graphics, int xo, int yo, CallbackInfo ci) {
        AdvancementInfo.mouseOver = null;
    }
}
