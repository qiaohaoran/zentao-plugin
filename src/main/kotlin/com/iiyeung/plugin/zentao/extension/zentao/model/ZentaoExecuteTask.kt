package com.iiyeung.plugin.zentao.extension.zentao.model

import kotlinx.serialization.Serializable

@Serializable
data class ZentaoExecuteTask(
    val id: Int,

    val project: Int? = null,
    val parent: Int? = null,
    val isParent: Int? = null,
    val isTpl: Int? = null,
    val path: String? = null,

    val execution: Int? = null,
    val module: Int? = null,
    val design: Int? = null,
    val story: Int? = null,
    val storyVersion: Int? = null,
    val designVersion: Int? = null,
    val fromBug: Int? = null,
    val feedback: Int? = null,
    val fromIssue: Int? = null,
    val docs: String? = null,
    val docVersions: String? = null,

    val name: String,
    val type: String? = null,
    val mode: String? = null,
    val pri: Int? = null,
    val estimate: Int? = null,
    val consumed: Int? = null,
    val left: Int? = null,
    val deadline: String? = null,

    val status: String? = null,
    val subStatus: String? = null,
    val color: String? = null,

    val mailto: List<ZentaoUserInfo> = emptyList(),

    val keywords: String? = null,
    val desc: String? = null,
    val version: Int? = null,

    val openedBy: ZentaoUserInfo? = null,
    val openedDate: String? = null,

    val assignedTo: ZentaoUserInfo? = null,
    val assignedDate: String? = null,

    val estStarted: String? = null,
    val realStarted: String? = null,

    val finishedBy: ZentaoUserInfo? = null,
    val finishedDate: String? = null,
    val finishedList: String? = null,

    val canceledBy: ZentaoUserInfo? = null,
    val canceledDate: String? = null,

    val closedBy: ZentaoUserInfo? = null,
    val closedDate: String? = null,

    val planDuration: Int? = null,
    val realDuration: Int? = null,
    val closedReason: String? = null,

    val lastEditedBy: ZentaoUserInfo? = null,
    val lastEditedDate: String? = null,

    val activatedDate: String? = null,
    val order: Int? = null,

    val repo: Int? = null,
    val mr: Int? = null,
    val entry: String? = null,
    val lines: String? = null,
    val v1: String? = null,
    val v2: String? = null,

    val deleted: Boolean? = null,
    val vision: String? = null,
    val storyID: String? = null,
    val storyTitle: String? = null,
    val product: String? = null,
    val branch: String? = null,
    val latestStoryVersion: String? = null,
    val storyStatus: String? = null,
    val priOrder: String? = null,
    val assignedToRealName: String? = null,
    val needConfirm: Boolean? = null,
    val progress: Int? = null,
    val rawParent: Int? = null,
)
