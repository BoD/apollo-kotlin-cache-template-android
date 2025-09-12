@file:OptIn(ApolloExperimental::class)

package com.example.apollokotlincache.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.annotations.ApolloExperimental
import com.apollographql.apollo.debugserver.ApolloDebugServer
import com.apollographql.apollo.testing.QueueTestNetworkTransport
import com.apollographql.apollo.testing.enqueueTestResponse
import com.apollographql.cache.normalized.FetchPolicy
import com.apollographql.cache.normalized.fetchPolicy
import com.apollographql.cache.normalized.memory.MemoryCacheFactory
import com.apollographql.cache.normalized.sql.SqlNormalizedCacheFactory
import com.apollographql.cache.normalized.watch
import com.example.apollokotlincache.BuildConfig
import com.example.apollokotlincache.graphql.UsersQuery
import com.example.apollokotlincache.graphql.cache.Cache.cache
import kotlin.random.Random

class MainViewModel(application: Application) : AndroidViewModel(application) {
  private val apolloClient: ApolloClient by lazy {
    val memoryCache = MemoryCacheFactory(maxSizeBytes = 5 * 1024 * 1024)
    val sqlCache = SqlNormalizedCacheFactory(com.example.apollokotlincache.Application.applicationContext, "app.db")
    val memoryThenSqlCache = memoryCache.chain(sqlCache)

    ApolloClient.Builder()
      .networkTransport(QueueTestNetworkTransport())

      // Normalized cache
      .cache(memoryThenSqlCache)

      .build()

      // Apollo Debug Server
      .also {
        if (BuildConfig.DEBUG) ApolloDebugServer.registerApolloClient(it)
      }
  }


  val modelsFromCache = apolloClient.query(UsersQuery())
    .fetchPolicy(FetchPolicy.CacheOnly)
    .watch()

  suspend fun load() {
    println("XXX Load")
    val query = UsersQuery()
    apolloClient.enqueueTestResponse(
      query,
      UsersQuery.Data(
        users = buildList {
          repeat(20_000) { i ->
            add(
              UsersQuery.User(
                __typename = "User",
                id = i.toString(),
                someField = Random.nextInt(),
                someObject = UsersQuery.SomeObject(
                  __typename = "SomeObject",
                  someField = Random.nextInt(),
                  someObject = UsersQuery.SomeObject1(
                    __typename = "SomeObject",
                    someField = Random.nextInt(),
                    someObject = UsersQuery.SomeObject2(
                      __typename = "SomeObject",
                      someField = Random.nextInt(),
                    )
                  )
                )
              )
            )
          }
        }
      )
    )
    val start = System.currentTimeMillis()
    apolloClient.query(UsersQuery())
      .fetchPolicy(FetchPolicy.NetworkOnly)
      .execute()
      .also {
        println("XXX Loaded, size=${it.data?.users?.size} took=${System.currentTimeMillis() - start} ms")
      }
  }
}