package common.testbundle

import de.luckymcdev.foundryengine.builder.common.sound.SoundBuilder
import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint

class SoundFeatureTest implements BundleEntrypoint {
	private static final List<SoundBuilder> SONGS = ["flac", "mp3", "ogg"].collect { format ->
		SoundBuilder.create(TB.id("testsong_${format}"))
				.subtitle("Test Song (${format.toUpperCase()})")
				.addSound(TB.id("testsong_${format}"))
	}

	@Override
	void onLoad() {
		TB.check("sound builder formats and subtitle metadata") {
			assert SONGS.size() == 3
			assert SONGS.every { it.getSoundFiles().size() == 1 && it.getSubtitle() != null }
			assert SONGS.every { it.build() != null }
		}

		BundleEvents.registry { registryEvent ->
			SONGS.each { sound -> registryEvent.sounds(sound) }
		}
	}

	@Override
	void onUnload() {
		TB.unloaded("sounds")
	}
}
