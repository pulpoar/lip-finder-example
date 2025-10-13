package com.pulpolabs.kotlin_example

import org.json.JSONArray
import org.json.JSONObject

/**
 * Data class for product updates
 * Used with the updateProducts action
 * Matching the HTML/JS example
 */
data class ProductUpdate(
    val id: String,
    val name: String? = null,
    val available: Boolean? = null,
    val price: Double? = null,
    val vtoAvailable: Boolean? = null
) {
    fun toJson(): JSONObject {
        val json = JSONObject()
        json.put("id", id)
        name?.let { json.put("name", it) }
        available?.let { json.put("available", it) }
        price?.let { json.put("price", it) }
        vtoAvailable?.let { json.put("vtoAvailable", it) }
        return json
    }

    companion object {
        fun toJsonArray(products: List<ProductUpdate>): JSONArray {
            val jsonArray = JSONArray()
            products.forEach { product ->
                jsonArray.put(product.toJson())
            }
            return jsonArray
        }
    }
}

