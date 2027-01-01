package de.lukas.nemosae2compat.mixin;

import appeng.client.gui.me.common.MEStorageScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Mixin(MEStorageScreen.class)
public abstract class MEStorageScreenMixin {

    @Shadow public abstract int getGuiLeft();
    @Shadow public abstract int getGuiTop();

    @Inject(method = "init", at = @At("TAIL"))
    private void addNemosButtonsToAE2(CallbackInfo ci) {
        AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;

        int baseX = this.getGuiLeft() + 175;
        int baseY = this.getGuiTop() + 60;

        // Sortieren A-Z
        screen.addRenderableWidget(
            Button.builder(Component.literal("A-Z"), btn -> sortInventory(screen, false))
                .pos(baseX, baseY)
                .size(18, 18)
                .build()
        );

        // Sortieren Z-A
        screen.addRenderableWidget(
            Button.builder(Component.literal("Z-A"), btn -> sortInventory(screen, true))
                .pos(baseX, baseY + 20)
                .size(18, 18)
                .build()
        );

        // Alles verschieben
        screen.addRenderableWidget(
            Button.builder(Component.literal("⇄"), btn -> moveAllItems(screen))
                .pos(baseX, baseY + 40)
                .size(18, 18)
                .build()
        );

        // Alles droppen
        screen.addRenderableWidget(
            Button.builder(Component.literal("🗑"), btn -> dropAllItems(screen))
                .pos(baseX, baseY + 60)
                .size(18, 18)
                .build()
        );
    }

    private void sortInventory(AbstractContainerScreen<?> screen, boolean descending) {
        List<Slot> playerSlots = new ArrayList<>();
        for (Slot slot : screen.getMenu().slots) {
            if (slot.getSlotIndex() >= 9 && slot.getSlotIndex() <= 44) {
                playerSlots.add(slot);
            }
        }

        playerSlots.sort((s1, s2) -> {
            ItemStack stack1 = s1.getItem();
            ItemStack stack2 = s2.getItem();
            
            if (stack1.isEmpty() && stack2.isEmpty()) return 0;
            if (stack1.isEmpty()) return 1;
            if (stack2.isEmpty()) return -1;
            
            String name1 = stack1.getDisplayName().getString();
            String name2 = stack2.getDisplayName().getString();
            
            return descending ? name2.compareTo(name1) : name1.compareTo(name2);
        });

        List<ItemStack> items = new ArrayList<>();
        for (Slot slot : playerSlots) {
            if (!slot.getItem().isEmpty()) {
                items.add(slot.getItem().copy());
            }
        }

        for (Slot slot : playerSlots) {
            slot.set(ItemStack.EMPTY);
        }

        int itemIndex = 0;
        for (Slot slot : playerSlots) {
            if (itemIndex < items.size()) {
                slot.set(items.get(itemIndex++));
            }
        }
    }

    private void moveAllItems(AbstractContainerScreen<?> screen) {
        for (Slot slot : screen.getMenu().slots) {
            if (slot.getSlotIndex() >= 9 && slot.getSlotIndex() <= 44) {
                if (!slot.getItem().isEmpty()) {
                    screen.getMenu().clicked(slot.index, 0, ClickType.QUICK_MOVE, screen.getMinecraft().player);
                }
            }
        }
    }

    private void dropAllItems(AbstractContainerScreen<?> screen) {
        for (Slot slot : screen.getMenu().slots) {
            if (slot.getSlotIndex() >= 9 && slot.getSlotIndex() <= 44) {
                if (!slot.getItem().isEmpty()) {
                    screen.getMenu().clicked(slot.index, 0, ClickType.THROW, screen.getMinecraft().player);
                }
            }
        }
    }
}
