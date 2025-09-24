package com.iiyeung.plugin.zentao.extension.zentao.model

import kotlinx.serialization.Serializable


@Serializable
data class ZentaoExecution(
    val id: Int,

    val name: String,

    val project: Int? = null,

    val code: String? = null,

    val type: String? = null,

    val parent: Int? = null,

    val begin: String? = null,

    val end: String? = null,

    val status: String? = null,

    val openedBy: ZentaoUserInfo? = null,

    val openedDate: String? = null,

    val delay: Int? = null,

    val progress: String? = null,
)