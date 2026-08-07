package com.github.yimeng261.tlmattributedisplay.client.gui;

import com.github.yimeng261.tlmattributedisplay.TlmAtrributeDisplay;
import com.github.yimeng261.tlmattributedisplay.client.gui.widget.MaidAttributeActionButton;
import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.maid.AbstractMaidContainerGui;
import com.github.yimeng261.tlmattributedisplay.client.gui.widget.MaidAttributeGroupButton;
import com.github.yimeng261.tlmattributedisplay.client.gui.widget.MaidAttributeTabButton;
import com.github.yimeng261.tlmattributedisplay.config.ModConfig;
import com.github.yimeng261.tlmattributedisplay.data.MaidAttributeDisplayConfig;
import com.github.yimeng261.tlmattributedisplay.inventory.MaidAttributeContainer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class MaidAttributeScreen extends AbstractMaidContainerGui<MaidAttributeContainer> {
    private static final DecimalFormat ATTRIBUTE_FORMAT = new DecimalFormat("#.##", new DecimalFormatSymbols(Locale.ROOT));
    private static final String FAVORITES_NAMESPACE = TlmAtrributeDisplay.MOD_ID + ":favorites";
    private static final int GROUP_TITLE_Y = 34;
    private static final int GROUP_BUTTON_X = 88;
    private static final int FAVORITE_BUTTON_Y = 38;
    private static final int GROUP_BUTTON_Y = 68;
    private static final int GROUP_BUTTON_SIZE = 18;
    private static final int GROUP_BUTTON_GAP = 4;
    private static final int GROUP_BUTTON_VISIBLE = 4;
    private static final int GROUP_BUTTON_MAX = 20;
    private static final int LIST_X = 114;
    private static final int LIST_Y = 45;
    private static final int LIST_WIDTH = 130;
    private static final int TEXT_PADDING_X = 4;
    private static final int ROW_BORDER_SIZE = 1;
    private static final int ROW_SPACING = 2;
    private static final int ROW_FRAME_HEIGHT = 12;
    private static final int ROW_HEIGHT = ROW_FRAME_HEIGHT + ROW_SPACING;
    private static final int ROW_BORDER_COLOR = 0xFF8A7F72;
    private static final int ROW_BACKGROUND_COLOR = 0x55F2E8D9;
    private static final int ROW_HOVER_BACKGROUND_COLOR = 0x88FFF4DF;
    private static final int ROW_ACTION_BUTTON_SIZE = 12;
    private static final int ROW_ACTION_BUTTON_GAP = 4;
    private static final int PAGE_BUTTON_SIZE = 12;
    private static final int PAGE_BUTTON_GAP = 10;

    private int page;
    private int groupScrollOffset;
    @Nullable
    private String selectedNamespace;
    @Nullable
    private MaidAttributeEntry hoveredEntry;
    @Nullable
    private Button previousPageButton;
    @Nullable
    private Button nextPageButton;
    private final List<Button> groupButtons = new ArrayList<>();
    private final List<Button> rowActionButtons = new ArrayList<>();
    @Nullable
    private Button favoriteGroupButton;

    public MaidAttributeScreen(MaidAttributeContainer menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void initAdditionWidgets() {
        groupButtons.clear();
        rowActionButtons.clear();
        favoriteGroupButton = null;
        this.addRenderableWidget(new MaidAttributeTabButton(leftPos, topPos, false, button -> {
        }));
        int pageControlY = getPageControlY() + 4;
        int nextPageX = leftPos + LIST_X + LIST_WIDTH - PAGE_BUTTON_SIZE - 1;
        int previousPageX = nextPageX - PAGE_BUTTON_SIZE - PAGE_BUTTON_GAP;
        previousPageButton = this.addRenderableWidget(Button.builder(Component.literal("<"), button -> changePage(-1))
                .pos(previousPageX, pageControlY)
                .size(PAGE_BUTTON_SIZE, PAGE_BUTTON_SIZE)
                .build());
        nextPageButton = this.addRenderableWidget(Button.builder(Component.literal(">"), button -> changePage(1))
                .pos(nextPageX, pageControlY)
                .size(PAGE_BUTTON_SIZE, PAGE_BUTTON_SIZE)
                .build());
        refreshDynamicButtons();
    }

    @Override
    protected void renderAddition(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        MaidAttributeGroup selectedGroup = getSelectedGroup();
        hoveredEntry = null;
        int pageSize = getPageSize();
        int entryCount = selectedGroup == null ? 0 : selectedGroup.entries().size();
        int pageCount = Math.max((entryCount - 1) / pageSize + 1, 1);
        page = Mth.clamp(page, 0, pageCount - 1);
        updatePageButtons(pageCount);

        int x = leftPos + LIST_X;
        int textX = x + TEXT_PADDING_X;
        int y = topPos + LIST_Y;
        if (selectedGroup != null) {
            graphics.drawString(font, Component.literal(selectedGroup.displayName()), x, topPos + GROUP_TITLE_Y, 0x8A5A2B, false);
        }

        if (selectedGroup == null || selectedGroup.entries().isEmpty()) {
            Component emptyText = FAVORITES_NAMESPACE.equals(selectedNamespace)
                    ? Component.translatable("gui.tlm_atrribute_display.group.favorites.empty")
                    : Component.translatable("gui.tlm_atrribute_display.attribute.no_data");
            graphics.drawString(font, emptyText, x, y, 0x666666, false);
            return;
        }

        int start = page * pageSize;
        int end = Math.min(start + pageSize, selectedGroup.entries().size());
        for (int index = start; index < end; index++) {
            int row = index - start;
            int rowY = y + row * ROW_HEIGHT;
            MaidAttributeEntry entry = selectedGroup.entries().get(index);
            Attribute attribute = entry.resolve();
            if (attribute == null) {
                continue;
            }
            Holder<Attribute> holder = BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attribute);
            double value = maid.getAttributeValue(holder) + entry.intrinsic();
            Component line = Component.translatable("attribute.modifier.equals." + (entry.usePercent() ? 1 : 0),
                    ATTRIBUTE_FORMAT.format(entry.usePercent() ? value * 100 : value),
                    Component.translatable(attribute.getDescriptionId()));
            boolean hovered = isHoveringRow(mouseX, mouseY, textX, rowY, line);
            drawRowFrame(graphics, x - ROW_BORDER_SIZE, rowY - ROW_BORDER_SIZE, LIST_WIDTH, ROW_FRAME_HEIGHT, hovered);
            graphics.drawString(font, line, textX, rowY + 1, 0x303030, false);
            if (hovered) {
                hoveredEntry = entry;
            }
        }

        if (pageCount > 1) {
            graphics.drawString(font,
                    Component.translatable("gui.tlm_atrribute_display.attribute.page", page + 1, pageCount),
                    x, getPageControlY() + 6, 0x666666, false);
        }
    }

    @Override
    protected void renderAdditionTransTooltip(GuiGraphics graphics, int x, int y) {
        if (hoveredEntry != null) {
            graphics.renderComponentTooltip(font, getAttributeDetail(hoveredEntry), x, y);
        }
    }

    private void changePage(int offset) {
        MaidAttributeGroup selectedGroup = getSelectedGroup();
        int entryCount = selectedGroup == null ? 0 : selectedGroup.entries().size();
        int pageCount = Math.max((entryCount - 1) / getPageSize() + 1, 1);
        int nextPage = Mth.clamp(page + offset, 0, pageCount - 1);
        if (nextPage != page) {
            page = nextPage;
            rebuildRowActionButtons();
        }
        updatePageButtons(pageCount);
    }

    private void updatePageButtons(int pageCount) {
        if (previousPageButton != null) {
            boolean enabled = pageCount > 1 && page > 0;
            previousPageButton.visible = pageCount > 1;
            previousPageButton.active = enabled;
        }
        if (nextPageButton != null) {
            boolean enabled = pageCount > 1 && page < pageCount - 1;
            nextPageButton.visible = pageCount > 1;
            nextPageButton.active = enabled;
        }
    }

    private int getPageSize() {
        return ModConfig.CLIENT.attributeLinePerPage.get();
    }

    private List<MaidAttributeEntry> getDisplayEntries() {
        List<MaidAttributeEntry> source = MaidAttributeDisplayConfig.get(maid);
        List<MaidAttributeEntry> result = new ArrayList<>(source.size());
        for (MaidAttributeEntry entry : source) {
            Attribute attribute = entry.resolve();
            if (attribute != null && I18n.exists(attribute.getDescriptionId())) {
                result.add(entry);
            }
        }
        result.sort(Comparator
                .comparing((MaidAttributeEntry entry) -> getNamespace(entry.resolve()))
                .thenComparing(entry -> I18n.get(entry.resolve().getDescriptionId())));
        return result;
    }

    private List<MaidAttributeGroup> getDisplayGroups() {
        List<MaidAttributeEntry> entries = getDisplayEntries();
        Map<String, List<MaidAttributeEntry>> grouped = new LinkedHashMap<>();
        for (MaidAttributeEntry entry : entries) {
            grouped.computeIfAbsent(getNamespace(entry.resolve()), key -> new ArrayList<>()).add(entry);
        }

        List<MaidAttributeGroup> groups = new ArrayList<>();
        for (Map.Entry<String, List<MaidAttributeEntry>> group : grouped.entrySet()) {
            ItemStack icon = resolveGroupIcon(group.getKey());
            if (icon.isEmpty()) {
                continue;
            }
            groups.add(new MaidAttributeGroup(
                    group.getKey(),
                    getModDisplayName(group.getKey()),
                    icon,
                    group.getValue()
            ));
            if (groups.size() >= GROUP_BUTTON_MAX) {
                break;
            }
        }
        return groups;
    }

    @Nullable
    private MaidAttributeGroup getSelectedGroup() {
        if (FAVORITES_NAMESPACE.equals(selectedNamespace)) {
            return new MaidAttributeGroup(
                    FAVORITES_NAMESPACE,
                    I18n.get("gui.tlm_atrribute_display.group.favorites"),
                    Items.NETHER_STAR.getDefaultInstance(),
                    getFavoriteEntries(getDisplayEntries())
            );
        }
        List<MaidAttributeGroup> groups = getDisplayGroups();
        if (groups.isEmpty()) {
            return null;
        }
        for (MaidAttributeGroup group : groups) {
            if (group.namespace().equals(selectedNamespace)) {
                return group;
            }
        }
        return groups.get(0);
    }

    private boolean isHoveringRow(int mouseX, int mouseY, int rowX, int rowY, Component line) {
        return mouseX >= rowX
                && mouseX <= rowX + Math.min(font.width(line), LIST_WIDTH)
                && mouseY >= rowY - 1
                && mouseY < rowY + ROW_FRAME_HEIGHT;
    }

    private void drawRowFrame(GuiGraphics graphics, int x, int y, int width, int height, boolean hovered) {
        int background = hovered ? ROW_HOVER_BACKGROUND_COLOR : ROW_BACKGROUND_COLOR;
        graphics.fill(x + ROW_BORDER_SIZE, y + ROW_BORDER_SIZE, x + width - ROW_BORDER_SIZE, y + height - ROW_BORDER_SIZE, background);
        graphics.fill(x, y, x + width, y + ROW_BORDER_SIZE, ROW_BORDER_COLOR);
        graphics.fill(x, y + height - ROW_BORDER_SIZE, x + width, y + height, ROW_BORDER_COLOR);
        graphics.fill(x, y, x + ROW_BORDER_SIZE, y + height, ROW_BORDER_COLOR);
        graphics.fill(x + width - ROW_BORDER_SIZE, y, x + width, y + height, ROW_BORDER_COLOR);
    }

    private int getPageControlY() {
        return topPos + LIST_Y + getPageSize() * ROW_HEIGHT - 2;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (isInsideGroupBar(mouseX, mouseY)) {
            List<MaidAttributeGroup> groups = getDisplayGroups();
            if (groups.size() > GROUP_BUTTON_VISIBLE) {
                int direction = scrollY > 0 ? -1 : 1;
                int nextOffset = Mth.clamp(groupScrollOffset + direction, 0, groups.size() - GROUP_BUTTON_VISIBLE);
                if (nextOffset != groupScrollOffset) {
                    groupScrollOffset = nextOffset;
                    rebuildGroupButtons();
                    return true;
                }
            }
        }
        if (isInsideAttributeList(mouseX, mouseY)) {
            MaidAttributeGroup selectedGroup = getSelectedGroup();
            int pageCount = getPageCount(selectedGroup);
            if (pageCount > 1) {
                int direction = scrollY > 0 ? -1 : 1;
                int nextPage = Mth.clamp(page + direction, 0, pageCount - 1);
                if (nextPage != page) {
                    page = nextPage;
                    rebuildRowActionButtons();
                    updatePageButtons(pageCount);
                    return true;
                }
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private String getNamespace(@Nullable Attribute attribute) {
        if (attribute == null) {
            return "";
        }
        var key = BuiltInRegistries.ATTRIBUTE.getKey(attribute);
        return key == null ? "" : key.getNamespace();
    }

    private String getModDisplayName(String namespace) {
        if ("minecraft".equals(namespace)) {
            return "Minecraft";
        }
        if ("neoforge".equals(namespace)) {
            return "NeoForge";
        }
        return ModList.get().getModContainerById(namespace)
                .map(container -> container.getModInfo().getDisplayName())
                .orElse(namespace);
    }

    private ItemStack resolveGroupIcon(String namespace) {
        if ("minecraft".equals(namespace)) {
            return Blocks.GRASS_BLOCK.asItem().getDefaultInstance();
        }
        if ("neoforge".equals(namespace)) {
            return Items.ANVIL.getDefaultInstance();
        }
        for (var entry : BuiltInRegistries.CREATIVE_MODE_TAB.entrySet()) {
            if (namespace.equals(entry.getKey().location().getNamespace())) {
                ItemStack icon = entry.getValue().getIconItem();
                if (!icon.isEmpty()) {
                    return icon;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    private boolean isInsideGroupBar(double mouseX, double mouseY) {
        int x = leftPos + GROUP_BUTTON_X;
        int y = topPos + GROUP_BUTTON_Y;
        int height = GROUP_BUTTON_VISIBLE * GROUP_BUTTON_SIZE + (GROUP_BUTTON_VISIBLE - 1) * GROUP_BUTTON_GAP;
        return mouseX >= x
                && mouseX < x + GROUP_BUTTON_SIZE
                && mouseY >= y
                && mouseY < y + height;
    }

    private boolean isInsideAttributeList(double mouseX, double mouseY) {
        int x = leftPos + LIST_X - ROW_BORDER_SIZE;
        int y = topPos + LIST_Y - ROW_BORDER_SIZE;
        int width = LIST_WIDTH;
        int height = getPageSize() * ROW_HEIGHT;
        return mouseX >= x
                && mouseX < x + width
                && mouseY >= y
                && mouseY < y + height;
    }

    private void refreshDynamicButtons() {
        clampPage();
        rebuildGroupButtons();
        rebuildRowActionButtons();
        updatePageButtons(getPageCount(getSelectedGroup()));
    }

    private void rebuildGroupButtons() {
        if (favoriteGroupButton != null) {
            removeWidget(favoriteGroupButton);
            favoriteGroupButton = null;
        }
        for (Button button : groupButtons) {
            removeWidget(button);
        }
        groupButtons.clear();
        favoriteGroupButton = this.addRenderableWidget(new MaidAttributeGroupButton(
                leftPos + GROUP_BUTTON_X,
                topPos + FAVORITE_BUTTON_Y,
                GROUP_BUTTON_SIZE,
                FAVORITES_NAMESPACE.equals(selectedNamespace),
                Items.NETHER_STAR.getDefaultInstance(),
                List.of(Component.translatable("gui.tlm_atrribute_display.group.favorites")),
                button -> {
                    selectedNamespace = FAVORITES_NAMESPACE;
                    page = 0;
                    refreshDynamicButtons();
                }
        ));
        List<MaidAttributeGroup> groups = getDisplayGroups();
        if (!groups.isEmpty() && !FAVORITES_NAMESPACE.equals(selectedNamespace)
                && groups.stream().noneMatch(group -> group.namespace().equals(selectedNamespace))) {
            selectedNamespace = groups.get(0).namespace();
        }
        groupScrollOffset = Mth.clamp(groupScrollOffset, 0, Math.max(groups.size() - GROUP_BUTTON_VISIBLE, 0));
        int visibleEnd = Math.min(groupScrollOffset + GROUP_BUTTON_VISIBLE, groups.size());
        for (int i = groupScrollOffset; i < visibleEnd; i++) {
            MaidAttributeGroup group = groups.get(i);
            int visibleIndex = i - groupScrollOffset;
            int buttonY = topPos + GROUP_BUTTON_Y + visibleIndex * (GROUP_BUTTON_SIZE + GROUP_BUTTON_GAP);
            groupButtons.add(this.addRenderableWidget(new MaidAttributeGroupButton(
                    leftPos + GROUP_BUTTON_X,
                    buttonY,
                    GROUP_BUTTON_SIZE,
                    group.namespace().equals(selectedNamespace),
                    group.icon(),
                    List.of(Component.literal(group.displayName())),
                    button -> {
                        selectedNamespace = group.namespace();
                        page = 0;
                        refreshDynamicButtons();
                    }
            )));
        }
    }

    private void rebuildRowActionButtons() {
        for (Button button : rowActionButtons) {
            removeWidget(button);
        }
        rowActionButtons.clear();
        MaidAttributeGroup selectedGroup = getSelectedGroup();
        if (selectedGroup == null || selectedGroup.entries().isEmpty()) {
            return;
        }
        int pageSize = getPageSize();
        int start = page * pageSize;
        int end = Math.min(start + pageSize, selectedGroup.entries().size());
        int buttonX = leftPos + LIST_X + LIST_WIDTH - ROW_BORDER_SIZE - ROW_ACTION_BUTTON_SIZE;
        for (int index = start; index < end; index++) {
            int row = index - start;
            int buttonY = topPos + LIST_Y + row * ROW_HEIGHT - 1;
            MaidAttributeEntry entry = selectedGroup.entries().get(index);
            boolean favorite = isFavorite(entry);
            Component message = Component.literal(favorite ? "-" : "+");
            Component tooltip = Component.translatable(favorite
                    ? "gui.tlm_atrribute_display.attribute.favorite.remove"
                    : "gui.tlm_atrribute_display.attribute.favorite.add");
            rowActionButtons.add(this.addRenderableWidget(new MaidAttributeActionButton(
                    buttonX,
                    buttonY,
                    ROW_ACTION_BUTTON_SIZE,
                    message,
                    List.of(tooltip),
                    button -> toggleFavorite(entry)
            )));
        }
    }

    private List<MaidAttributeEntry> getFavoriteEntries(List<MaidAttributeEntry> entries) {
        Set<String> favorites = getFavoriteAttributeIds();
        List<MaidAttributeEntry> result = new ArrayList<>();
        for (MaidAttributeEntry entry : entries) {
            String key = getAttributeKey(entry.resolve());
            if (key != null && favorites.contains(key)) {
                result.add(entry);
            }
        }
        return result;
    }

    private Set<String> getFavoriteAttributeIds() {
        return new LinkedHashSet<>(ModConfig.CLIENT.favoriteAttributes.get());
    }

    private boolean isFavorite(MaidAttributeEntry entry) {
        String key = getAttributeKey(entry.resolve());
        return key != null && getFavoriteAttributeIds().contains(key);
    }

    private void toggleFavorite(MaidAttributeEntry entry) {
        String key = getAttributeKey(entry.resolve());
        if (key == null) {
            return;
        }
        Set<String> favorites = getFavoriteAttributeIds();
        if (!favorites.add(key)) {
            favorites.remove(key);
        }
        ModConfig.CLIENT.favoriteAttributes.set(new ArrayList<>(favorites));
        clampPage();
        rebuildRowActionButtons();
        updatePageButtons(getPageCount(getSelectedGroup()));
    }

    private void clampPage() {
        page = Mth.clamp(page, 0, getPageCount(getSelectedGroup()) - 1);
    }

    private int getPageCount(@Nullable MaidAttributeGroup group) {
        int entryCount = group == null ? 0 : group.entries().size();
        return Math.max((entryCount - 1) / getPageSize() + 1, 1);
    }

    @Nullable
    private String getAttributeKey(@Nullable Attribute attribute) {
        var key = BuiltInRegistries.ATTRIBUTE.getKey(attribute);
        return key == null ? null : key.toString();
    }

    private List<Component> getAttributeDetail(MaidAttributeEntry entry) {
        List<Component> result = new ArrayList<>(getAttributeDetail(entry.resolve()));
        if (entry.intrinsic() != 0) {
            result.add(1, Component.translatable("gui.tlm_atrribute_display.attribute.intrinsic",
                    fmtNumber("%s", entry.intrinsic())).withStyle(ChatFormatting.BLUE));
        }
        return result;
    }

    private List<Component> getAttributeDetail(@Nullable Attribute attribute) {
        if (attribute == null) {
            return List.of();
        }
        Holder<Attribute> holder = BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attribute);
        AttributeInstance instance = maid.getAttribute(holder);
        if (instance == null) {
            return List.of();
        }

        var additions = instance.getModifiers().stream()
                .filter(m -> m.operation() == AttributeModifier.Operation.ADD_VALUE)
                .toList();
        var multiplyBase = instance.getModifiers().stream()
                .filter(m -> m.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_BASE)
                .toList();
        var multiplyTotal = instance.getModifiers().stream()
                .filter(m -> m.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                .toList();

        double base = instance.getBaseValue();
        double addValue = 0;
        double multBaseValue = 0;
        double multTotalValue = 1;

        for (AttributeModifier modifier : additions) {
            addValue += modifier.amount();
        }
        for (AttributeModifier modifier : multiplyBase) {
            multBaseValue += modifier.amount();
        }
        for (AttributeModifier modifier : multiplyTotal) {
            multTotalValue *= 1 + modifier.amount();
        }

        double total = (base + addValue) * (1 + multBaseValue) * multTotalValue;
        List<Component> result = new ArrayList<>();
        result.add(Component.translatable(attribute.getDescriptionId()).withStyle(ChatFormatting.GOLD));
        boolean shift = Screen.hasShiftDown();
        result.add(Component.translatable("gui.tlm_atrribute_display.attribute.base", fmtNumber("%s", base)).withStyle(ChatFormatting.BLUE));
        result.add(Component.translatable("gui.tlm_atrribute_display.attribute.add", fmtNumberSigned("%s", addValue)).withStyle(ChatFormatting.BLUE));
        if (shift) {
            for (AttributeModifier modifier : additions) {
                result.add(fmtNumberSigned("%s", modifier.amount()).append(name(modifier)));
            }
        }
        result.add(Component.translatable("gui.tlm_atrribute_display.attribute.mult_base", fmtNumberSigned("%s%%", multBaseValue * 100)).withStyle(ChatFormatting.BLUE));
        if (shift) {
            for (AttributeModifier modifier : multiplyBase) {
                result.add(fmtNumberSigned("%s%%", modifier.amount() * 100).append(name(modifier)));
            }
        }
        result.add(Component.translatable("gui.tlm_atrribute_display.attribute.mult_total", fmtNumber("x%s", multTotalValue)).withStyle(ChatFormatting.BLUE));
        if (shift) {
            for (AttributeModifier modifier : multiplyTotal) {
                result.add(fmtNumber("x%s", 1 + modifier.amount()).append(name(modifier)));
            }
        }
        result.add(Component.translatable("gui.tlm_atrribute_display.attribute.format",
                fmtNumber("%s", base),
                fmtNumberSigned("%s", addValue),
                fmtNumberSigned("%s", multBaseValue),
                fmtNumber("%s", multTotalValue),
                fmtNumber("%s", total)));
        if (!shift) {
            result.add(Component.translatable("gui.tlm_atrribute_display.attribute.detail").withStyle(ChatFormatting.GRAY));
        }
        return result;
    }

    private static MutableComponent fmtNumber(String base, double value) {
        return Component.literal(String.format(base, ATTRIBUTE_FORMAT.format(value))).withStyle(ChatFormatting.GREEN);
    }

    private static MutableComponent fmtNumberSigned(String base, double value) {
        if (value >= 0) {
            return Component.literal(String.format("+" + base, ATTRIBUTE_FORMAT.format(value))).withStyle(ChatFormatting.GREEN);
        }
        return Component.literal(String.format("-" + base, ATTRIBUTE_FORMAT.format(-value))).withStyle(ChatFormatting.RED);
    }

    private static MutableComponent name(AttributeModifier modifier) {
        return Component.literal("  (" + modifier.id() + ")").withStyle(ChatFormatting.DARK_GRAY);
    }

    private record MaidAttributeGroup(String namespace, String displayName, ItemStack icon, List<MaidAttributeEntry> entries) {
    }
}
