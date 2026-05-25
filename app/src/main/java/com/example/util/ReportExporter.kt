package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.model.EarningEntity
import com.example.data.model.ExpenseEntity
import com.example.data.model.MileageLogEntity
import com.example.data.model.RideEntity
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

object ReportExporter {

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    fun exportToCSV(
        context: Context,
        earnings: List<EarningEntity>,
        expenses: List<ExpenseEntity>,
        mileageLogs: List<MileageLogEntity>
    ) {
        val csvHeader = "Data,Tipo,Referencia,Valor (RS),KM_Odometer,Descricao\n"
        val csvRows = StringBuilder(csvHeader)

        // Earnings
        for (earning in earnings) {
            val dateStr = dateFormat.format(Date(earning.date))
            val type = "Ganho"
            val ref = earning.source
            val amount = earning.amount
            val km = earning.distanceKm?.toString() ?: "-"
            val desc = earning.description ?: "Corrida registrada"
            csvRows.append("$dateStr,$type,$ref,$amount,$km,$desc\n")
        }

        // Expenses
        for (expense in expenses) {
            val dateStr = dateFormat.format(Date(expense.date))
            val type = "Despesa"
            val ref = when (expense.type) {
                "FUEL" -> "Combustivel"
                "MAINTENANCE" -> "Manutencao"
                "FOOD" -> "Refeicao"
                "VEHICLE_FEE" -> "Taxas_IPVA"
                else -> "Outros"
            }
            val amount = expense.amount
            val km = expense.odometerKm?.toString() ?: "-"
            val desc = expense.description
            csvRows.append("$dateStr,$type,$ref,-$amount,$km,$desc\n")
        }

        // Mileage Logs
        for (log in mileageLogs) {
            val dateStr = dateFormat.format(Date(log.date))
            val type = "Odometro"
            val ref = "Registro de KM"
            val amount = 0.0
            val km = "${log.startKm} -> ${log.endKm ?: "Ativo"}"
            val desc = "Registro diario de quilometragem"
            csvRows.append("$dateStr,$type,$ref,$amount,$km,$desc\n")
        }

        try {
            val file = File(context.cacheDir, "relatorio_roda_lucrativa.csv")
            file.writeText(csvRows.toString())

            // Share CSV via Intent using FileProvider configured for unique authority com.aistudio.rodalucrativa.vnbxz
            val authority = "com.aistudio.rodalucrativa.vnbxz.fileprovider"
            val uri = FileProvider.getUriForFile(context, authority, file)

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_SUBJECT, "Relatorio de Gastos e Lucros - Roda Lucrativa")
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, "Compartilhar Planilha (CSV)").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun exportToFormattedTextReport(
        context: Context,
        earnings: List<EarningEntity>,
        expenses: List<ExpenseEntity>,
        mileageLogs: List<MileageLogEntity>,
        currentMonth: String
    ) {
        val totalEarnings = earnings.sumOf { it.amount }
        val totalExpenses = expenses.sumOf { it.amount }
        val netProfit = totalEarnings - totalExpenses
        val margin = if (totalEarnings > 0) (netProfit / totalEarnings) * 100 else 0.0

        val fuelExpenses = expenses.filter { it.type == "FUEL" }.sumOf { it.amount }
        val maintExpenses = expenses.filter { it.type == "MAINTENANCE" }.sumOf { it.amount }
        val otherExpenses = expenses.filter { it.type != "FUEL" && it.type != "MAINTENANCE" }.sumOf { it.amount }

        val reportStr = """
            =========================================
               RELATORIO FINANCEIRO - RODA LUCRATIVA
            =========================================
            Mes de Referencia: $currentMonth
            Data do Relatorio: ${dateFormat.format(Date())}
            -----------------------------------------
            
            1. RESUMO GERAL
            -----------------------------------------
            Ganhos Brutos: RS ${String.format(Locale.US, "%.2f", totalEarnings)}
            Despesas Totais: RS ${String.format(Locale.US, "%.2f", totalExpenses)}
            LUCRO LIQUIDO: RS ${String.format(Locale.US, "%.2f", netProfit)}
            Margem de Lucratividade: ${String.format(Locale.US, "%.1f", margin)}%
            Status: ${if (netProfit > 0) "REGISTRO POSITIVO (LUCRO)" else "ATENCAO: REGISTRO NEGATIVO (PREJUIZO)"}
            
            2. DETALHAMENTO DE DESPESAS
            -----------------------------------------
            Combustivel: RS ${String.format(Locale.US, "%.2f", fuelExpenses)}
            Manutencao: RS ${String.format(Locale.US, "%.2f", maintExpenses)}
            Outras Despesas: RS ${String.format(Locale.US, "%.2f", otherExpenses)}
            
            3. HISTORICO RECENTE
            -----------------------------------------
            GANHOS:
            ${if (earnings.isEmpty()) "Nenhum ganho registrado neste mes." else earnings.take(10).joinToString("\n") { 
                " - [${dateFormat.format(Date(it.date))}] ${it.source}: RS ${String.format(Locale.US, "%.2f", it.amount)}" 
            }}
            
            DESPESAS:
            ${if (expenses.isEmpty()) "Nenhuma despesa registrada neste mes." else expenses.take(10).joinToString("\n") { 
                " - [${dateFormat.format(Date(it.date))}] ${it.type} (${it.description}): RS ${String.format(Locale.US, "%.2f", it.amount)}" 
            }}
            
            =========================================
               Gerado pelo Roda Lucrativa App
            =========================================
        """.trimIndent()

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Relatorio Mensal de Lucratividade - $currentMonth")
            putExtra(Intent.EXTRA_TEXT, reportStr)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, "Enviar Relatorio Detalhado (PDF/Texto)").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
