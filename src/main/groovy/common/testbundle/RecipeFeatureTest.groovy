package common.testbundle

import de.luckymcdev.foundryengine.builder.common.recipe.RecipeBuilder
import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.advancements.criterion.InventoryChangeTrigger
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.world.item.Items

class RecipeFeatureTest implements BundleEntrypoint {
	private static final RecipeBuilder SHAPED = RecipeBuilder.shaped(
			FeatureTestSupport.id("smoke_test_shaped"), Items.DIAMOND_SWORD)
			.pattern(" D ", " D ", " S ")
			.define('D' as char, Items.DIAMOND)
			.define('S' as char, Items.STICK)
			.category(RecipeCategory.COMBAT)
			.unlockedBy("has_diamond", InventoryChangeTrigger.TriggerInstance.hasItems(Items.DIAMOND))
			.count(1)

	private static final RecipeBuilder SHAPELESS = RecipeBuilder.shapeless(
			FeatureTestSupport.id("smoke_test_shapeless"), Items.FLINT_AND_STEEL)
			.requires(Items.IRON_INGOT)
			.requires(Items.FLINT)
			.unlockedBy("has_iron", InventoryChangeTrigger.TriggerInstance.hasItems(Items.IRON_INGOT))

	private static final RecipeBuilder SMELTING = RecipeBuilder.smelting(
			FeatureTestSupport.id("smoke_test_smelting"), Items.IRON_INGOT)
			.ingredient(Items.IRON_ORE)
			.experience(0.7f)
			.cookingTime(200)
			.unlockedBy("has_ore", InventoryChangeTrigger.TriggerInstance.hasItems(Items.IRON_ORE))

	@Override
	void onLoad() {
		FeatureTestSupport.check("shaped, shapeless, and cooking recipe builders") {
			assert SHAPED.getRecipeType() == RecipeBuilder.RecipeType.SHAPED
			assert SHAPED.getResultCount() == 1
			assert SHAPELESS.getRecipeType() == RecipeBuilder.RecipeType.SHAPELESS
			assert SMELTING.getRecipeType() == RecipeBuilder.RecipeType.SMELTING
			assert SHAPED.build() != null
			assert SHAPELESS.build() != null
			assert SMELTING.build() != null
		}

		BundleEvents.registry {
			it.recipes(SHAPED, SHAPELESS, SMELTING)
		}
	}

	@Override
	void onUnload() {
		FeatureTestSupport.unloaded("recipes")
	}
}
