package de.lukas.nemosae2compat.mixin;

import appeng.client.gui.me.common.MEStorageScreen;
import com.nemonotfound.nemos.inventory.sorting.factory.*;
import com.nemonotfound.nemos.inventory.sorting.models.*;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MEStorageScreen.class)
public abstract class MEStorageScreenMixin {

    // @Shadow macht protected/public Methoden der Eltern-Klassen im Mixin verfügbar
    @Shadow public abstract AbstractContainerMenu getMenu();
    @Shadow public abstract int getGuiLeft();
    @Shadow public abstract int getGuiTop();

    @Shadow
    protected abstract <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(T widget);

    @Inject(method = "init", at = @At("TAIL"))
    private void addNemosButtonsToAE2(CallbackInfo ci) {
        AbstractContainerMenu menu = this.getMenu();

        // Slots 9-44 = Spieler-Inventar (schützt das ME-Netzwerk!)
        SlotRange playerInvRange = new SlotRange(9, 44);

        int baseX = this.getGuiLeft() + 175;
        int baseY = this.getGuiTop() + 60;

        Offset offset = new Offset(0, 0);
        Size size = new Size(18, 18, 18); // width, height, defaultSize

        this.addRenderableWidget(
            SortButtonFactory.getInstance()
                .createButton(playerInvRange, new Position(baseX, baseY), offset, size, menu)
        );
        this.addRenderableWidget(
            MoveSameButtonFactory.getInstance()
                .createButton(playerInvRange, new Position(baseX, baseY + 20), offset, size, menu)
        );
        this.addRenderableWidget(
            MoveAllButtonFactory.getInstance()
                .createButton(playerInvRange, new Position(baseX, baseY + 40), offset, size, menu)
        );
        this.addRenderableWidget(
            DropAllButtonFactory.getInstance()
                .createButton(playerInvRange, new Position(baseX, baseY + 60), offset, size, menu)
        );
    }
}
