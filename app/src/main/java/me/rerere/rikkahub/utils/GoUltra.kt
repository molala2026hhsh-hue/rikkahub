package me.rerere.rikkahub.utils

import android.net.Uri
import me.rerere.rikkahub.data.ai.mcp.McpServerConfig
import me.rerere.rikkahub.data.ai.mcp.serverUrl

/**
 * 从已连接的闪灵 MCP 地址推出同源的 Go Ultra 上传页。
 *
 * 页面与 MCP 服务同源，所以登录状态和上传请求都留在这个页面里，
 * 不经过聊天模型，也不需要另外保存一份服务器地址或密码。
 */
fun goUltraUploadPageUrl(servers: List<McpServerConfig>): String? {
    val enabled = servers.filter { it.commonOptions.enable }
    val server = enabled.firstOrNull { config ->
        val label = "${config.commonOptions.name} ${config.serverUrl}".lowercase()
        label.contains("闪灵") || label.contains("shining")
    } ?: enabled.singleOrNull()
    val rawUrl = server?.serverUrl?.trim().orEmpty()
    if (rawUrl.isBlank()) return null

    val uri = Uri.parse(rawUrl)
    val scheme = uri.scheme?.lowercase()
    if ((scheme != "http" && scheme != "https") || uri.encodedAuthority.isNullOrBlank()) return null

    val endpointPath = uri.encodedPath.orEmpty().trimEnd('/')
    val basePath = when {
        endpointPath.endsWith("/mcp") -> endpointPath.dropLast(4)
        endpointPath.endsWith("/sse") -> endpointPath.dropLast(4)
        else -> endpointPath.substringBeforeLast('/', "")
    }.trimEnd('/')
    // 不把 MCP 地址里可能带的账号凭据复制到浏览器地址栏。
    val authority = uri.encodedAuthority.orEmpty().substringAfterLast('@')

    return Uri.Builder()
        .scheme(scheme)
        .encodedAuthority(authority)
        .encodedPath("$basePath/go-ultra.html")
        .build()
        .toString()
}
