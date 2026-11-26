package common.testbundle

import de.luckymcdev.foundryengine.builder.common.block.BlockBuilder
import de.luckymcdev.foundryengine.builder.common.item.ItemBuilder
import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
import net.minecraft.world.item.Rarity

class ItemBlockFeatureTest implements BundleEntrypoint {
	static final ItemBuilder TEST_ITEM = ItemBuilder.create(FeatureTestSupport.id("smoke_test_item"))
			.stacksTo(16)
			.fireResistant()
			.component(DataComponents.RARITY, Rarity.UNCOMMON)
			.component(DataComponents.CUSTOM_NAME, Component.literal("Foundry smoke-test item"))
			.use { level, player, hand -> net.minecraft.world.InteractionResult.PASS }

	static final BlockBuilder TEST_BLOCK = BlockBuilder.create(FeatureTestSupport.id("smoke_test_block"))
			.properties { it.strength(2.0f, 3.0f) }
			.itemProperties { it.rarity(Rarity.RARE) }
			.use { state, level, pos, player, hit -> net.minecraft.world.InteractionResult.SUCCESS }

	@Override
	void onLoad() {
		FeatureTestSupport.check("item builder configuration") {
			assert TEST_ITEM.getId() == FeatureTestSupport.id("smoke_test_item")
			assert TEST_ITEM.shouldGenerateData()
		}

		FeatureTestSupport.check("block builder configuration") {
			assert TEST_BLOCK.hasItem()
			assert TEST_BLOCK.getId() == FeatureTestSupport.id("smoke_test_block")
		}

		BundleEvents.registry {
			it.items(TEST_ITEM)
			it.blocks(TEST_BLOCK)
		}
	}

	@Override
	void onUnload() {
		FeatureTestSupport.unloaded("items and blocks")
	}
}
