package com.example.perfomance

import com.example.perfomance.perflib.NetworkAnalyzer
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class NetworkAnalyzerTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun get_recordsStatusCodeAndLatency() {
        server.enqueue(MockResponse().setResponseCode(200).setBody("hello"))
        val analyzer = NetworkAnalyzer()

        analyzer.get(server.url("/").toString())

        val records = analyzer.records
        assertEquals(1, records.size)
        assertEquals(200, records[0].code)
        assertTrue(records[0].latencyMs >= 0)
    }

    @Test
    fun get_recordsServerErrorCode() {
        server.enqueue(MockResponse().setResponseCode(500))
        val analyzer = NetworkAnalyzer()

        analyzer.get(server.url("/").toString())

        assertEquals(500, analyzer.records.first().code)
    }

    @Test
    fun averageLatency_countsAllRequests() {
        server.enqueue(MockResponse().setResponseCode(200))
        server.enqueue(MockResponse().setResponseCode(200))
        val analyzer = NetworkAnalyzer()

        analyzer.get(server.url("/a").toString())
        analyzer.get(server.url("/b").toString())

        assertEquals(2, analyzer.records.size)
        assertTrue(analyzer.averageLatencyMs() >= 0)
    }

    @Test
    fun get_unreachableServer_recordsMinusOne() {
        val analyzer = NetworkAnalyzer()

        try {
            analyzer.get("http://localhost:1/")
        } catch (_: Exception) {
        }

        assertEquals(-1, analyzer.records.first().code)
    }
}