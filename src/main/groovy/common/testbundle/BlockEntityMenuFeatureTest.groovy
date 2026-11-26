package common.testbundle

import de.luckymcdev.foundryengine.builder.common.block.BlockBuilder
import de.luckymcdev.foundryengine.builder.common.blockentity.BlockEntityBuilder
import de.luckymcdev.foundryengine.builder.common.menu.EngineMenu
import de.luckymcdev.foundryengine.builder.common.menu.MenuBuilder
import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.world.SimpleContainer

class BlockEntityMenuFeatureTest implements BundleEntrypoint {
	private static final BlockEntityBuilder<?> COUNTER = BlockEntityBuilder.create(
			TB.id("smoke_test_counter"))
			.tick { level, pos, state, blockEntity -> }
			.onLoad { input -> }
			.onSave { output -> }

	private static final BlockBuilder COUNTER_BLOCK = BlockBuilder.create(
			TB.id("smoke_test_counter_block"))
			.properties { it.strength(2.0f, 3.0f) }
			.blockEntity(COUNTER)

	private static final MenuBuilder<EngineMenu> MENU = MenuBuilder.<EngineMenu>create(
			TB.id("smoke_test_menu"))
			.supplier { type, containerId, playerInventory ->
				EngineMenu.builder()
						.container(new SimpleContainer(9))
						.size(1, 9)
						.build(type, containerId, playerInventory)
			}

	@Override
	void onLoad() {
		TB.check("block entity callbacks and block binding") {
			assert COUNTER.hasTick()
			assert COUNTER.getBlockBuilders().contains(COUNTER_BLOCK)
		}

		TB.check("menu builder factory") {
			assert MENU.getId() == TB.id("smoke_test_menu")
			assert MENU.getOrCreate() != null
		}

		BundleEvents.registry {
			it.blocks(COUNTER_BLOCK)
			it.menus(MENU)
		}
	}

	@Override
	void onUnload() {
		TB.unloaded("block entities and menus")
	}
}
