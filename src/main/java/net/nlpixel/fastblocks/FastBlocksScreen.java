package net.nlpixel.fastblocks;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class FastBlocksScreen extends Screen {
    private final List<ButtonWidget> itemButtons = new ArrayList<>();
    private String search = "";
    private int page = 0;

    public FastBlocksScreen() {
        super(Text.literal("Fast Blocks Settings"));
    }

    @Override
    protected void init() {
        itemButtons.clear();
        int left = this.width / 2 - 155;

        this.addDrawableChild(new SliderWidget(left, 8, 310, 20, Text.empty(), FastBlocks.placeDelay / 4.0) {
            { updateMessage(); }
            @Override
            protected void updateMessage() {
                this.setMessage(Text.literal("Placement Delay: " + FastBlocks.placeDelay));
            }
            @Override
            protected void applyValue() {
                FastBlocks.placeDelay = (int) Math.round(this.value * 4);
            }
        });

        TextFieldWidget box = new TextFieldWidget(this.textRenderer, left, 32, 310, 20, Text.literal("Search"));
        box.setText(search);
        box.setPlaceholder(Text.literal("Search blocks and items..."));
        box.setChangedListener(text -> {
            search = text;
            page = 0;
            refresh();
        });
        this.addDrawableChild(box);
        this.setInitialFocus(box);

        int bottom = this.height - 26;
        addButton(left, bottom, 70, "< Prev", () -> { page--; refresh(); });
        addButton(left + 75, bottom, 70, "Next >", () -> { page++; refresh(); });
        addButton(left + 150, bottom, 85, "Clear all", () -> { FastBlocks.fastItems.clear(); refresh(); });
        addButton(left + 240, bottom, 70, "Done", this::close);

        refresh();
    }

    private ButtonWidget addButton(int x, int y, int w, String label, Runnable action) {
        return this.addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run())
                .dimensions(x, y, w, 20).build());
    }

    // Rebuilds only the item buttons, so the search box keeps focus.
    private void refresh() {
        itemButtons.forEach(this::remove);
        itemButtons.clear();

        String query = search.toLowerCase(Locale.ROOT).trim();
        List<Item> matches = Registries.ITEM.stream()
                .filter(item -> item != Items.AIR)
                .filter(item -> item.getName().getString().toLowerCase(Locale.ROOT).contains(query))
                // picked ones first
                .sorted(Comparator.comparing((Item item) -> !FastBlocks.fastItems.contains(id(item))))
                .toList();

        int perPage = Math.max(1, (this.height - 86) / 22) * 2;
        page = Math.max(0, Math.min(page, (matches.size() - 1) / perPage));

        for (int i = 0; i < perPage && page * perPage + i < matches.size(); i++) {
            Item item = matches.get(page * perPage + i);
            int x = this.width / 2 - 155 + (i % 2) * 157;
            int y = 58 + (i / 2) * 22;
            itemButtons.add(this.addDrawableChild(ButtonWidget.builder(label(item), button -> {
                if (!FastBlocks.fastItems.remove(id(item))) FastBlocks.fastItems.add(id(item));
                button.setMessage(label(item));
            }).dimensions(x, y, 153, 20).build()));
        }
    }

    private static String id(Item item) {
        return Registries.ITEM.getId(item).toString();
    }

    private static Text label(Item item) {
        String mark = FastBlocks.fastItems.contains(id(item)) ? "§a[ON] §r" : "";
        return Text.literal(mark + item.getName().getString());
    }

    @Override
    public void removed() {
        FastBlocks.save();
    }

    @Override
    public boolean shouldPause() { return false; }
}
