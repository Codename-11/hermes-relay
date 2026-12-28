package com.hermesandroid.relay.network.upstream

import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class SessionCreateParamsTest {
    private val draft = buildJsonObject {
        put("source", "webui")
        put("cols", 80)
        put("reasoning_effort", "low")
        put("fast", false)
        put("hidden", true)
        put("profile", "default")
    }

    @Test
    fun `authority create preserves profile and maps draft settings`() {
        val expected = buildJsonObject {
            put("source", "gui")
            put("reasoning", "low")
            put("service_tier", "normal")
            put("hidden", true)
            put("profile", "default")
        }
        assertEquals(expected, sessionCreateParams("session.create", draft, true))
    }

    @Test
    fun `legacy and non-create frames pass through unchanged`() {
        assertSame(draft, sessionCreateParams("session.create", draft, false))
        assertSame(draft, sessionCreateParams("session.resume", draft, true))
    }

    @Test
    fun `keep supported source and do not invent absent settings`() {
        val fields = buildJsonObject { put("source", "tui"); put("title", "Chat") }
        assertEquals(fields, sessionCreateParams("session.create", fields, true))
        val fast = buildJsonObject { put("fast", true) }
        val priority = buildJsonObject { put("service_tier", "priority") }
        assertEquals(priority, sessionCreateParams("session.create", fast, true))
    }

    @Test
    fun `explicit canonical settings win over legacy aliases`() {
        val fields = buildJsonObject {
            put("reasoning_effort", "low")
            put("reasoning", "high")
            put("fast", true)
            put("service_tier", "normal")
        }
        val expected = buildJsonObject { put("reasoning", "high"); put("service_tier", "normal") }
        assertEquals(expected, sessionCreateParams("session.create", fields, true))
    }
}
