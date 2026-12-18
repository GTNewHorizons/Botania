package vazkii.botania.common.core.handler;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

import vazkii.botania.api.mana.IManaGivingItem;
import vazkii.botania.api.mana.ManaItemHandler;

import baubles.common.container.InventoryBaubles;
import baubles.common.lib.PlayerHandler;

public class ManaRegenHandler {

    private static final int TICKS_PER_SECOND = 20;

    private static final Map<UUID, RegenState> CACHE = new HashMap<>();

    private static final class RegenState {
        int baubleManaPerSec = 0;
        int accumulator = 0;
        boolean dirty = true;
        ItemStack sourceStack = null;
    }

    // Marks whether the player's rate of mana regen has changed
    public static void markDirty(EntityLivingBase player) {
        if (player instanceof EntityPlayer && !player.worldObj.isRemote) {
            RegenState state = CACHE.get(player.getUniqueID());
            if (state != null) {
                state.dirty = true;
            }
        }
    }

    public static void clearAll() {
        CACHE.clear();
    }

    @SubscribeEvent
    public void onPlayerLogout(PlayerLoggedOutEvent event) {
        CACHE.remove(event.player.getUniqueID());
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        CACHE.remove(event.player.getUniqueID());
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        EntityPlayer player = event.player;
        if (player.worldObj.isRemote) {
            return;
        }

        UUID uuid = player.getUniqueID();
        RegenState state = CACHE.get(uuid);
        if (state == null) {
            state = new RegenState();
            CACHE.put(uuid, state);
        }

        if (state.dirty) {
            recomputeBaubles(player, state);
            state.dirty = false;
        }

        int totalManaPerSec = state.baubleManaPerSec;
        ItemStack dispatchStack = state.sourceStack;

        // Check the 4 armor slots via the same IManaGivingItem contract
        for (ItemStack armorStack : player.inventory.armorInventory) {
            if (armorStack == null) {
                continue;
            }
            Item item = armorStack.getItem();
            if (item instanceof IManaGivingItem) {
                int contribution = ((IManaGivingItem) item).getManaPerSecond(armorStack, player);
                if (contribution > 0) {
                    totalManaPerSec += contribution;
                    if (dispatchStack == null) {
                        dispatchStack = armorStack;
                    }
                }
            }
        }

        if (totalManaPerSec <= 0) {
            state.accumulator = 0;
            return;
        }

        // Exact Bresenham-style uniform distribution across 20 ticks
        state.accumulator += totalManaPerSec;
        if (state.accumulator >= TICKS_PER_SECOND) {
            int toDispatch = state.accumulator / TICKS_PER_SECOND;
            state.accumulator %= TICKS_PER_SECOND;
            if (dispatchStack != null) {
                ManaItemHandler.dispatchManaExact(dispatchStack, player, toDispatch, true);
            }
        }
    }

    private static void recomputeBaubles(EntityPlayer player, RegenState state) {
        int total = 0;
        ItemStack firstSource = null;

        InventoryBaubles baubles = PlayerHandler.getPlayerBaubles(player);
        for (int i = 0; i < baubles.getSizeInventory(); i++) {
            ItemStack stack = baubles.getStackInSlot(i);
            if (stack == null) {
                continue;
            }
            Item item = stack.getItem();
            if (item instanceof IManaGivingItem) {
                int contribution = ((IManaGivingItem) item).getManaPerSecond(stack, player);
                if (contribution > 0) {
                    total += contribution;
                    if (firstSource == null) {
                        firstSource = stack;
                    }
                }
            }
        }

        state.baubleManaPerSec = total;
        state.sourceStack = firstSource;
    }
}