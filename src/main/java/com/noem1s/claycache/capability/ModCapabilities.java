// File: src/main/java/com/noem1s/claycache/capability/ModCapabilities.java
package com.noem1s.claycache.capability;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.items.IItemHandler;

public class ModCapabilities {
    /**
     * This is the unique "key" for our custom 9-slot inventory.
     * By defining our own, we ensure we do not conflict with the vanilla pot's
     * single-slot hopper capability.
     */
    public static final Capability<IItemHandler> INVENTORY = CapabilityManager.get(new CapabilityToken<>() {});
}
