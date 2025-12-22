package ru.yandex.practicum

import java.net.URI

sealed class HttpMethod(val method: String) {
    object GET : HttpMethod("GET")
    object POST : HttpMethod("POST")
    object PUT : HttpMethod("PUT")
    object DELETE : HttpMethod("DELETE")
}

data class HttpRequest(
    val method: HttpMethod,
    val url: URI,
    val headers: Map<String, String> = emptyMap(),
    val body: String? = null
)

fun post(init: RequestBuilder.() -> Unit): HttpRequest {
    return RequestBuilder(HttpMethod.POST).apply(init).build()
}

fun get(init: RequestBuilder.() -> Unit): HttpRequest {
    return RequestBuilder(HttpMethod.GET).apply(init).build()
}

fun put(init: RequestBuilder.() -> Unit): HttpRequest {
    return RequestBuilder(HttpMethod.PUT).apply(init).build()
}

fun delete(init: RequestBuilder.() -> Unit): HttpRequest {
    return RequestBuilder(HttpMethod.DELETE).apply(init).build()
}

class RequestBuilder(val method: HttpMethod) {
    var url: URI? = null
    val headers = mutableMapOf<String, String>()
    var body: String? = null

    fun url(url: String) {
        this.url = URI(url)
    }

    fun header(init: HeaderBuilder.() -> Unit) {
        HeaderBuilder().apply(init).applyTo(this.headers)
    }

    fun body(body: String) {
        this.body = body
    }

    fun build(): HttpRequest {
        require(url != null) { "URL must be specified" }
        return HttpRequest(method, url!!, headers.toMap(), body)
    }
}

class HeaderBuilder {
    fun contentType(value: String) {
        addHeader("Content-Type", value)
    }

    fun authorization(value: String) {
        addHeader("Authorization", value)
    }

    private fun addHeader(key: String, value: String) {
        // В реальном приложении можно добавить проверку на дублирование ключей
        headers[key] = value
    }

    fun applyTo(headers: MutableMap<String, String>) {
        headers.putAll(this.headers)
    }

    private val headers = mutableMapOf<String, String>()
}

fun main() {
    val request = post {
        url("https://example.com/api")
        header {
            contentType("application/json")
            authorization("Bearer token")
        }
        body("{\"name\": \"John\", \"age\": 30}")
    }

    println(request)
}
