package com.iiyeung.plugin.zentao.extension.zentao.model

import kotlinx.serialization.Serializable

@Serializable
data class ZentaoExecuteTaskPage(
    val page:Int,
    val total:Int,
    val limit:Int,
    val tasks:List<ZentaoExecuteTask>
)
