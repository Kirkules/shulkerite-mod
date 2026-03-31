package com.example.shulkeritemod.client.screen;

import com.example.shulkeritemod.ShulkeriteMod;
import com.example.shulkeritemod.block.entity.CrystalExtractorBlockEntity;
import com.example.shulkeritemod.menu.CrystalExtractorMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class CrystalExtractorScreen extends AbstractContainerScreen<CrystalExtractorMenu> {

    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(ShulkeriteMod.MODID,
                    "textures/gui/crystal_extractor.png");

    // Progress arrow: source rect in the texture
    private static final int ARROW_X = 80, ARROW_Y = 36;
    private static final int ARROW_W = 22, ARROW_H = 16;

    public CrystalExtractorScreen(CrystalExtractorMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth  = 176;
        imageHeight = 166;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        // Draw GUI background
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, imageWidth, imageHeight, 256, 182);

        // Draw progress arrow (filled left-to-right based on progress 0–100)
        int progress = menu.getProgress();
        int filledWidth = (int) (ARROW_W * (progress / (float) CrystalExtractorBlockEntity.PROCESSING_TICKS));
        if (filledWidth > 0) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + ARROW_X, y + ARROW_Y,
                    ARROW_X, imageHeight,        // source: arrow graphic below the main panel
                    filledWidth, ARROW_H, 256, 182);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
