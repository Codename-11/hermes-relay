package com.hermesandroid.relay.network.upstream

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull

internal fun sessionCreateParams(method: String, params: JsonObject, sessionAuthority: Boolean): JsonObject {
    if (!sessionAuthority || method != "session.create") return params
    // The authority validates create before dispatch. Resume still accepts cols.
    val fields = params.toMutableMap()
    fields.remove("cols")
    if (fields["source"] == JsonPrimitive("webui")) fields["source"] = JsonPrimitive("gui")
    fields.remove("reasoning_effort")?.let { fields.putIfAbsent("reasoning", it) }
    (fields["fast"] as? JsonPrimitive)?.booleanOrNull?.let { fast ->
        fields.remove("fast")
        fields.putIfAbsent("service_tier", JsonPrimitive(if (fast) "priority" else "normal"))
    }
    return JsonObject(fields)
}
