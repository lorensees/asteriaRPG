package com.asteria.client;

import com.asteria.network.AsteriaNetwork;
import com.asteria.items.AsteriaWeapons;
import com.asteria.items.AsteriaArmor;
import com.asteria.items.RelicItems;
import com.asteria.blocks.AsteriaBlocks;
import net.minecraft.item.Item;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import com.asteria.network.UpgradeAttributePacket;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import com.mojang.blaze3d.matrix.MatrixStack;


/**
 * ASTERIA's in-game codex and progression hub.
 * Kept lightweight: vanilla widgets and immediate-mode drawing only.
 */
public final class ProgressionScreen extends Screen {
    private static final int PANEL_WIDTH = 470;
    private static final int PANEL_HEIGHT = 300;
    private static final int TAB_OVERVIEW = 0;
    private static final int TAB_QUESTS = 1;
    private static final int TAB_GUIDE = 2;
    private static final int TAB_BOSSES = 3;
    private static final int TAB_RELICS = 4;
    private static final int TAB_CRAFTING = 5;
    private static final int TAB_STATS = 6;
    private static final int TAB_ARSENAL = 7;

    private final HubButton[] tabButtons = new HubButton[8];
    private final HubButton[] upgradeButtons = new HubButton[4];
    private int panelLeft;
    private int panelTop;
    private float panelScale = 1.0F;
    private int selectedTab = TAB_OVERVIEW;

    public ProgressionScreen() {
        super(new StringTextComponent("ASTERIA"));
    }

    @Override
    protected void init() {
        panelScale = Math.min(1.0F, Math.min((width - 16.0F) / PANEL_WIDTH,
                (height - 16.0F) / PANEL_HEIGHT));
        panelScale = Math.max(0.55F, panelScale);
        panelLeft = (int) ((width - PANEL_WIDTH * panelScale) / 2.0F);
        panelTop = (int) ((height - PANEL_HEIGHT * panelScale) / 2.0F);
        String[] names = {"Главная", "Квесты", "Гайды", "Боссы", "Реликвии", "Ремесло", "Статистика", "Арсенал"};
        for (int i = 0; i < names.length; i++) {
            final int tab = i;
            tabButtons[i] = addButton(new HubButton(sx(13), sy(48 + i * 31),
                    sw(112), sh(25), new StringTextComponent(names[i]), b -> selectTab(tab)));
        }
        for (int i = 0; i < upgradeButtons.length; i++) {
            final int attributeId = i;
            upgradeButtons[i] = addButton(new HubButton(sx(410), sy(112 + i * 34),
                    sw(30), sh(20), new StringTextComponent("+"),
                    b -> AsteriaNetwork.CHANNEL.sendToServer(new UpgradeAttributePacket(attributeId))));
        }
        addButton(new HubButton(sx(PANEL_WIDTH - 91), sy(PANEL_HEIGHT - 30),
                sw(78), sh(20), new TranslationTextComponent("gui.done"), b -> onClose()));
        refreshButtons();
    }

    private int sx(int x) { return panelLeft + Math.round(x * panelScale); }
    private int sy(int y) { return panelTop + Math.round(y * panelScale); }
    private int sw(int w) { return Math.max(1, Math.round(w * panelScale)); }
    private int sh(int h) { return Math.max(1, Math.round(h * panelScale)); }

    private void selectTab(int tab) {
        selectedTab = tab;
        refreshButtons();
    }

