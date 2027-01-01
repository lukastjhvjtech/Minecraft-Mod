package de.lukas.nemosae2compat.mixin;

import appeng.client.gui.me.common.MEStorageScreen;
import com.nemonotfound.nemos.inventory.sorting.factory.*;
import com.nemonotfound.nemos.inventory.sorting.models.*;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MEStorageScreen.class)
public abstract class MEStorageScreenMixin {

    @Inject(method = "init", at = @At("TAIL"))
    private void addNemosButtonsToAE2(CallbackInfo ci) {
        AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
        AbstractContainerMenu menu = screen.getMenu();

        SlotRange playerInvRange = new SlotRange(9, 44);

        int baseX = screen.getGuiLeft() + 175;
        int baseY = screen.getGuiTop() + 60;

        Position pos = new Position(baseX, baseY);
        Offset offset = new Offset(0, 0);
        Size size = new Size(18, 18);

        addButtonSafe(SortButtonFactory.getInstance(), playerInvRange, pos, offset, size, menu, screen);
        pos = new Position(baseX, baseY + 20);
        addButtonSafe(MoveSameButtonFactory.getInstance(), playerInvRange, pos, offset, size, menu, screen);
        pos = new Position(baseX, baseY + 40);
        addButtonSafe(MoveAllButtonFactory.getInstance(), playerInvRange, pos, offset, size, menu, screen);
        pos = new Position(baseX, baseY + 60);
        addButtonSafe(DropAllButtonFactory.getInstance(), playerInvRange, pos, offset, size, menu, screen);
    }

    private void addButtonSafe(ButtonFactory<?> factory, SlotRange range, Position pos, Offset offset, Size size, AbstractContainerMenu menu, AbstractContainerScreen<?> screen) {
        try {
            var button = factory.createButton(range, pos, offset, size, menu);
            if (button != null) {
                // Wrapper erstellt, der alle drei Interfaces implementiert
                AbstractWidget wrapper = new NemoButtonWrapper(
                    pos.x(), pos.y(), 18, 18, button
                );
                screen.addRenderableWidget(wrapper);
            }
        } catch (Exception e) {
            System.err.println("[Nemo's AE2 Compat] Button Fehler: " + e.getMessage());
        }
    }
    
    // Wrapper-Klasse, die alle drei Interfaces implementiert
    private static class NemoButtonWrapper extends AbstractWidget {
        private final Object nemoButton;
        
        NemoButtonWrapper(int x, int y, int width, int height, Object nemoButton) {
            super(x, y, width, height, Component.empty());
            this.nemoButton = nemoButton;
        }
        
        @Override
        protected void renderWidget(net.minecraft.client.gui.GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            if (nemoButton instanceof Renderable renderable) {
                renderable.render(guiGraphics, mouseX, mouseY, partialTick);
            }
        }
        
        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (nemoButton instanceof GuiEventListener listener) {
                return listener.mouseClicked(mouseX, mouseY, button);
            }
            return false;
        }
        
        @Override
        public NarratableEntry.NarrationPriority narrationPriority() {
            return NarratableEntry.NarrationPriority.NONE;
        }
        
        @Override
        public void updateNarration(net.minecraft.client.gui.narration.NarrationElementOutput output) {
            // Keine Narration
        }
    }
}
