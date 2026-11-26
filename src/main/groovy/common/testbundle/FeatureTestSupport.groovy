package common.testbundle

import com.mojang.logging.LogUtils
import de.luckymcdev.foundryengine.Common
import net.minecraft.resources.Identifier
import org.slf4j.Logger

final class FeatureTestSupport {
	static final String BUNDLE_ID = "testbundle"
	public static final Logger LOGGER = LogUtils.getLogger()

	private FeatureTestSupport() {}

	static log(String message, Object[] args) {
		LOGGER.info(message, args)
	}

	static logE(String message, Object[] args) {
		LOGGER.error(message, args)
	}

	static logD(String message, Object[] args) {
		LOGGER.debug(message, args)
	}

	static Identifier id(String path) {
		Identifier.fromNamespaceAndPath(BUNDLE_ID, path)
	}

	static void check(String feature, Closure<?> testCase) {
		try {
			testCase.call()
			LOGGER.info("[TestBundle] PASS: {}", feature)
		} catch (AssertionError failure) {
			LOGGER.error("[TestBundle] FAIL: {} - {}", feature, failure.message, failure)
		} catch (Exception failure) {
			LOGGER.error("[TestBundle] FAIL: {} - {}", feature, failure.message, failure)
		}
	}

	static void unloaded(String feature) {
		LOGGER.info("[TestBundle] UNLOADED: {}", feature)
	}

	static void skip(String feature, String reason) {
		LOGGER.info("[TestBundle] SKIP: {} - {}", feature, reason)
	}
}
