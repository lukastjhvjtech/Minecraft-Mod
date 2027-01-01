package de.lukas.nemosae2compat.mixin;

import appeng.client.gui.me.common.MEStorageScreen;
import com.nemonotfound.nemos.inventory.sorting.factory.*;
import com.nemonotfound.nemos.inventory.sorting.models.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MEStorageScreen.class)
public abstract class MEStorageScreenMixin {

    @Inject(method = "init", at = @At("TAIL"))
    private void addNemosButtonsToAE2(CallbackInfo ci) {
        // 'this' ist hier MEStorageScreen - Zugriff auf protected Methoden möglich!
        AbstractContainerMenu menu = this.getMenu();

        // Slots 9-44 = Spieler-Inventar (Hauptinventar + Hotbar)
        SlotRange playerInvRange = new SlotRange(9, 44);

        // Positionierung: Rechts neben dem Spieler-Inventar im AE2 Terminal
        int baseX = this.getGuiLeft() + 175;
        int baseY = this.getGuiTop() + 60;

        Position pos = new Position(baseX, baseY);
        Offset offset = new Offset(0, 0);
        Size size = new Size(18, 18, 18); // 3 Parameter: width, height, defaultSize

        // Buttons hinzufügen (Nemo's originale Buttons!)
        this.addRenderableWidget(
            SortButtonFactory.getInstance().createButton(playerInvRange, pos, offset, size, menu)
        );

        pos = new Position(baseX, baseY + 20);
        this.addRenderableWidget(
            MoveSameButtonFactory.getInstance().createButton(playerInvRange, pos, offset, size, menu)
        );

        pos = new Position(baseX, baseY + 40);
        this.addRenderableWidget(
            MoveAllButtonFactory.getInstance().createButton(playerInvRange, pos, offset, size, menu)
        );

        pos = new Position(baseX, baseY + 60);
        this.addRenderableWidget(
            DropAllButtonFactory.getInstance().createButton(playerInvRange, pos, offset, size, menu)
        );
    }
}
