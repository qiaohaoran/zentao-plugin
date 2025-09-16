package com.iiyeung.plugin.zentao.extension.zentao

import com.google.gson.Gson
import com.iiyeung.plugin.zentao.common.Constant
import com.iiyeung.plugin.zentao.extension.zentao.model.*
import com.iiyeung.plugin.zentao.util.ZentaoResponseUtil
import com.intellij.openapi.diagnostic.thisLogger
import com.intellij.tasks.Task
import com.intellij.tasks.impl.BaseRepository
import com.intellij.tasks.impl.httpclient.NewBaseRepositoryImpl
import com.intellij.util.containers.ContainerUtil
import com.intellij.util.xmlb.annotations.Tag
import kotlinx.serialization.json.Json
import org.apache.http.HttpRequestInterceptor
import org.apache.http.client.methods.HttpGet
import org.apache.http.client.methods.HttpPost
import org.apache.http.client.utils.URIBuilder
import org.apache.http.entity.ContentType
import org.apache.http.entity.StringEntity
import org.jetbrains.annotations.NotNull
import org.jetbrains.annotations.Nullable
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * @author iiYeung
 * @version v1.0
 * @date 2024-01-18 22:32:15
 */
@Tag("Zentao")
class ZentaoRepository : NewBaseRepositoryImpl {
    private var token: String? = null
    private var myCurrentProduct: ZentaoProduct? = null
    private var myProducts: List<ZentaoProduct>? = null
    private val ioExecutor: ExecutorService = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors().coerceAtLeast(4))

    constructor() : super()

    constructor(other: ZentaoRepository) : super(other) {
        myCurrentProduct = other.myCurrentProduct
    }

    constructor(type: ZentaoRepositoryType) : super(type)

    override fun findTask(s: String): Task? {
        return null
    }

    override fun clone(): BaseRepository {
        return ZentaoRepository(this)
    }

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    @Throws(Exception::class)
    override fun getIssues(query: String?, offset: Int, limit: Int, withClosed: Boolean): Array<out ZentaoTask> {
        val pageNumber = (offset / limit) + 1
        // Run bug and execute-task retrieval in parallel
        val bugsFuture = CompletableFuture.supplyAsync({ fetchBugs(pageNumber, limit, !withClosed) }, ioExecutor)
        val execFuture = CompletableFuture.supplyAsync({ fetchExecuteTasks(pageNumber, limit, !withClosed) }, ioExecutor)
        val bugs = try { bugsFuture.get() } catch (e: Exception) {
            thisLogger().warn("fetchBugs parallel execution failed", e)
            fetchBugs(pageNumber, limit, !withClosed)
        }
        val execTasks = try { execFuture.get() } catch (e: Exception) {
            thisLogger().warn("fetchExecuteTasks parallel execution failed", e)
            fetchExecuteTasks(pageNumber, limit, !withClosed)
        }
        val tasks = ArrayList<ZentaoTask>(bugs.size + execTasks.size)
        tasks.addAll(ContainerUtil.map(bugs) { issue -> ZentaoTask(this, issue) })
        execTasks.forEach { t -> tasks.add(ZentaoTask(this, t)) }
        return tasks.toTypedArray()
    }

    @Throws(Exception::class)
    private fun fetchBugs(pageNumber: Int, pageSize: Int, openedOnly: Boolean): List<ZentaoBug> {
        ensureProjectsDiscovered()
        if (myCurrentProduct != null) {
            return getBugs(getRestApiUrl("products", myCurrentProduct?.id, "bugs"))
        }
        val products = myProducts.orEmpty()
        if (products.isEmpty()) return emptyList()
        val futures = products.map { product ->
            CompletableFuture.supplyAsync({
                try {
                    getBugs(getRestApiUrl("products", product.id, "bugs"))
                } catch (e: Exception) {
                    thisLogger().warn("getBugs failed for product ${product.id}", e)
                    emptyList()
                }
            }, ioExecutor)
        }
        val all = mutableListOf<ZentaoBug>()
        futures.forEach { f ->
            try { all.addAll(f.get()) } catch (e: Exception) { thisLogger().warn("product bugs future failed", e) }
        }
        return all
    }

    private fun fetchExecuteTasks(pageNumber: Int, pageSize: Int, openedOnly: Boolean): List<ZentaoExecuteTask> {
        // Discover projects in parallel and traverse to executions and tasks in parallel
        val projects = getProjects()
        if (projects.isEmpty()) return emptyList()
        val projectFutures = projects.map { project ->
            CompletableFuture.supplyAsync({
                val executions = try { getExecutionsByProject(project.id) } catch (e: Exception) {
                    thisLogger().warn("getExecutionsByProject failed for project ${project.id}", e)
                    emptyList()
                }
                if (executions.isEmpty()) return@supplyAsync emptyList<ZentaoExecuteTask>()
                val execTaskFutures = executions.map { execution ->
                    CompletableFuture.supplyAsync({
                        try { getTasksByExecution(execution.id) } catch (e: Exception) {
                            thisLogger().warn("getTasksByExecution failed for execution ${execution.id}", e)
                            emptyList()
                        }
                    }, ioExecutor)
                }
                val tasks = mutableListOf<ZentaoExecuteTask>()
                execTaskFutures.forEach { f ->
                    try { tasks.addAll(f.get()) } catch (e: Exception) { thisLogger().warn("execution tasks future failed", e) }
                }
                tasks
            }, ioExecutor)
        }
        val allTasks = mutableListOf<ZentaoExecuteTask>()
        projectFutures.forEach { f ->
            try { allTasks.addAll(f.get()) } catch (e: Exception) { thisLogger().warn("project traversal future failed", e) }
        }
        // Filter by assignee to current user if available
        return allTasks.filter { it.assignedTo?.account == myUsername }
    }


    private fun getBugs(url: String): List<ZentaoBug> {
        val urlBuild = URIBuilder(url).addParameter("limit", "1000").build()
        val handler = ZentaoResponseUtil.GsonSingleObjectDeserializer(Gson(), ZentaoBugPage::class.java)
        var page: ZentaoBugPage?
        try {
            page = httpClient.execute(HttpGet(urlBuild), handler)
        } catch (e: Exception) {
            thisLogger().info("fetch product error. Response: $e")
            fetchToken()
            page = httpClient.execute(HttpGet(urlBuild), handler)
        }
        return if (page == null || page.bugs.isEmpty()) {
            emptyList()
        } else {
            page.bugs.filter { i -> i.assignedTo?.account == myUsername }.toList()
        }
    }

    private fun getProjects(): List<ZentaoProject> {
        val urlBuild = URIBuilder(getRestApiUrl("projects")).addParameter("limit", "1000").build()
        val handler = ZentaoResponseUtil.GsonSingleObjectDeserializer(Gson(), ZentaoProjectPage::class.java)
        var page: ZentaoProjectPage?
        try {
            page = httpClient.execute(HttpGet(urlBuild), handler)
        } catch (e: Exception) {
            thisLogger().info("fetch projects error. Response: $e")
            fetchToken()
            page = httpClient.execute(HttpGet(urlBuild), handler)
        }
        return if (page == null) emptyList() else page.projects
    }

    private fun getExecutionsByProject(projectId: Int): List<ZentaoExecution> {
        val url = getRestApiUrl("projects", projectId, "executions")
        val urlBuild = URIBuilder(url).addParameter("limit", "1000").build()
        val handler = ZentaoResponseUtil.GsonSingleObjectDeserializer(Gson(), ZentaoExecutionPage::class.java)
        var page: ZentaoExecutionPage?
        try {
            page = httpClient.execute(HttpGet(urlBuild), handler)
        } catch (e: Exception) {
            thisLogger().info("fetch executions error. Response: $e")
            fetchToken()
            page = httpClient.execute(HttpGet(urlBuild), handler)
        }
        return if (page == null) emptyList() else page.executions
    }

    private fun getTasksByExecution(executionId: Int): List<ZentaoExecuteTask> {
        val url = getRestApiUrl("executions", executionId, "tasks")
        val urlBuild = URIBuilder(url).addParameter("limit", "1000").build()
        val handler = ZentaoResponseUtil.GsonSingleObjectDeserializer(Gson(), ZentaoExecuteTaskPage::class.java)
        var page: ZentaoExecuteTaskPage?
        try {
            page = httpClient.execute(HttpGet(urlBuild), handler)
        } catch (e: Exception) {
            thisLogger().info("fetch execution tasks error. Response: $e")
            fetchToken()
            page = httpClient.execute(HttpGet(urlBuild), handler)
        }
        return if (page == null) emptyList() else page.tasks
    }

    @NotNull
    fun getProducts(): List<ZentaoProduct> {
        return try {
            ensureProjectsDiscovered()
            myProducts.orEmpty()
        } catch (ignored: Exception) {
            emptyList()
        }
    }

    @Throws(Exception::class)
    private fun ensureProjectsDiscovered() {
        if (myProducts == null) {
            myProducts = fetchProducts()
        }
    }

    override fun getRestApiPathPrefix(): String {
        return "/api.php/v1"
    }

    @Nullable
    override fun createRequestInterceptor(): HttpRequestInterceptor? {
        return if (token == null) {
            null
        } else HttpRequestInterceptor { request, _ -> request.addHeader(Constant.TOKEN_KEY.value, token) }
    }

    @NotNull
    @Throws(Exception::class)
    fun fetchProducts(): List<ZentaoProduct> {
        generateToken()

        val urlBuild = URIBuilder(getRestApiUrl("products")).addParameter("limit", "1000").build()
        val handler = ZentaoResponseUtil.GsonSingleObjectDeserializer(gson = Gson(), ZentaoProductPage::class.java)
        var page: ZentaoProductPage?
        try {
            page = httpClient.execute(HttpGet(urlBuild), handler)
        } catch (e: Exception) {
            thisLogger().info("fetch product error. Response: $e")
            fetchToken()
            page = httpClient.execute(HttpGet(urlBuild), handler)
        }
        thisLogger().info("fetch product Successful. Response: $page")
        return if (page == null || page.products.isEmpty()) {
            emptyList()
        } else {
            page.products
        }
    }

    @Throws(Exception::class)
    fun generateToken() {
        if (token != null) {
            return
        }

        fetchToken()
    }

    @Throws(Exception::class)
    private fun fetchToken() {
        val handler = ZentaoResponseUtil.GsonSingleObjectDeserializer(Gson(), ZentaoToken::class.java)
        val httpPost = HttpPost(URIBuilder(getRestApiUrl("tokens")).build())
        httpPost.addHeader("Content-Type", "application/json; charset=utf-8")
        httpPost.entity =
            StringEntity(Gson().toJson(ZentaoLogin(myUsername, myPassword)), ContentType.APPLICATION_JSON)
        var result: ZentaoToken? = null
        result = httpClient.execute(httpPost, handler)
        thisLogger().info("fetch token Successful. Response: $result")
        setToken(result?.token)
    }

    fun getCurrentProduct(): ZentaoProduct? {
        return myCurrentProduct
    }

    fun getToken(): String? {
        return token
    }

    fun setToken(token: String?) {
        this.token = token
    }

    override fun createCancellableConnection(): CancellableConnection? {
        return object : CancellableConnection() {
            @Throws(Exception::class)
            override fun doTest() {
                getUser()
            }

            override fun cancel() {
                TODO("Not yet implemented")
            }
        }
    }

    fun getUser() {
        fetchToken()
        val urlBuild = URIBuilder(getRestApiUrl("user")).build()
        val handler = ZentaoResponseUtil.GsonSingleObjectDeserializer(Gson(), ZentaoUserDetail::class.java)
        var user = httpClient.execute(HttpGet(urlBuild), handler)
        thisLogger().info("fetch user Successful. Response: $user")
    }
}