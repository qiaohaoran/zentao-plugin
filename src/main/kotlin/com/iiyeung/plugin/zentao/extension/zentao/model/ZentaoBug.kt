package com.iiyeung.plugin.zentao.extension.zentao.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author iiYeung
 * @version v1.0
 * @date 2024-01-18 22:25:59
 *
 * {"page":1,"total":1,"limit":1000,"bugs":[{"product":3,"injection":"","identify":"","branch":0,"module":0,"execution":0,"plan":0,"story":0,"storyVersion":0,"task":0,"toTask":0,"toStory":0,"title":"kkk","keywords":"","severity":3,"pri":3,"type":"codeerror","os":"","browser":"","hardware":"","found":"","steps":"\u003Cp\u003E[\u6b65\u9aa4]\u003C\/p\u003E\u003Cp\u003E\u003C\/p\u003E\u003Cp\u003E[\u7ed3\u679c]\u003C\/p\u003E\u003Cp\u003E\u003C\/p\u003E\u003Cp\u003E[\u671f\u671b]\u003C\/p\u003E","status":"active","subStatus":"","color":"","confirmed":0,"activatedCount":0,"activatedDate":null,"feedbackBy":"","notifyEmail":"","mailto":[],"openedBy":{"id":10,"account":"qiaohaoran","avatar":"","realname":"\u4e54\u6d69\u7136"},"openedDate":"2025-09-16T03:42:10Z","openedBuild":"\u4e3b\u5e72","assignedTo":{"id":10,"account":"qiaohaoran","avatar":"","realname":"\u4e54\u6d69\u7136"},"assignedDate":"2025-09-16T03:42:10Z","deadline":null,"resolvedBy":null,"resolution":"","resolvedBuild":"","resolvedDate":null,"closedBy":null,"closedDate":null,"duplicateBug":0,"relatedBug":"","case":0,"caseVersion":0,"feedback":0,"result":0,"repo":0,"mr":0,"entry":"","lines":"","v1":"","v2":"","repoType":"","issueKey":"","testtask":0,"lastEditedBy":null,"lastEditedDate":null,"deleted":false,"priOrder":"3","severityOrder":3,"needconfirm":false,"statusName":"\u6fc0\u6d3b","productStatus":"normal"}]}
 *
 */

@Serializable()
data class ZentaoBug(
    val id: Int,
    val project: Int,
    val product: Int,
    val injection: String?=null,
    val identify: String?=null,
    val branch: Int,
    val module: Int,
    val execution: Int,
    val plan: Int,
    val story: Int,
    val storyVersion: Int,
    val task: Int,
    val toTask: Int,
    val toStory: Int,
    val title: String,
    val keywords: String,
    val severity: Int,
    val pri: Int,
    val type: String,
    val os: String,
    val browser: String,
    val hardware: String,
    val found: String,
    val steps: String,
    val status: String,
    val subStatus: String,
    val color: String,
    val confirmed: Int,
    val activatedCount: Int,
    val activatedDate: String?,
    val feedbackBy: String,
    val notifyEmail: String,
    // 返回为数组，常见为账号字符串列表
    val mailto: List<String> = emptyList(),

    val openedBy: ZentaoUserInfo,
    val openedDate: String,
    val openedBuild: String,
    val assignedTo: ZentaoUserInfo,
    val assignedDate: String,
    // 返回可为 null
    val deadline: String? = null,

    val resolvedBy: ZentaoUserInfo?,
    val resolution: String,
    val resolvedBuild: String,
    val resolvedDate: String?,
    val closedBy: ZentaoUserInfo?,
    val closedDate: String?,
    val duplicateBug: Int,

    @SerialName("relatedBug")
    val linkBug: String,

    @SerialName("case")
    val case: Int,

    val caseVersion: Int,
    val feedback: Int,
    val result: Int,
    val repo: Int,
    val mr: Int,
    val entry: String,
    val lines: String,
    val v1: String,
    val v2: String,
    val repoType: String,
    val issueKey: String,
    val testtask: Int,
    // 返回为 null，这里按与 openedBy 同结构保持一致
    val lastEditedBy: ZentaoUserInfo? = null,
    val lastEditedDate: String? = null,

    val deleted: Boolean,
    val priOrder: String,
    val severityOrder: Int,
//    val delay: Int,
    val needconfirm: Boolean,
    val statusName: String,
    val productStatus: String
)