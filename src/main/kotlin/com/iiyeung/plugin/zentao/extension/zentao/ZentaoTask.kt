package com.iiyeung.plugin.zentao.extension.zentao

import com.iiyeung.plugin.zentao.extension.icon.TasksCoreIcons
import com.iiyeung.plugin.zentao.extension.zentao.model.ZentaoBug
import com.iiyeung.plugin.zentao.extension.zentao.model.ZentaoExecuteTask
import com.iiyeung.plugin.zentao.extension.zentao.model.ZentaoProduct
import com.intellij.tasks.Comment
import com.intellij.tasks.Task
import com.intellij.tasks.TaskRepository
import com.intellij.tasks.TaskType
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
        // Use more detailed fields if needed; for now mirror summary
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
        return null
    }

    override fun getCreated(): Date? {
        return null
    }

    override fun isClosed(): Boolean {
        // Simplified: could be improved using status fields
        return false
    }

    override fun isIssue(): Boolean {
        return true
    }

    override fun getIssueUrl(): String? {
        return null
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
}