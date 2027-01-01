package de.lukas.nemosae2compat.mixin;

import appeng.client.gui.me.common.MEStorageScreen;
import com.nemonotfound.nemos.inventory.sorting.factory.*;
import com.nemonotfound.nemos.inventory.sorting.models.*;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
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
                // Füge den Button als Widget hinzu (für Klicks)
                if (button instanceof GuiEventListener listener) {
                    screen.addWidget(listener);
                }
                // Füge den Button als Renderable hinzu (für Anzeige)
                if (button instanceof Renderable renderable) {
                    screen.addRenderableOnly(renderable);
                }
            }
        } catch (Exception e) {
            System.err.println("[Nemo's AE2 Compat] Button Fehler: " + e.getMessage());
        }
    }
}
