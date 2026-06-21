package com.example.datagen;

import com.example.item.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.data.server.recipe.RecipeExporter;
import net.minecraft.data.server.recipe.ShapedRecipeJsonBuilder;
import net.minecraft.item.Items;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.RegistryWrapper;

import java.util.concurrent.CompletableFuture;

/**
 * 配方生成器
 */
public class CardRecipeProvider extends FabricRecipeProvider {

    public CardRecipeProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    public void generate(RecipeExporter recipeExporter) {
        // 卡牌合成配方：中间下界之星，左右龙息，周围纸
        ShapedRecipeJsonBuilder.create(RecipeCategory.MISC, ModItems.CARD)
                .pattern("PPP")
                .pattern("DND")
                .pattern("PPP")
                .input('P', Items.PAPER)
                .input('N', Items.NETHER_STAR)
                .input('D', Items.DRAGON_BREATH)
                .criterion(hasItem(Items.NETHER_STAR), conditionsFromItem(Items.NETHER_STAR))
                .criterion(hasItem(Items.DRAGON_BREATH), conditionsFromItem(Items.DRAGON_BREATH))
                .offerTo(recipeExporter);
    }
}