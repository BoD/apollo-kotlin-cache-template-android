package com.example.apollokotlincache.util

import com.apollographql.apollo.api.http.HttpRequest
import com.apollographql.apollo.api.http.HttpResponse
import com.apollographql.apollo.network.http.HttpEngine
import okio.Buffer

class TestHttpEngine : HttpEngine {
  private val responses: MutableList<String> = mutableListOf()

  fun enqueueResponse(response: String) {
    responses.add(response)
  }

  override suspend fun execute(request: HttpRequest): HttpResponse {
    return if (responses.isNotEmpty()) {
      val body = responses.removeAt(0)
      HttpResponse.Builder(statusCode = 200)
        .body(Buffer().writeUtf8(body))
        .build()
    } else {
      HttpResponse.Builder(statusCode = 500)
        .body(Buffer().writeUtf8("No response queued"))
        .build()
    }
  }
}