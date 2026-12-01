package xyz.dicedpixels.tessel.client.gui;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.GridLayout.RowHelper;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jspecify.annotations.Nullable;

public abstract class AbstractConfigScreen<L extends ContainerObjectSelectionList<?>> extends Screen {
    private final int columns;
    private final String modId;
    private final @Nullable Screen parent;

    protected AbstractConfigScreen(@Nullable Screen parent, String modId, Component title) {
        this(parent, modId, title, 2);
    }

    protected AbstractConfigScreen(@Nullable Screen parent, String modId, Component title, int columns) {
        super(title);
        this.parent = parent;
        this.modId = modId;
        this.columns = columns;
    }

    protected abstract void addButtons(RowHelper adder, L list);

    protected abstract L createList(int width, int height);

    @Override
    protected void init() {
        var list = createList(width, height - 65);
        addRenderableWidget(list);
        var grid = new GridLayout().spacing(5);
        var adder = grid.createRowHelper(columns);
        var titleRow = LinearLayout.horizontal().spacing(5);
        titleRow.addChild(new StringWidget(title, font));
        titleRow.addChild(new StringWidget(version().withStyle(ChatFormatting.GRAY), font));
        adder.addChild(titleRow, columns);
        addButtons(adder, list);
        grid.arrangeElements();
        grid.setPosition(10, height - grid.getHeight() - 10);
        grid.visitWidgets(this::addRenderableWidget);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    private MutableComponent version() {
        var version = FabricLoader.getInstance().getModContainer(modId)
            .map(container -> container.getMetadata().getVersion().getFriendlyString()).orElse("dev");
        return Component.literal(version);
    }
}