    public void refreshButtons() {
        for (int i = 0; i < tabButtons.length; i++) {
            if (tabButtons[i] != null) {
                tabButtons[i].selected = i == selectedTab;
                tabButtons[i].active = i != selectedTab;
            }
        }
        for (int i = 0; i < upgradeButtons.length; i++) {
            if (upgradeButtons[i] != null) {
                upgradeButtons[i].visible = selectedTab == TAB_STATS;
                upgradeButtons[i].active = ClientProgressionState.getPoints() > 0
                        && ClientProgressionState.getAttribute(i) < 100;
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        refreshButtons();
    }

    @Override
    public void render(MatrixStack matrix, int mouseX, int mouseY, float partialTicks) {
        renderBackground(matrix);
        matrix.push();
        matrix.translate(panelLeft, panelTop, 0.0F);
        matrix.scale(panelScale, panelScale, 1.0F);
        int l = 0, t = 0, r = PANEL_WIDTH, b = PANEL_HEIGHT;
        fill(matrix, l - 3, t - 3, r + 3, b + 3, 0xFF08070D);
        fill(matrix, l, t, r, b, 0xF0191721);
        fill(matrix, l, t, r, t + 3, 0xFFC49A55);
        fill(matrix, l + 137, t + 39, l + 138, b - 42, 0xFF514333);
        fill(matrix, l + 12, t + 35, r - 12, t + 36, 0xFF514333);
        drawCenteredString(matrix, font, "A S T E R I A", PANEL_WIDTH / 2, t + 13, 0xFFFFD98A);
        font.drawString(matrix, pageTitle(), l + 153, t + 49, 0xFFFFD98A);
        font.drawString(matrix, "УРОВЕНЬ " + ClientProgressionState.getLevel(),
                l + 153, t + 65, 0xFFBFB7C8);

        switch (selectedTab) {
            case TAB_OVERVIEW: renderOverview(matrix, l, t); break;
            case TAB_QUESTS: renderQuests(matrix, l, t); break;
            case TAB_GUIDE: renderGuide(matrix, l, t); break;
            case TAB_BOSSES: renderBosses(matrix, l, t); break;
            case TAB_RELICS: renderRelics(matrix, l, t); break;
            case TAB_CRAFTING: renderCrafting(matrix, l, t); break;
            case TAB_STATS: renderStats(matrix, l, t); break;
            case TAB_ARSENAL: renderArsenal(matrix, l, t); break;
            default: renderOverview(matrix, l, t);
        }
        matrix.pop();
        super.render(matrix, mouseX, mouseY, partialTicks);
    }

    private String pageTitle() {
        switch (selectedTab) {
            case TAB_QUESTS: return "ЖУРНАЛ ПРИКЛЮЧЕНИЙ";
            case TAB_GUIDE: return "БИБЛИОТЕКА ЗНАНИЙ";
            case TAB_BOSSES: return "АРХИВ БОССОВ";
            case TAB_RELICS: return "КОЛЛЕКЦИЯ РЕЛИКВИЙ";
            case TAB_CRAFTING: return "МАСТЕРСКАЯ";
            case TAB_STATS: return "ХАРАКТЕРИСТИКИ";
            case TAB_ARSENAL: return "АРСЕНАЛ ASTERIA";
            default: return "ПУТЬ ИСКАТЕЛЯ";
        }
    }

    private void line(MatrixStack m, int x, int y, String text, int color) {
        font.drawString(m, text, x, y, color);
    }

    private void renderOverview(MatrixStack m, int l, int t) {
        int x = l + 153;
        line(m, x, t + 94, "Добро пожаловать в мир ASTERIA.", 0xFFE9E2D8);
        line(m, x, t + 112, "Твой путь начинается с исследования мира,", 0xFFBDB6C5);
        line(m, x, t + 125, "охоты на сильных противников и поиска реликвий.", 0xFFBDB6C5);
        if (Minecraft.getInstance().player != null) {
            line(m, x, t + 139, "Здоровье: "
                    + Math.round(Minecraft.getInstance().player.getHealth()) + " / "
                    + Math.round(Minecraft.getInstance().player.getMaxHealth()) + " HP", 0xFFE28B83);
        }
        panel(m, x, t + 151, 286, 45, "ПРОГРЕСС", "Опыт: " + ClientProgressionState.getXp()
                + " / " + displayXp(ClientProgressionState.getXpToNext()));
        panel(m, x, t + 204, 137, 42, "ОЧКИ РАЗВИТИЯ", Integer.toString(ClientProgressionState.getPoints()));
        panel(m, x + 149, t + 204, 137, 42, "МАСТЕРСТВО МЕЧА",
                Integer.toString(ClientProgressionState.getSwordMasteryLevel()));
    }

    private void renderQuests(MatrixStack m, int l, int t) {
        int x = l + 153;
        line(m, x, t + 91, "ЖУРНАЛ ИСПЫТАНИЙ", 0xFFE9E2D8);
        questRow(m, x, t + 101, "Охотник на чудовищ",
                ClientProgressionState.getQuestHostileKills(), 10,
                ClientProgressionState.getQuestHostileKills() >= 10,
                "Убей 10 враждебных существ");
        questRow(m, x, t + 143, "Первое творение",
                ClientProgressionState.isQuestCraftedGear() ? 1 : 0, 1,
                ClientProgressionState.isQuestCraftedGear(),
                "Создай оружие, броню или алтарь");
        questRow(m, x, t + 185, "Падение титана",
                ClientProgressionState.isQuestDefeatedBoss() ? 1 : 0, 1,
                ClientProgressionState.isQuestDefeatedBoss(),
                "Победи босса (100+ HP)");
        questRow(m, x, t + 227, "Наследие реликвии",
                ClientProgressionState.isQuestInfusedGear() ? 1 : 0, 1,
                ClientProgressionState.isQuestInfusedGear(),
                "Усиль экипировку у алтаря");
    }

    private void questRow(MatrixStack m, int x, int y, String title, int progress,
                          int target, boolean complete, String description) {
        fill(m, x, y, x + 286, y + 38, 0xAA302A38);
        fill(m, x, y, x + 3, y + 38, complete ? 0xFF77B879 : 0xFFC49A55);
        line(m, x + 10, y + 4, (complete ? "✓ " : "◇ ") + title,
                complete ? 0xFF91D99A : 0xFFFFD98A);
        line(m, x + 10, y + 17, description, 0xFFD0C8D6);
        line(m, x + 244, y + 4, progress + "/" + target, 0xFFE8E1D8);
        fill(m, x + 10, y + 30, x + 276, y + 34, 0xFF17141C);
        int width = Math.max(0, Math.min(266, 266 * progress / target));
        if (width > 0) fill(m, x + 10, y + 30, x + 10 + width, y + 34,
                complete ? 0xFF77B879 : 0xFFC49A55);
    }

    private void renderGuide(MatrixStack m, int l, int t) {
        int x = l + 153;
        line(m, x, t + 94, "ПЕРВЫЕ ШАГИ", 0xFFE9E2D8);
        line(m, x, t + 116, "• Получай опыт за победы над существами.", 0xFFBDB6C5);
        line(m, x, t + 134, "• Открывай P и распределяй очки развития.", 0xFFBDB6C5);
        line(m, x, t + 152, "• Ищи алтарь реликвий и подходящие предметы.", 0xFFBDB6C5);
        line(m, x, t + 180, "• Сила повышает урон.", 0xFFBDB6C5);
        line(m, x, t + 196, "• Стойкость снижает входящий урон.", 0xFFBDB6C5);
        line(m, x, t + 214, "• Живучесть повышает максимум здоровья.", 0xFFBDB6C5);
        line(m, x, t + 232, "• Ловкость повышает скорость передвижения.", 0xFFBDB6C5);
    }

    private void renderBosses(MatrixStack m, int l, int t) {
        int x = l + 153;
        line(m, x, t + 94, "БОССЫ ВАНИЛЬНОГО МИРА", 0xFFE9E2D8);
        line(m, x, t + 116, "Иссушитель: 4 песка душ и 3 черепа.", 0xFFBDB6C5);
        line(m, x, t + 134, "Дракон Края: активируй портал в Край.", 0xFFBDB6C5);
        line(m, x, t + 164, "ASTERIA отмечает существ с 100+ HP.", 0xFFE2B96E);
        line(m, x, t + 186, "Ударь босса — появится полоса здоровья.", 0xFFBDB6C5);
        line(m, x, t + 204, "Лучший боец получает шанс 35% на реликвию.", 0xFFBDB6C5);
    }

    private void renderRelics(MatrixStack m, int l, int t) {
        int x = l + 153;
        panel(m, x, t + 92, 286, 49, "РЕЛИКВИЯ ЖИЗНЕННОЙ СИЛЫ",
                "+2 сердца во второй руке.");
        panel(m, x, t + 151, 286, 49, "РЕЛИКВИЯ СТРЕМИТЕЛЬНОСТИ",
                "Бонус скорости во второй руке.");
        line(m, x, t + 218, "Реликвии усиливают экипировку через алтарь.", 0xFFBDB6C5);
    }

    private void renderCrafting(MatrixStack m, int l, int t) {
        int x = l + 153;
        line(m, x, t + 94, "АЛТАРЬ РЕЛИКВИЙ", 0xFFE9E2D8);
        line(m, x, t + 116, "1. Возьми предмет в основную руку.", 0xFFBDB6C5);
        line(m, x, t + 134, "2. Реликвию положи во вторую руку.", 0xFFBDB6C5);
        line(m, x, t + 152, "3. Нажми ПКМ по алтарю.", 0xFFBDB6C5);
        line(m, x, t + 180, "Жизненная сила — броня; стремительность — меч.", 0xFFE2B96E);
        line(m, x, t + 209, "Оружие, броня и алтарь создаются по рецептам.", 0xFF8F8798);
    }

    private void renderArsenal(MatrixStack m, int l, int t) {
        int x = l + 153;
        line(m, x, t + 88, "ЭКИПИРОВКА И РЕЛИКВИИ", 0xFFFFD98A);
        ItemStack[] stacks = {
                new ItemStack(AsteriaWeapons.GREAT_SCYTHE),
                new ItemStack(AsteriaWeapons.GREATSWORD),
                new ItemStack(AsteriaWeapons.GREAT_AXE),
                new ItemStack(AsteriaWeapons.KATANA),
                new ItemStack(AsteriaArmor.HELM),
                new ItemStack(AsteriaArmor.CHEST),
                new ItemStack(AsteriaArmor.LEGS),
                new ItemStack(AsteriaArmor.BOOTS),
                new ItemStack(RelicItems.VITAL_RELIC),
                new ItemStack(RelicItems.SWIFT_RELIC),
                new ItemStack(Item.getItemFromBlock(AsteriaBlocks.RELIC_ALTAR))
        };
        String[] names = {"Коса", "Меч", "Топор", "Катана",
                "Шлем", "Нагруд.", "Поножи", "Сапоги", "Жизнь", "Скорость", "Алтарь"};
        for (int i = 0; i < stacks.length; i++) {
            int col = i % 4;
            int row = i / 4;
            int cellX = x + col * 70;
            int cellY = t + 104 + row * 57;
            fill(m, cellX, cellY, cellX + 64, cellY + 50, 0x88302934);
            Minecraft.getInstance().getItemRenderer().renderItemAndEffectIntoGUI(stacks[i], cellX + 23, cellY + 3);
            drawCenteredString(m, font, names[i], cellX + 32, cellY + 36, 0xFFE8E1D8);
        }
        line(m, x, t + 274, "Предметы ASTERIA — рецепты и награды боссов.", 0xFFBDB6C5);
    }

    private void renderStats(MatrixStack m, int l, int t) {
        int x = l + 153;
        line(m, x, t + 91, "Свободные очки: " + ClientProgressionState.getPoints(), 0xFFFFD98A);
        String[] names = {"Сила", "Живучесть", "Ловкость", "Стойкость"};
        for (int i = 0; i < names.length; i++) {
            int y = t + 112 + i * 34;
            fill(m, x, y, l + 445, y + 26, i % 2 == 0 ? 0x663B3442 : 0x66302934);
            line(m, x + 9, y + 9, names[i], 0xFFE8E1D8);
            line(m, l + 383, y + 9, ClientProgressionState.getAttribute(i) + " / 100", 0xFFFFD98A);
        }
        line(m, x, t + 255, "За очко: Сила +1% урона; Живучесть +0,5 HP.", 0xFFBDB6C5);
        line(m, x, t + 269, "За очко: Ловкость +0,25% скорости; Стойкость -0,5%.", 0xFFBDB6C5);
        line(m, x, t + 283, "Мастерство меча: " + ClientProgressionState.getSwordMasteryLevel(), 0xFFB9A5E8);
    }

    private void panel(MatrixStack m, int x, int y, int w, int h, String title, String value) {
        fill(m, x, y, x + w, y + h, 0xAA302A38);
        fill(m, x, y, x + 2, y + h, 0xFFC49A55);
        line(m, x + 10, y + 9, title, 0xFFFFD98A);
        line(m, x + 10, y + 25, value, 0xFFE8E1D8);
    }

    private String displayXp(long value) {
        return value == Long.MAX_VALUE ? "MAX" : Long.toString(value);
    }

    /** Compact dark-and-gold button skin shared by every ASTERIA hub control. */
    private static final class HubButton extends Button {
        private boolean selected;

        private HubButton(int x, int y, int width, int height,
                          net.minecraft.util.text.ITextComponent message, Button.IPressable action) {
            super(x, y, width, height, message, action);
        }

        @Override
        public void renderButton(MatrixStack matrix, int mouseX, int mouseY, float partialTicks) {
            if (!visible) return;
            boolean hovered = mouseX >= x && mouseY >= y
                    && mouseX < x + width && mouseY < y + height;
            int background = selected ? 0xFF463722 : !active ? 0xFF211E25
                    : hovered ? 0xFF39313D : 0xFF2C2731;
            int edge = selected ? 0xFFE2B96E : hovered ? 0xFFB88C4B : 0xFF62513A;
            AbstractGui.fill(matrix, x, y, x + width, y + height, background);
            AbstractGui.fill(matrix, x, y, x + width, y + 1, edge);
            AbstractGui.fill(matrix, x, y + height - 1, x + width, y + height, edge);
            AbstractGui.fill(matrix, x, y, x + 1, y + height, edge);
            AbstractGui.fill(matrix, x + width - 1, y, x + width, y + height, edge);
            int color = selected ? 0xFFFFD98A : active ? 0xFFE8E1D8 : 0xFF827B85;
            AbstractGui.drawCenteredString(matrix, Minecraft.getInstance().fontRenderer,
                    getMessage(), x + width / 2, y + (height - 8) / 2, color);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
