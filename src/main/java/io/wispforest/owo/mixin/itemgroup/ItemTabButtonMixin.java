package io.wispforest.owo.mixin.itemgroup;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.wispforest.owo.itemgroup.Icon;
import io.wispforest.owo.util.pond.OwoItemTabButtonExtension;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ItemTabButton;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemTabButton.class)
public abstract class ItemTabButtonMixin implements OwoItemTabButtonExtension {

    @Unique
    private @Nullable Icon owo$customIcon;

    @Override
    public void owo$setIcon(Icon icon) {
        this.owo$customIcon = icon;
    }

    @WrapOperation(
        method = "extractWidgetRenderState",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fakeItem(Lnet/minecraft/world/item/ItemStack;II)V", ordinal = 0)
    )
    private void owo$drawIcon(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, Operation<Void> original) {
        if (this.owo$customIcon == null) {
            original.call(graphics, stack, x, y);
        } else {
            this.owo$customIcon.render(graphics, x, y, graphics.mouseX(), graphics.mouseY(), graphics.partialTicks());
        }
    }
}
