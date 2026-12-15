package com.example.pdf

import android.content.Context
import android.content.res.Resources
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.example.R
import com.example.data.repository.AccountingLedger
import com.example.model.AppLanguage
import com.example.model.CurrencyCode
import com.example.model.ExpenseCategory
import com.example.model.HoldingMode
import com.example.model.IncomeCategory
import com.example.model.MoneyFormatter
import com.example.model.TransactionType
import com.example.ui.localization.DateFormatting
import com.example.ui.localization.expenseCategoryLabel
import com.example.ui.localization.incomeCategoryLabel
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object AccountingPdfGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 32f

    fun generateToCacheFile(
        context: Context,
        resources: Resources,
        ledger: AccountingLedger,
        currency: CurrencyCode,
        language: AppLanguage,
        periodLabel: String,
        fileName: String
    ): File {
        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val file = File(dir, fileName)
        FileOutputStream(file).use { out ->
            writePdf(out, resources, ledger, currency, language, periodLabel)
        }
        return file
    }

    fun generateToUri(
        context: Context,
        uri: Uri,
        resources: Resources,
        ledger: AccountingLedger,
        currency: CurrencyCode,
        language: AppLanguage,
        periodLabel: String
    ) {
        context.contentResolver.openOutputStream(uri)?.use { out ->
            writePdf(out, resources, ledger, currency, language, periodLabel)
        } ?: error("Unable to open output stream for PDF URI")
    }

    private fun writePdf(
        outputStream: OutputStream,
        resources: Resources,
        ledger: AccountingLedger,
        currency: CurrencyCode,
        language: AppLanguage,
        periodLabel: String
    ) {
        val doc = PdfDocument()
        try {
            val contentWidth = PAGE_WIDTH - MARGIN * 2f

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 15f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val subHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(212, 240, 233)
                textSize = 9.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            val headerFillPaint = Paint().apply {
                color = Color.rgb(8, 59, 50)
                style = Paint.Style.FILL
            }
            val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(203, 213, 210)
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
            val cardFillPaint = Paint().apply {
                color = Color.rgb(245, 248, 247)
                style = Paint.Style.FILL
            }
            val tableHeaderFill = Paint().apply {
                color = Color.rgb(225, 236, 233)
                style = Paint.Style.FILL
            }
            val altRowFill = Paint().apply {
                color = Color.rgb(248, 250, 249)
                style = Paint.Style.FILL
            }
            val linePaint = Paint().apply {
                color = Color.rgb(218, 226, 224)
                strokeWidth = 0.7f
            }
            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(75, 92, 88)
                textSize = 8.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(18, 28, 26)
                textSize = 8.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            val monoRightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(18, 28, 26)
                textSize = 8.2f
                textAlign = Paint.Align.RIGHT
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            }
            val debitPaint = Paint(monoRightPaint).apply {
                color = Color.rgb(190, 24, 52)
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            val creditPaint = Paint(monoRightPaint).apply {
                color = Color.rgb(21, 128, 61)
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            val boldRightPaint = Paint(monoRightPaint).apply {
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }

            // Column X anchors
            val colDateX = MARGIN + 4f
            val colLabelX = MARGIN + 64f
            val colModeX = MARGIN + 242f
            val colDebitRightX = MARGIN + 368f
            val colCreditRightX = MARGIN + 452f
            val colBalanceRightX = PAGE_WIDTH - MARGIN - 4f

            var pageNumber = 1
            var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
            var canvas = page.canvas

            // Page 1 Header Banner
            canvas.drawRoundRect(
                RectF(MARGIN, MARGIN, PAGE_WIDTH - MARGIN, MARGIN + 64f),
                8f,
                8f,
                headerFillPaint
            )
            canvas.drawText(
                resources.getString(R.string.pdf_header_title),
                MARGIN + 14f,
                MARGIN + 26f,
                titlePaint
            )
            val generatedDate = DateFormatting.formatDate(System.currentTimeMillis(), language)
            val metaLine = "${resources.getString(R.string.pdf_period_label)}: $periodLabel   •   " +
                "${resources.getString(R.string.pdf_currency_label)}: ${currency.code}   •   " +
                "${resources.getString(R.string.pdf_generated_on)}: $generatedDate"
            canvas.drawText(metaLine, MARGIN + 14f, MARGIN + 47f, subHeaderPaint)

            var y = MARGIN + 78f

            // Summary Trio Boxes
            val boxGap = 10f
            val boxW = (contentWidth - boxGap * 2f) / 3f
            val boxH = 44f
            val summaries = listOf(
                Triple(
                    resources.getString(R.string.total_credits),
                    MoneyFormatter.format(ledger.totalCredit, currency, language),
                    Color.rgb(21, 128, 61)
                ),
                Triple(
                    resources.getString(R.string.total_debits),
                    MoneyFormatter.format(ledger.totalDebit, currency, language),
                    Color.rgb(190, 24, 52)
                ),
                Triple(
                    resources.getString(R.string.closing_balance),
                    MoneyFormatter.format(ledger.netBalance, currency, language, showSign = true),
                    if (ledger.netBalance >= 0) Color.rgb(11, 93, 81) else Color.rgb(190, 24, 52)
                )
            )
            summaries.forEachIndexed { idx, (label, value, valColor) ->
                val left = MARGIN + idx * (boxW + boxGap)
                val rect = RectF(left, y, left + boxW, y + boxH)
                canvas.drawRoundRect(rect, 6f, 6f, cardFillPaint)
                canvas.drawRoundRect(rect, 6f, 6f, cardBorderPaint)
                canvas.drawText(label, left + 10f, y + 16f, labelPaint)
                val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = valColor
                    textSize = 11f
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                }
                canvas.drawText(value, left + 10f, y + 34f, valPaint)
            }

            y += boxH + 16f

            fun drawTableHeader(c: Canvas, topY: Float): Float {
                c.drawRect(MARGIN, topY, PAGE_WIDTH - MARGIN, topY + 22f, tableHeaderFill)
                val textY = topY + 14.5f
                c.drawText(resources.getString(R.string.col_date), colDateX, textY, labelPaint)
                c.drawText(resources.getString(R.string.col_label), colLabelX, textY, labelPaint)
                c.drawText(resources.getString(R.string.pdf_col_mode), colModeX, textY, labelPaint)

                val rightHeaderPaint = Paint(labelPaint).apply { textAlign = Paint.Align.RIGHT }
                c.drawText(resources.getString(R.string.col_debit), colDebitRightX, textY, rightHeaderPaint)
                c.drawText(resources.getString(R.string.col_credit), colCreditRightX, textY, rightHeaderPaint)
                c.drawText(resources.getString(R.string.col_balance), colBalanceRightX, textY, rightHeaderPaint)
                return topY + 24f
            }

            y = drawTableHeader(canvas, y)

            val rowH = 22f
            ledger.entries.forEachIndexed { idx, entry ->
                if (y + rowH + 40f > PAGE_HEIGHT - MARGIN) {
                    doc.finishPage(page)
                    pageNumber += 1
                    page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
                    canvas = page.canvas
                    y = drawTableHeader(canvas, MARGIN)
                }

                if (idx % 2 == 1) {
                    canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + rowH, altRowFill)
                }

                val tx = entry.transaction
                val catName = if (tx.type == TransactionType.INCOME) {
                    resources.incomeCategoryLabel(tx.incomeCategory ?: IncomeCategory.SALARY)
                } else {
                    resources.expenseCategoryLabel(tx.expenseCategory ?: ExpenseCategory.ADJUSTMENT)
                }
                val rawLabel = if (tx.description.isNotBlank()) "$catName — ${tx.description}" else catName
                val truncatedLabel = if (rawLabel.length > 34) rawLabel.take(31) + "…" else rawLabel
                val modeShort = if (tx.holdingMode == HoldingMode.ELECTRONIC) {
                    resources.getString(R.string.holding_electronic).take(6) + "."
                } else {
                    resources.getString(R.string.holding_cash)
                }

                val textY = y + 14.5f
                canvas.drawText(DateFormatting.formatCompactDate(tx.timestampMillis), colDateX, textY, bodyPaint)
                canvas.drawText(truncatedLabel, colLabelX, textY, bodyPaint)
                canvas.drawText(modeShort, colModeX, textY, bodyPaint)

                val debitText = if (entry.debit > 0.0) MoneyFormatter.format(entry.debit, currency, language) else "—"
                val creditText = if (entry.credit > 0.0) MoneyFormatter.format(entry.credit, currency, language) else "—"
                val balanceText = MoneyFormatter.format(entry.runningBalance, currency, language, showSign = true)

                canvas.drawText(
                    debitText,
                    colDebitRightX,
                    textY,
                    if (entry.debit > 0.0) debitPaint else monoRightPaint
                )
                canvas.drawText(
                    creditText,
                    colCreditRightX,
                    textY,
                    if (entry.credit > 0.0) creditPaint else monoRightPaint
                )
                canvas.drawText(balanceText, colBalanceRightX, textY, monoRightPaint)

                canvas.drawLine(MARGIN, y + rowH, PAGE_WIDTH - MARGIN, y + rowH, linePaint)
                y += rowH
            }

            // Totals Row
            if (y + 28f > PAGE_HEIGHT - MARGIN) {
                doc.finishPage(page)
                pageNumber += 1
                page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
                canvas = page.canvas
                y = MARGIN
            }

            canvas.drawRect(MARGIN, y + 2f, PAGE_WIDTH - MARGIN, y + 26f, tableHeaderFill)
            val totY = y + 17.5f
            canvas.drawText(resources.getString(R.string.pdf_totals_row), colDateX, totY, labelPaint)
            canvas.drawText(MoneyFormatter.format(ledger.totalDebit, currency, language), colDebitRightX, totY, debitPaint)
            canvas.drawText(MoneyFormatter.format(ledger.totalCredit, currency, language), colCreditRightX, totY, creditPaint)
            canvas.drawText(
                MoneyFormatter.format(ledger.netBalance, currency, language, showSign = true),
                colBalanceRightX,
                totY,
                boldRightPaint
            )

            doc.finishPage(page)
            doc.writeTo(outputStream)
        } finally {
            doc.close()
        }
    }
}
