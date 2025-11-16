package cowaug.simplehud.mixin.client;

import cowaug.simplehud.helper.Helper;
import net.fabricmc.fabric.api.item.v1.FabricItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@SuppressWarnings("unused")
@Mixin(ItemStack.class)
public abstract class ItemStackTooltipMixin implements FabricItemStack {
    @Shadow
    public abstract boolean isDamageable();

    @Inject(method = "getTooltip", at = @At("RETURN"))
    public void getTooltip(Item.TooltipContext context, @Nullable PlayerEntity player, TooltipType type, CallbackInfoReturnable<List<Text>> cir) {
        ItemStack thisItemStack = Helper.CastFrom(this);

        int maxDurability = thisItemStack.getMaxDamage();
        int remainDurability = maxDurability - thisItemStack.getDamage();

        if (!this.isDamageable() || type.isAdvanced()) {
            return;
        }

        MutableText mutableText = Text.translatable("item.durability", remainDurability, maxDurability);
        mutableText.formatted(Formatting.GRAY, Formatting.ITALIC);

        cir.getReturnValue().add(1, mutableText);
    }
}
