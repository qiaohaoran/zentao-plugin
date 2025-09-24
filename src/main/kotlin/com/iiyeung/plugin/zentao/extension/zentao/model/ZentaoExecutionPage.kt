package com.iiyeung.plugin.zentao.extension.zentao.model

import kotlinx.serialization.Serializable

@Serializable
data class ZentaoExecutionPage(
    val page: Int,
    val total: Int,
    val limit: Int,
    val executions: List<ZentaoExecution>
)

