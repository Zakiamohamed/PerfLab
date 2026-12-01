package com.example.perfomance.perflib

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request

data class NetworkRecord(val host: String, val code: Int, val latencyMs: Long)

class NetworkAnalyzer {
    private val list = mutableListOf<NetworkRecord>()

    val records: List<NetworkRecord>
        get() = synchronized(list) { list.toList() }

    private val interceptor = Interceptor { chain ->
        val request = chain.request()
        val start = System.nanoTime()
        try {
            val response = chain.proceed(request)
            val ms = (System.nanoTime() - start) / 1_000_000
            synchronized(list) { list.add(NetworkRecord(request.url.host, response.code, ms)) }
            response
        } catch (e: Exception) {
            val ms = (System.nanoTime() - start) / 1_000_000
            synchronized(list) { list.add(NetworkRecord(request.url.host, -1, ms)) }
            throw e
        }
    }

    private val client = OkHttpClient.Builder().addInterceptor(interceptor).build()

    fun get(url: String) {
        client.newCall(
            Request.Builder().url(url).header("User-Agent", "PerfLab/1.0").build()
        ).execute().use { it.body?.bytes() }
    }

    fun averageLatencyMs(): Long {
        val r = records
        return if (r.isEmpty()) 0 else r.map { it.latencyMs }.average().toLong()
    }
}