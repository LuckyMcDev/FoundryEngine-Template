package common.testbundle

import de.luckymcdev.foundryengine.builder.common.tag.BlockTagBuilder
import de.luckymcdev.foundryengine.builder.common.tag.ItemTagBuilder
import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.core.registries.Registries
import net.minecraft.tags.BlockTags
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Blocks

class TagFeatureTest implements BundleEntrypoint {
	private static final BlockTagBuilder BLOCK_TAG = BlockTagBuilder.create(
			FeatureTestSupport.id("smoke_test_blocks"))
			.add(Blocks.IRON_ORE)
			.addTag(BlockTags.GOLD_ORES)
			.replace()

	private static final ItemTagBuilder ITEM_TAG = ItemTagBuilder.create(
			FeatureTestSupport.id("smoke_test_items"))
			.add(Items.DIAMOND)

	@Override
	void onLoad() {
		FeatureTestSupport.check("block and item tag builders") {
			assert BLOCK_TAG.getId() == FeatureTestSupport.id("smoke_test_blocks")
			assert BLOCK_TAG.registry() == Registries.BLOCK
			assert ITEM_TAG.getId() == FeatureTestSupport.id("smoke_test_items")
			assert ITEM_TAG.registry() == Registries.ITEM
		}

		BundleEvents.registry {
			it.tags(BLOCK_TAG, ITEM_TAG)
		}
	}

	@Override
	void onUnload() {
		FeatureTestSupport.unloaded("tags")
	}
}
