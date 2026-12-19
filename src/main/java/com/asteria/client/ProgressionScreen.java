package com.asteria.client;

import com.asteria.network.AsteriaNetwork;
import com.asteria.network.UpgradeAttributePacket;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import com.mojang.blaze3d.matrix.MatrixStack;

public final class ProgressionScreen extends Screen {
    private static final int PANEL_WIDTH = 300;
    private static final int PANEL_HEIGHT = 250;
    private final Button[] upgradeButtons = new Button[4];
    private int panelLeft;
    private int panelTop;

    public ProgressionScreen() {
        super(new TranslationTextComponent("screen.asteria.title"));
    }

    @Override
    protected void init() {
        panelLeft = (width - PANEL_WIDTH) / 2;
        panelTop = (height - PANEL_HEIGHT) / 2;
        int buttonX = panelLeft + PANEL_WIDTH - 48;
        int firstRowY = panelTop + 92;

        for (int i = 0; i < upgradeButtons.length; i++) {
            final int attributeId = i;
            upgradeButtons[i] = addButton(new Button(buttonX, firstRowY + i * 25, 30, 20,
                    new StringTextComponent("+"), button ->
                    AsteriaNetwork.CHANNEL.sendToServer(new UpgradeAttributePacket(attributeId))));
        }

        addButton(new Button(panelLeft + 110, panelTop + 221, 80, 20,
                new TranslationTextComponent("gui.done"), button -> onClose()));
        refreshButtons();
    }

    public void refreshButtons() {
        for (int i = 0; i < upgradeButtons.length; i++) {
            Button button = upgradeButtons[i];
            if (button != null) {
                button.active = ClientProgressionState.getPoints() > 0
                        && ClientProgressionState.getAttribute(i) < 100;
            }
        }
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        renderBackground(matrixStack);

        int left = panelLeft;
        int top = panelTop;
        int right = left + PANEL_WIDTH;
        int bottom = top + PANEL_HEIGHT;

        fill(matrixStack, left - 2, top - 2, right + 2, bottom + 2, 0xFF09080D);
        fill(matrixStack, left, top, right, bottom, 0xF01B1922);
        fill(matrixStack, left, top, right, top + 2, 0xFFB88A42);
        fill(matrixStack, left + 12, top + 29, right - 12, top + 30, 0xFF514333);

        drawCenteredString(matrixStack, font, title, width / 2, top + 10, 0xFFFFD98A);
        font.drawString(matrixStack,
                new TranslationTextComponent("screen.asteria.level", ClientProgressionState.getLevel()).getString(),
                left + 18, top + 38, 0xFFE7E0D3);
        font.drawString(matrixStack,
                new TranslationTextComponent("screen.asteria.points", ClientProgressionState.getPoints()).getString(),
                left + 18, top + 52, 0xFFFFD98A);

        long required = ClientProgressionState.getXpToNext();
        String xpText = required == Long.MAX_VALUE
                ? new TranslationTextComponent("screen.asteria.max_level").getString()
                : new TranslationTextComponent("screen.asteria.xp",
                        ClientProgressionState.getXp(), required).getString();
        font.drawString(matrixStack, xpText, left + 18, top + 68, 0xFFBDB7C5);

        int barLeft = left + 18;
        int barTop = top + 82;
        int barWidth = PANEL_WIDTH - 36;
        fill(matrixStack, barLeft, barTop, barLeft + barWidth, barTop + 6, 0xFF09080D);
        fill(matrixStack, barLeft + 1, barTop + 1, barLeft + barWidth - 1, barTop + 5, 0xFF37323E);
        if (required != Long.MAX_VALUE && required > 0L) {
            double ratio = Math.min(1.0D, (double) ClientProgressionState.getXp() / (double) required);
            int progressWidth = (int) ((barWidth - 2) * ratio);
            if (progressWidth > 0) {
                fill(matrixStack, barLeft + 1, barTop + 1,
                        barLeft + 1 + progressWidth, barTop + 5, 0xFFC18D43);
            }
        }

        long masteryRequired = ClientProgressionState.getSwordMasteryXpToNext();
        String masteryText = masteryRequired == Long.MAX_VALUE
                ? "Sword mastery " + ClientProgressionState.getSwordMasteryLevel() + " (MAX)"
                : "Sword mastery " + ClientProgressionState.getSwordMasteryLevel() + " — "
                        + ClientProgressionState.getSwordMasteryXp() + "/" + masteryRequired;
        font.drawString(matrixStack, masteryText, left + 18, top + 92, 0xFFB9A5E8);

        String[] keys = {
                "screen.asteria.strength",
                "screen.asteria.vitality",
                "screen.asteria.dexterity",
                "screen.asteria.endurance"
        };
        for (int i = 0; i < keys.length; i++) {
            int rowTop = top + 108 + i * 25;
            fill(matrixStack, left + 12, rowTop, right - 12, rowTop + 22,
                    (i % 2 == 0) ? 0x663B3442 : 0x66302934);
            font.drawString(matrixStack, new TranslationTextComponent(keys[i]).getString(),
                    left + 20, rowTop + 7, 0xFFE8E1D8);
            font.drawString(matrixStack, Integer.toString(ClientProgressionState.getAttribute(i)),
                    right - 78, rowTop + 7, 0xFFFFD98A);
        }

        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
