package com.iiyeung.plugin.zentao.extension.zentao

import com.iiyeung.plugin.zentao.extension.icon.TasksCoreIcons
import com.iiyeung.plugin.zentao.extension.zentao.model.ZentaoBug
import com.iiyeung.plugin.zentao.extension.zentao.model.ZentaoExecuteTask
import com.iiyeung.plugin.zentao.extension.zentao.model.ZentaoProduct
import com.intellij.tasks.Comment
import com.intellij.tasks.Task
import com.intellij.tasks.TaskRepository
import com.intellij.tasks.TaskType
import java.time.Instant
import java.util.*
import javax.swing.Icon

/**
 * @author iiYeung
 * @version v1.0
 * @date 2024-01-18 22:21:39
 */
class ZentaoTask() : Task() {
    private var myZentaoBug: ZentaoBug? = null
    private var myZentaoExecuteTask: ZentaoExecuteTask? = null
    private lateinit var myZentaoRepository: ZentaoRepository
    private var myZentaoProduct: ZentaoProduct? = null

    constructor(zentaoRepository: ZentaoRepository, zentaoBug: ZentaoBug) : this() {
        myZentaoBug = zentaoBug
        myZentaoRepository = zentaoRepository
        zentaoRepository.getProducts().forEach { product ->
            if (product.id == zentaoBug.product) {
                myZentaoProduct = product
            }
        }
    }

    constructor(zentaoRepository: ZentaoRepository, executeTask: ZentaoExecuteTask) : this() {
        myZentaoExecuteTask = executeTask
        myZentaoRepository = zentaoRepository
    }

    override fun getId(): String {
        return myZentaoBug?.id?.toString() ?: myZentaoExecuteTask?.id?.toString() ?: ""
    }

    override fun getPresentableId(): String {
        return id
    }

    override fun getSummary(): String {
        return myZentaoBug?.title ?: myZentaoExecuteTask?.name ?: ""
    }

    override fun getDescription(): String {
        // BUG -> steps; ExecuteTask -> desc; fallback to summary when null/blank
        val bugDesc = myZentaoBug?.steps
        if (!bugDesc.isNullOrBlank()) return bugDesc
        val taskDesc = myZentaoExecuteTask?.desc
        if (!taskDesc.isNullOrBlank()) return taskDesc
        return summary
    }

    override fun getComments(): Array<Comment> {
        return emptyArray()
    }

    override fun getIcon(): Icon {
        return if (myZentaoBug != null) TasksCoreIcons.bugZentao else TasksCoreIcons.taskZentao
    }

    override fun getType(): TaskType {
        return if (myZentaoBug != null) TaskType.BUG else TaskType.FEATURE
    }

    override fun getUpdated(): Date? {
        // Bug: resolvedDate if present else lastEditedDate; Task: assignedDate
        val dateStr = when {
            myZentaoBug != null -> myZentaoBug?.resolvedDate ?: myZentaoBug?.lastEditedDate
            myZentaoExecuteTask != null -> myZentaoExecuteTask?.assignedDate
            else -> null
        }
        return parseIsoDate(dateStr)
    }

    override fun getCreated(): Date? {
        // Both Bug and ExecuteTask: assignedDate
        val dateStr = myZentaoBug?.assignedDate ?: myZentaoExecuteTask?.assignedDate
        return parseIsoDate(dateStr)
    }

    override fun isClosed(): Boolean {
        // closedDate not null means closed
        val closed = myZentaoBug?.closedDate ?: myZentaoExecuteTask?.closedDate
        return closed != null
    }

    override fun isIssue(): Boolean {
        return true
    }

    override fun getIssueUrl(): String? {
        val base = myZentaoRepository.getUrl() ?: return null
        val normalized = if (base.endsWith("/")) base.dropLast(1) else base
        return if (myZentaoBug != null) {
            "$normalized/index.php?m=bug&f=view&bugID=${myZentaoBug!!.id}"
        } else if (myZentaoExecuteTask != null) {
            "$normalized/index.php?m=task&f=view&taskID=${myZentaoExecuteTask!!.id}"
        } else null
    }

    override fun getProject(): String {
        // Prefer product name for bug; for execute task, fallback to its product string if present
        return myZentaoProduct?.name
            ?: myZentaoExecuteTask?.product
            ?: ""
    }

    override fun getRepository(): TaskRepository {
        return myZentaoRepository
    }

    private fun parseIsoDate(dateStr: String?): Date? {
        if (dateStr.isNullOrBlank()) return null
        return try {
            Date.from(Instant.parse(dateStr))
        } catch (_: Exception) {
            null
        }
    }
}