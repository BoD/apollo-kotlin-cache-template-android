package com.example.apollokotlincache.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.apollographql.apollo.api.ApolloResponse
import com.example.apollokotlincache.graphql.GetTimelineQuery
import com.example.apollokotlincache.ui.theme.ApolloKotlinCacheSampleTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  private val viewModel: MainViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val response: ApolloResponse<GetTimelineQuery.Data>? by viewModel.modelsFromCache.collectAsState(null)
      ApolloKotlinCacheSampleTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
          Column(
            modifier = Modifier
              .padding(innerPadding)
              .fillMaxSize()
          ) {
            val coroutineScope = rememberCoroutineScope()
            Button(onClick = {
              coroutineScope.launch {
                viewModel.load()
              }
            }) {
              Text("Load")
            }
            Text(
              when {
                response == null -> {
                  "Loading..."
                }

                response!!.data == null -> {
                  "No data"
                }

                else -> {
                  println("XXX UI notified")
                  "Loaded, size=${response!!.data?.timeline_response?.timeline?.instructions?.firstOrNull()?.entries?.size}"
                }
              }
            )
          }
        }
      }
    }
  }
}
