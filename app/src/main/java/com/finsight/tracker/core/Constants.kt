package com.finsight.tracker.core

/**
 * Application-wide constants to avoid hardcoded values
 */
object Constants {

    /**
     * SMS Processing Configuration
     */
    object SmsProcessing {
        /** Stored in [last_scan_period] when SMS scan period is set to all time. */
        const val SCAN_PERIOD_ALL_TIME = -1

        /** Stored in [last_scan_period] when SMS scan period is a custom start date. */
        const val SCAN_PERIOD_CUSTOM_DATE = -2
    }

    /**
     * LLM Model Configuration
     *
     * The chat model is distributed from a **versioned, immutable object key**
     * and verified against a pinned SHA-256 before it is ever loaded. To publish
     * a new model: upload it under a fresh [MODEL_VERSION] key (never overwrite an
     * existing version in place), then bump [MODEL_VERSION] and [MODEL_SHA256]
     * together. This makes a silently-swapped model impossible to ship.
     */
    object ModelDownload {
        const val MODEL_FILE_NAME = "Qwen2.5-1.5B-Instruct-q8-ekv4096.litertlm"

        /** Bump when a new model build is published under a new versioned key. */
        const val MODEL_VERSION = "v1"

        private const val R2_PUBLIC_BASE =
            "https://pub-fcfb3ffddb184540a758a7fe68249908.r2.dev"

        /**
         * Pinned to an immutable, versioned path — NOT the bare bucket root, so a
         * given URL always resolves to the same bytes. The object must be uploaded
         * to this exact key in R2 (`models/$MODEL_VERSION/$MODEL_FILE_NAME`).
         */
        const val MODEL_URL = "$R2_PUBLIC_BASE/models/$MODEL_VERSION/$MODEL_FILE_NAME"

        /**
         * Lowercase-hex SHA-256 of the exact bytes served at [MODEL_URL]. The
         * downloaded file is hashed and compared against this before it is loaded;
         * a mismatch is rejected and the file deleted. Recompute and bump on every
         * model change. Leave blank ONLY to intentionally disable verification (a
         * warning is logged and any file is accepted).
         */
        const val MODEL_SHA256 = "faa60663b333290c1496c499828b21d3e3254a788cacd8cce917ce0f761a2dc9"

        const val MODEL_SIZE_MB = 1524L
        const val MODEL_SIZE_BYTES = 1_597_931_520L
        const val REQUIRED_SPACE_BYTES = 3_195_863_040L // ~3.0GB (2x model size for safety)

        const val COMPACT_MODEL_ID = "qwen2_5_0_5b_compact"
        const val COMPACT_MODEL_FILE_NAME = "Qwen2.5-0.5B-Instruct-int8.litertlm"
        const val COMPACT_MODEL_URL =
            "https://github.com/pixelgig/FinSight/releases/download/models-v1/$COMPACT_MODEL_FILE_NAME"
        const val COMPACT_MODEL_SHA256 =
            "6e74053e9883027b2d5c61908ef542f6e49d894d76267de99fdaca1a16bffab4"
        const val COMPACT_MODEL_SIZE_MB = 617L
        const val COMPACT_MODEL_SIZE_BYTES = 647_394_224L
        const val COMPACT_REQUIRED_SPACE_BYTES = 1_294_788_448L // ~1.2GB (2x model size for safety)

        const val FULL_MODEL_ID = "qwen2_5_1_5b_full"

        /**
         * Capabilities and storage footprint shown in the Ask model picker.
         * Hybrid Instant runs with zero download; Compact is self-hosted on GitHub Releases;
         * Full is the verified R2 build.
         */
        data class ModelSpec(
            val id: String,
            val name: String,
            val fileName: String,
            val url: String,
            val sha256: String,
            val downloadSizeMb: Long,
            val downloadSizeBytes: Long,
            val requiredSpaceMb: Long,
            val requiredSpaceBytes: Long,
            val minRamGb: Int,
            val capabilities: String,
            val availableForDownload: Boolean,
        )

        val MODEL_CATALOG: List<ModelSpec> = listOf(
            ModelSpec(
                id = "hybrid_instant",
                name = "Instant Hybrid (Built-in)",
                fileName = "",
                url = "",
                sha256 = "",
                downloadSizeMb = 0L,
                downloadSizeBytes = 0L,
                requiredSpaceMb = 0L,
                requiredSpaceBytes = 0L,
                minRamGb = 2,
                capabilities = "Always ready offline · Instant monthly spend, top categories, comparisons, bills & budget status",
                availableForDownload = false,
            ),
            ModelSpec(
                id = COMPACT_MODEL_ID,
                name = "Compact AI (Qwen 2.5 0.5B int8)",
                fileName = COMPACT_MODEL_FILE_NAME,
                url = COMPACT_MODEL_URL,
                sha256 = COMPACT_MODEL_SHA256,
                downloadSizeMb = COMPACT_MODEL_SIZE_MB,
                downloadSizeBytes = COMPACT_MODEL_SIZE_BYTES,
                requiredSpaceMb = 1235L,
                requiredSpaceBytes = COMPACT_REQUIRED_SPACE_BYTES,
                minRamGb = 4,
                capabilities = "Best for low-end devices · Fast on-device chat, routing & simple finance questions",
                availableForDownload = true,
            ),
            ModelSpec(
                id = FULL_MODEL_ID,
                name = "Full On-Device AI (Qwen 2.5 1.5B)",
                fileName = MODEL_FILE_NAME,
                url = MODEL_URL,
                sha256 = MODEL_SHA256,
                downloadSizeMb = MODEL_SIZE_MB,
                downloadSizeBytes = MODEL_SIZE_BYTES,
                requiredSpaceMb = 3048L,
                requiredSpaceBytes = REQUIRED_SPACE_BYTES,
                minRamGb = 6,
                capabilities = "Full multi-turn chat · Tool calling · Add/edit/delete transactions · Hinglish & complex questions",
                availableForDownload = true,
            ),
        )

        val DOWNLOADABLE_MODELS: List<ModelSpec> = MODEL_CATALOG.filter { it.availableForDownload }

        fun specById(id: String?): ModelSpec =
            DOWNLOADABLE_MODELS.firstOrNull { it.id == id } ?: DOWNLOADABLE_MODELS.last()
    }

    /**
     * External Links
     */
    object Links {
        const val DISCORD_URL = "https://github.com/pixelgig/FinSight/discussions"
        const val WEB_PARSER_URL = "https://github.com/pixelgig/FinSight"
        /** Where Pro is sold. The Play upgrade sheet shows it as plain text only — never a link. */
        const val PRO_PAGE_URL = "$WEB_PARSER_URL/pro"
        /** `?app=1` serves the guide without Get Pro or links to purchase pages (Play anti-steering). */
        const val USER_GUIDE_URL = "$WEB_PARSER_URL#readme"
    }
}
