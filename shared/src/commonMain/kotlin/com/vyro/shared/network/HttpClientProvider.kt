package com.vyro.shared.network

import io.ktor.client.HttpClient

expect fun createHttpClient(): HttpClient
