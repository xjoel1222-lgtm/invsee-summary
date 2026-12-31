package de.invsee.summary.mixin;

import net.minecraft.client.gui.screen.recipebook.RecipeBookWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RecipeBookWidget.class)
public interface RecipeBookWidgetAccessor {
	@Accessor("open") boolean invsee$isOpen();
	@Accessor("searchField") TextFieldWidget invsee$getSearchField();
}
