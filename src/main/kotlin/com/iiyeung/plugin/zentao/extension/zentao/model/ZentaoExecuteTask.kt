package com.iiyeung.plugin.zentao.extension.zentao.model

import kotlinx.serialization.Serializable

@Serializable
data class ZentaoExecuteTask(
    val id: Int,
    val name: String,
    val desc: String? = null,
    val assignedTo: ZentaoUserInfo? = null,
    val assignedDate: String? = null,
    val closedDate: String? = null,
    val product: String? = null,
)
