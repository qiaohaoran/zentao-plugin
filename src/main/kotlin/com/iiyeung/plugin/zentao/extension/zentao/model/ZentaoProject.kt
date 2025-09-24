package com.iiyeung.plugin.zentao.extension.zentao.model

import kotlinx.serialization.Serializable

/**
 * Minimal Project representation: we only need the id to traverse to executions and tasks.
 * Gson ignores unknown fields, so this is sufficient and robust for varying payloads.
 */
@Serializable
data class ZentaoProject(
    val id: Int
)