package com.example.service

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.Locale
import java.util.concurrent.TimeUnit

object GeminiAnalyzerService {
    private const val TAG = "GeminiAnalyzer"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    /**
     * Helper to safely escape characters for a raw JSON string
     */
    private fun escapeJson(str: String): String {
        return str.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
    }

    /**
     * Analyzes ride profitability by querying Gemini AI with current operating costs vs ride parameters
     */
    suspend fun analyzeRideWithAI(
        distanceKm: Double,
        valueBrl: Double,
        fuelPrice: Double,
        avgConsumption: Double,
        maintenancePerKm: Double,
        depreciationPerKm: Double,
        sourceAppName: String = "Uber"
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API key is standard placeholder. Falling back to offline calculation.")
            return@withContext getLocalAnalysisExplanation(
                distanceKm, valueBrl, fuelPrice, avgConsumption, maintenancePerKm, depreciationPerKm, sourceAppName
            )
        }

        // Operational calculations to supply as context
        val fuelCostPerKm = fuelPrice / avgConsumption
        val totalCostPerKm = fuelCostPerKm + maintenancePerKm + depreciationPerKm
        val netProfit = valueBrl - (distanceKm * totalCostPerKm)
        val valuePerKm = valueBrl / distanceKm
        val isProfitable = netProfit > 0 && valuePerKm >= 1.4

        val prompt = """
            Voce e o assistente virtual Roda Lucrativa especializado em otimizar ganhos de motoristas de aplicativo (como Uber e 99).
            Analise de forma assertiva, curta (maximo 4 linhas) e motivadora se esta corrida vale a pena ou nao para o motorista baseado nestes dados:
            - Aplicativo de origem: $sourceAppName
            - Valor oferecido: RS ${String.format("%.2f", valueBrl)}
            - Distancia total: ${String.format("%.1f", distanceKm)} km
            - Preco do combustivel: RS ${String.format("%.2f", fuelPrice)} por litro
            - Consumo medio do carro: $avgConsumption km/L
            - Custo de manutencao estimado: RS ${String.format("%.2f", maintenancePerKm)} / km
            - Depreciacao do carro: RS ${String.format("%.2f", depreciationPerKm)} / km
            
            Resultados calculados pela central:
            * Custo operacional por km: RS ${String.format("%.2f", totalCostPerKm)}
            * Lucro liquido total nesta viagem: RS ${String.format("%.2f", netProfit)}
            * Valor bruto recebido por km: RS ${String.format("%.2f", valuePerKm)}/km
            * Classificacao: ${if (isProfitable) "LUCRATIVA / RECOMENDADA" else "DEFICIT / RISCO DE PREJUIZO"}
            
            Retorne uma analise pratica explicando as vantagens, desvantagens e se o motorista deve aceitar ou recusar no transito rapido. Seja amigavel e pragmático.
        """.trimIndent()

        // Create the REST body manually to be absolutely safe and lightweight
        val jsonRequest = """
            {
              "contents": [
                {
                  "parts": [
                    {
                      "text": "${escapeJson(prompt)}"
                    }
                  ]
                }
              ],
              "systemInstruction": {
                "parts": [
                  {
                    "text": "Voce e o assistente financeiro Roda Lucrativa. Forneca analises curtas e praticas sobre aceitar ou rejeitar corridas."
                  }
                ]
              }
            }
        """.trimIndent()

        try {
            val requestBody = jsonRequest.toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e(TAG, "Unsuccessful response from Gemini API: ${response.code} ${response.message}")
                    return@withContext getLocalAnalysisExplanation(
                        distanceKm, valueBrl, fuelPrice, avgConsumption, maintenancePerKm, depreciationPerKm, sourceAppName
                    )
                }

                val responseString = response.body?.string() ?: ""
                Log.d(TAG, "Gemini Raw Response: $responseString")

                // Extract text directly with simple, efficient JSON path traversal to avoid deserialization library bugs
                val extractedText = extractTextFromJson(responseString)
                if (extractedText.isNotEmpty()) {
                    extractedText
                } else {
                    getLocalAnalysisExplanation(
                        distanceKm, valueBrl, fuelPrice, avgConsumption, maintenancePerKm, depreciationPerKm, sourceAppName
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Network failure calling Gemini API", e)
            getLocalAnalysisExplanation(
                distanceKm, valueBrl, fuelPrice, avgConsumption, maintenancePerKm, depreciationPerKm, sourceAppName
            )
        }
    }

    /**
     * Lightweight direct extraction of the Gemini content text field to prevent deserializer parsing crashes
     */
    private fun extractTextFromJson(json: String): String {
        try {
            // Find "text" element value inside candidates
            val textToken = "\"text\":"
            var index = json.indexOf(textToken)
            if (index == -1) return ""
            
            index += textToken.length
            // Move past whitespace and quotes
            while (index < json.length && (json[index] == ' ' || json[index] == '\n' || json[index] == '\r' || json[index] == '\t' || json[index] == '\"')) {
                index++
            }
            
            val start = index
            val sb = java.lang.StringBuilder()
            var escaped = false
            
            while (index < json.length) {
                val c = json[index]
                if (escaped) {
                    when (c) {
                        'n' -> sb.append('\n')
                        't' -> sb.append('\t')
                        'r' -> sb.append('\r')
                        '\\' -> sb.append('\\')
                        '\"' -> sb.append('\"')
                        else -> sb.append(c)
                    }
                    escaped = false
                } else if (c == '\\') {
                    escaped = true
                } else if (c == '\"') {
                    break // end of string tag
                } else {
                    sb.append(c)
                }
                index++
            }
            
            return sb.toString().trim()
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing simple json text", e)
        }
        return ""
    }

    fun getLocalAnalysisExplanation(
        distanceKm: Double,
        valueBrl: Double,
        fuelPrice: Double,
        avgConsumption: Double,
        maintenancePerKm: Double,
        depreciationPerKm: Double,
        sourceAppName: String
    ): String {
        val fuelCostPerKm = fuelPrice / avgConsumption
        val totalCostPerKm = fuelCostPerKm + maintenancePerKm + depreciationPerKm
        val totalCost = distanceKm * totalCostPerKm
        val netProfit = valueBrl - totalCost
        val valuePerKm = valueBrl / distanceKm

        return if (netProfit <= 0) {
            "🔴 REJEITAR: Esta corrida gera prejuizo direto! O valor bruto recebido de RS ${String.format(Locale.US, "%.2f", valuePerKm)}/km nao cobre os seus custos operacionais reais calculados de RS ${String.format(Locale.US, "%.2f", totalCostPerKm)}/km. Voce vai pagar para trabalhar se fizer essa corrida."
        } else if (valuePerKm < 1.4) {
            "⚠️ ALERTA: Copa de baixo rendimento (RS ${String.format(Locale.US, "%.2f", valuePerKm)}/km). O lucro liquido liquido estimado e de apenas RS ${String.format(Locale.US, "%.2f", netProfit)}. Aceite apenas se for se posicionar em local melhor."
        } else {
            "🟢 ACEITAR: Excelente corrida! Ela paga RS ${String.format(Locale.US, "%.2f", valuePerKm)}/km, muito acima do seu custo operacional por km de RS ${String.format(Locale.US, "%.2f", totalCostPerKm)}/km. Lucro real estimado de RS ${String.format(Locale.US, "%.2f", netProfit)}."
        }
    }
}
