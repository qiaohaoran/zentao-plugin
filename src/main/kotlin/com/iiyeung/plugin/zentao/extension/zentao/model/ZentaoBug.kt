package com.iiyeung.plugin.zentao.extension.zentao.model

import kotlinx.serialization.Serializable

/**
 * Minimal bug model containing only the fields actually used by the plugin.
 * Unknown fields are ignored by Gson due to default params and Kotlin data class behavior.
 */
@Serializable
data class ZentaoBug(
    val id: Int,
    val product: Int,
    val title: String,
    val steps: String,
    val assignedTo: ZentaoUserInfo? = null,
    val assignedDate: String? = null,
    val resolvedDate: String? = null,
    val lastEditedDate: String? = null,
    val closedDate: String? = null,
)