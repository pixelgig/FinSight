# FinSight Android preview

Modified 29 December 2026 from [PennyWise v2.30.1](https://github.com/sarim2000/pennywiseai-tracker) by Sarim Ahmed and contributors. Independent development build under AGPL-3.0. See LICENSE and TRADEMARKS.md. The upstream README, privacy document and store listings describe the original project.

## Changes

* Separate application ID, launcher and Glass and Paper palettes.
* Offline manifest with direct internet access removed. Network integrations and model downloads are unavailable. Opening other apps and sharing files can still send information off device.
* Review suggestions in Automatic tracking → Unrecognized SMS from learned token weights and nine bank patterns. Hints do not write transactions. Existing automatic tracking still records supported transactions.
* Axis and Kotak savings PDF support with balance checks alongside the upstream Slice parser. Review dates, account type, transfers and duplicates before importing. PDF layouts vary.

## Build and check

Use JDK 21, Android SDK 37.1, build tools 36.0.0 and Gradle 9.9.3. Set ANDROID_HOME and JAVA_HOME. Run gradle :app:assembleFdroidDebug --no-configuration-cache from this directory. Find APKs under app/build/outputs/apk. Run bash finsight-tests/run.sh for synthetic checks.

The private training inputs are excluded. Test with synthetic data first. Debug builds allow debugging and are intended for private testing only. Keep Play Protect enabled. If SMS access is unavailable use statement import. Back up before changing builds or signing keys.
