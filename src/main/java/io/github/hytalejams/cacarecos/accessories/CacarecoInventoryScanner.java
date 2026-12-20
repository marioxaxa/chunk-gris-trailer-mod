package io.github.hytalejams.cacarecos.accessories;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.inventory.InventoryComponent.Backpack;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.HashSet;
import java.util.Set;

public final class CacarecoInventoryScanner {
    private final CacarecoRegistry registry;

    public CacarecoInventoryScanner(CacarecoRegistry registry) {
        this.registry = registry;
    }

    public Set<String> scan(Ref<EntityStore> entityRef, Store<EntityStore> store) {
        Backpack backpack = store.getComponent(entityRef, Backpack.getComponentType());
        if (backpack == null) {
            return Set.of();
        }

        ItemContainer inventory = backpack.getInventory();
        if (inventory == null) {
            return Set.of();
        }

        Set<String> found = new HashSet<>();
        for (short slot = 0; slot < inventory.getCapacity(); slot++) {
            ItemStack stack = inventory.getItemStack(slot);
            if (stack == null) {
                continue;
            }

            String itemId = stack.getItemId();
            if (registry.contains(itemId)) {
                found.add(itemId);
            }
        }

        return found;
    }
}
