package com.fooddash.data.remote.interceptor

import android.content.Context
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

/**
 * OkHttp Interceptor that intercepts Retrofit calls and returns
 * static JSON files from the Android assets folder.
 *
 * This simulates a backend server without needing internet access.
 * Perfect for development, demos, and interviews.
 *
 * Route mapping:
 *   GET /restaurants        → assets/mock/restaurants.json
 *   GET /menu/{id}          → assets/mock/menu_items.json
 *   GET /restaurants/search → filters assets/mock/restaurants.json in-memory
 */
class AssetInterceptor(private val context: Context) : Interceptor {

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath  // e.g. "/restaurants" or "/menu/r1"

        val jsonBody = when {
            // Search is a subset of restaurants — return all and let repository filter
            path.contains("/restaurants/search") -> readAsset("mock/restaurants.json")
            path.contains("/restaurants")        -> readAsset("mock/restaurants.json")
            path.contains("/menu/")              -> readAsset("mock/menu_items.json")
            else                                 -> "{}"
        }

        return Response.Builder()
            .code(200)
            .message("OK")
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .body(jsonBody.toResponseBody(jsonMediaType))
            .addHeader("content-type", "application/json")
            .build()
    }

    /** Reads a file from the assets folder as a String */
    private fun readAsset(path: String): String {
        return try {
            context.assets.open(path).bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            "[]" // Return empty array on error
        }
    }
}
