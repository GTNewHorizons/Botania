package vazkii.botania.mixins;

import java.lang.ref.WeakReference;
import java.util.ArrayList;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import baubles.common.container.InventoryBaubles;
import baubles.common.lib.ItemStackHelper;
import vazkii.botania.api.mana.IManaGivingItem;
import vazkii.botania.common.core.handler.ManaRegenHandler;

@Mixin(value = InventoryBaubles.class, remap = false)
public abstract class MixinInventoryBaubles {

    @Shadow
    public ItemStack[] stackList;

    @Shadow
    public WeakReference<EntityPlayer> player;

    @Shadow
    public boolean blockEvents;

    private static boolean isManaGiving(ItemStack stack) {
        return stack != null && stack.getItem() instanceof IManaGivingItem;
    }

    @Inject(method = "dropItems(Ljava/util/ArrayList;)V", at = @At("HEAD"), remap = false)
    private void onDropItems(ArrayList<EntityItem> drops, CallbackInfo ci) {
        for (int i = 0; i < this.stackList.length; i++) {
            ItemStack stack = this.stackList[i];
            if (isManaGiving(stack)) {
                ManaRegenHandler.markDirty(this.player.get());
                break;
            }
        }
    }

    @Inject(method = "dropItemsAt(Ljava/util/ArrayList;Lnet/minecraft/entity/Entity;)V", at = @At("HEAD"), remap = false)
    private void onDropItemsAt(ArrayList<EntityItem> drops, Entity entity, CallbackInfo ci) {
        for (int i = 0; i < this.stackList.length; i++) {
            ItemStack stack = this.stackList[i];
            if (isManaGiving(stack) && !ItemStackHelper.isSoulBound(stack)) {
                ManaRegenHandler.markDirty(this.player.get());
                break;
            }
        }
    }

    @Inject(method = "setInventorySlotContents(ILnet/minecraft/item/ItemStack;)V", at = @At("HEAD"), remap = false)
    private void onSetInventorySlotContents(int slot, ItemStack stack, CallbackInfo ci) {
        if (!this.blockEvents) {
            return;
        }
        ItemStack oldStack = (slot >= 0 && slot < this.stackList.length) ? this.stackList[slot] : null;
        if (isManaGiving(stack) || isManaGiving(oldStack)) {
            ManaRegenHandler.markDirty(this.player.get());
        }
    }
}