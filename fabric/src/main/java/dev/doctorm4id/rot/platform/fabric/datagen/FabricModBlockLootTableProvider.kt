package dev.doctorm4id.rot.platform.fabric.datagen

import dev.doctorm4id.rot.content.ModRegistrations
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider
import net.minecraft.core.HolderLookup
import java.util.concurrent.CompletableFuture

class FabricModBlockLootTableProvider(dataOutput: FabricDataOutput, registryLookup: CompletableFuture<HolderLookup.Provider>) : FabricBlockLootTableProvider(dataOutput, registryLookup) {
    override fun generate() {
        dropSelf(ModRegistrations.Magic.OAK_STAND_BLOCK)
        dropSelf(ModRegistrations.Magic.CHERRY_STAND_BLOCK)
    }

    override fun getName(): String {
        return "Loot Provider"
    }
}