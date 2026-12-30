package dev.doctorm4id.rot.platform.fabric.datagen

import dev.doctorm4id.rot.content.ModRegistrations
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider
import net.minecraft.core.HolderLookup
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.data.recipes.ShapedRecipeBuilder
import net.minecraft.world.item.Items
import java.util.concurrent.CompletableFuture

class FabricModRecipeProvider(output: FabricDataOutput, registriesFuture: CompletableFuture<HolderLookup.Provider>) : FabricRecipeProvider(output, registriesFuture) {
    override fun buildRecipes(exporter: RecipeOutput) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModRegistrations.Magic.OAK_STAND_BLOCK_ITEM)
            .define('o', Items.STRIPPED_OAK_LOG)
            .pattern("o")
            .pattern("o")
            .group("multi_bench")
            .unlockedBy(getHasName(Items.STRIPPED_OAK_LOG), has(Items.STRIPPED_OAK_LOG))
            .save(exporter)
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModRegistrations.Magic.CHERRY_STAND_BLOCK_ITEM)
            .define('o', Items.STRIPPED_CHERRY_LOG)
            .pattern("o")
            .pattern("o")
            .group("multi_bench")
            .unlockedBy(getHasName(Items.STRIPPED_CHERRY_LOG), has(Items.STRIPPED_CHERRY_LOG))
            .save(exporter)
    }

    override fun getName(): String {
        return "Recipe Provider"
    }
}