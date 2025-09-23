@file:OptIn(ApolloExperimental::class)

package com.example.apollokotlincache.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.annotations.ApolloExperimental
import com.apollographql.apollo.debugserver.ApolloDebugServer
import com.apollographql.cache.normalized.FetchPolicy
import com.apollographql.cache.normalized.fetchPolicy
import com.apollographql.cache.normalized.memory.MemoryCacheFactory
import com.apollographql.cache.normalized.sql.SqlNormalizedCacheFactory
import com.apollographql.cache.normalized.watch
import com.example.apollokotlincache.BuildConfig
import com.example.apollokotlincache.graphql.GetTimelineQuery
import com.example.apollokotlincache.graphql.cache.Cache.cache
import com.example.apollokotlincache.util.TestHttpEngine

class MainViewModel(application: Application) : AndroidViewModel(application) {
  private val testHttpEngine = TestHttpEngine()

  private val apolloClient: ApolloClient by lazy {
    val memoryCache = MemoryCacheFactory(maxSizeBytes = 5 * 1024 * 1024)
    val sqlCache = SqlNormalizedCacheFactory(com.example.apollokotlincache.Application.applicationContext, "app.db")
    val memoryThenSqlCache = memoryCache.chain(sqlCache)

    ApolloClient.Builder()
      .httpEngine(testHttpEngine)
      .serverUrl("unused")

      // Normalized cache
      .cache(memoryThenSqlCache)

      .build()

      // Apollo Debug Server
      .also {
        if (BuildConfig.DEBUG) ApolloDebugServer.registerApolloClient(it)
      }
  }


  val modelsFromCache = apolloClient.query(GetTimelineQuery())
    .fetchPolicy(FetchPolicy.CacheOnly)
    .watch()

  suspend fun load() {
    println("XXX Load")
    val query = GetTimelineQuery()
    testHttpEngine.enqueueResponse(MainViewModel::class.java.classLoader!!.getResource("response-400.json")!!.readText())
    val start = System.currentTimeMillis()
    apolloClient.query(GetTimelineQuery())
      .fetchPolicy(FetchPolicy.NetworkOnly)
      .execute()
      .also {
        println("XXX Loaded, size=${it.data?.timeline_response?.timeline?.instructions?.firstOrNull()?.entries?.size} took=${System.currentTimeMillis() - start} ms")
      }
  }
}