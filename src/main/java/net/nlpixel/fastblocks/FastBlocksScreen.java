package net.nlpixel.fastblocks;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class FastBlocksScreen extends Screen {
    public FastBlocksScreen() {
        super(Text.literal("Fast Blocks Settings"));
    }

    @Override
    protected void init() {
        this.addDrawableChild(new SliderWidget(this.width / 2 - 100, this.height / 2, 200, 20, Text.empty(), FastBlocks.placeDelay / 4.0) {
            { updateMessage(); }
            @Override
            protected void updateMessage() {
                this.setMessage(Text.literal("Placement Delay: " + FastBlocks.placeDelay));
            }
            @Override
            protected void applyValue() {
                FastBlocks.placeDelay = (int) (this.value * 4);
            }
        });
    }

    @Override
    public boolean shouldPause() { return false; }
}