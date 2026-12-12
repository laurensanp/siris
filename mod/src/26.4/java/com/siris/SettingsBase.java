package com.siris;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

abstract class SettingsBase extends Screen {
    SettingsBase(Component title) {
        super(title);
    }

    abstract void drawLabels(GuiGraphicsExtractor graphics);

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        drawLabels(graphics);
    }
}
