package com.silverknight.client;

import com.silverknight.GearBoxes;
import com.silverknight.GearPayload;
import com.silverknight.Weapons;
import com.silverknight.mixin.HandledScreenAccessor;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

/** Two extra equipment boxes (belt and gun sling) in the inventory. */
final class GearButtons {
    static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            boolean survival = screen instanceof InventoryScreen;
            if (!survival && !(screen instanceof CreativeInventoryScreen)) return;
            Box belt = new Box(0);
            Box sling = new Box(1);
            Screens.getButtons(screen).add(belt);
            Screens.getButtons(screen).add(sling);
            // the panel moves when the recipe book opens, so place the boxes every frame
            ScreenEvents.beforeRender(screen).register((s, context, mouseX, mouseY, delta) -> {
                HandledScreenAccessor panel = (HandledScreenAccessor) s;
                // survival: the empty column right of the character; creative: left of the window
                int x = panel.silverknight$x() + (survival ? 76 : -22);
                int y = panel.silverknight$y() + (survival ? 7 : 20);
                belt.setPosition(x, y);
                sling.setPosition(x, y + 18);
            });
        });
    }

    private static final class Box extends ClickableWidget {
        private final int index;

        Box(int index) {
            super(0, 0, 18, 18, Text.translatable(index == 0 ? "gui.silverknight.belt" : "gui.silverknight.sling"));
            this.index = index;
            setTooltip(Tooltip.of(getMessage()));
        }

        @Override
        protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
            int x = getX(), y = getY();
            context.fill(x, y, x + 18, y + 18, 0xFF373737);
            context.fill(x + 1, y + 1, x + 18, y + 18, 0xFFFFFFFF);
            context.fill(x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);
            var player = MinecraftClient.getInstance().player;
            var slot = player == null ? null : GearBoxes.slot(player, index);
            ItemStack worn = slot == null ? ItemStack.EMPTY : slot.getStack(0);
            if (worn.isEmpty()) {
                // faded hint of what belongs here
                context.drawItem(new ItemStack(index == 0 ? Weapons.SWORD_BELT : Weapons.GUN_SLING), x + 1, y + 1);
                context.getMatrices().push();
                context.getMatrices().translate(0, 0, 200);
                context.fill(x + 1, y + 1, x + 17, y + 17, 0xB08B8B8B);
                context.getMatrices().pop();
            } else {
                context.drawItem(worn, x + 1, y + 1);
            }
            if (isHovered()) context.fill(x + 1, y + 1, x + 17, y + 17, 0x60FFFFFF);
        }

        @Override
        public void onClick(double mouseX, double mouseY) {
            ClientPlayNetworking.send(new GearPayload(index));
        }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder builder) {
            appendDefaultNarrations(builder);
        }
    }

    private GearButtons() {
    }
}
