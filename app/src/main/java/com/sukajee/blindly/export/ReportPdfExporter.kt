package com.sukajee.blindly.export

import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.provider.MediaStore
import com.sukajee.blindly.core.measurement.InsideMountCalculator
import com.sukajee.blindly.core.measurement.MeasurementValidator
import com.sukajee.blindly.core.measurement.WindowMeasurement
import com.sukajee.blindly.core.model.BlindWindow
import com.sukajee.blindly.core.model.Room
import com.sukajee.blindly.core.model.WindowStatus
import com.sukajee.blindly.core.model.WindowType
import com.sukajee.blindly.ui.components.displayName
import com.sukajee.blindly.ui.viewmodel.BlindlyUiState
import java.io.FileOutputStream
import java.io.OutputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.max

object ReportPdfExporter {
    fun saveToDownloads(
        context: Context,
        state: BlindlyUiState
    ): Result<Uri> {
        val fileName = buildFileName(state)
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, PDF_MIME_TYPE)
            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                "${Environment.DIRECTORY_DOWNLOADS}/Blindly"
            )
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }

        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: return Result.failure(IllegalStateException("Unable to create PDF file."))

        return runCatching {
            resolver.openOutputStream(uri)?.use { outputStream ->
                ReportPdfRenderer.render(
                    state = state,
                    outputStream = outputStream
                )
            } ?: error("Unable to open PDF file.")

            values.clear()
            values.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            uri
        }.onFailure {
            resolver.delete(uri, null, null)
        }
    }

    fun print(
        context: Context,
        state: BlindlyUiState
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
        printManager.print(
            state.project.name.ifBlank { "Blindly Report" },
            ReportPrintDocumentAdapter(
                fileName = buildFileName(state),
                state = state
            ),
            PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.NA_LETTER.asLandscape())
                .setColorMode(PrintAttributes.COLOR_MODE_MONOCHROME)
                .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                .build()
        )
    }

    private fun buildFileName(state: BlindlyUiState): String {
        val safeProjectName = state.project.name
            .ifBlank { "Blindly" }
            .replace(Regex("[^A-Za-z0-9._-]+"), "_")
            .trim('_')
            .ifBlank { "Blindly" }

        val timestamp = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm"))

        return "${safeProjectName}_measurement_report_$timestamp.pdf"
    }

    private const val PDF_MIME_TYPE = "application/pdf"
}

private class ReportPrintDocumentAdapter(
    private val fileName: String,
    private val state: BlindlyUiState
) : PrintDocumentAdapter() {

    override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes?,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback,
        extras: Bundle?
    ) {
        if (cancellationSignal?.isCanceled == true) {
            callback.onLayoutCancelled()
            return
        }

        callback.onLayoutFinished(
            PrintDocumentInfo.Builder(fileName)
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                .build(),
            true
        )
    }

    override fun onWrite(
        pages: Array<out PageRange>?,
        destination: ParcelFileDescriptor?,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback
    ) {
        if (cancellationSignal?.isCanceled == true) {
            callback.onWriteCancelled()
            return
        }

        try {
            FileOutputStream(destination?.fileDescriptor).use { outputStream ->
                ReportPdfRenderer.render(
                    state = state,
                    outputStream = outputStream
                )
            }
            callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (exception: Exception) {
            callback.onWriteFailed(exception.message)
        }
    }
}

private object ReportPdfRenderer {
    const val PAGE_WIDTH = 792
    const val PAGE_HEIGHT = 612
    const val MARGIN = 36f
    const val TABLE_ROW_HEIGHT = 30f

    fun render(
        state: BlindlyUiState,
        outputStream: OutputStream
    ) {
        val document = PdfDocument()
        try {
            val writer = PdfPageWriter(document)

            writer.drawTitle("Blindly Measurement Report")
            writer.drawMutedText(state.project.name)
            writer.drawMutedText(
                "Generated ${LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a"))}"
            )
            writer.addSpace(16f)
            writer.drawSummary(state)
            writer.addSpace(18f)

            state.floors
                .sortedBy { it.sortOrder }
                .forEach { floor ->
                    writer.ensureSpace(64f)
                    writer.drawSectionTitle(floor.name)

                    val rooms = state.rooms
                        .filter { it.floorId == floor.id }
                        .sortedBy { it.sortOrder }

                    if (rooms.isEmpty()) {
                        writer.drawMutedText("No rooms added.")
                        writer.addSpace(10f)
                    }

                    rooms.forEach { room ->
                        writer.drawRoomTable(
                            room = room,
                            state = state
                        )
                    }
                }

            writer.finish()
            document.writeTo(outputStream)
        } finally {
            document.close()
        }
    }
}

private class PdfPageWriter(
    private val document: PdfDocument
) {
    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        textSize = 22f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(20, 20, 20)
        textSize = 15f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(35, 35, 35)
        textSize = 9.5f
    }
    private val boldBodyPaint = Paint(bodyPaint).apply {
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val mutedPaint = Paint(bodyPaint).apply {
        color = Color.rgb(95, 95, 95)
    }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(210, 210, 210)
        strokeWidth = 1f
        style = Paint.Style.STROKE
    }
    private val headerFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(238, 238, 238)
        style = Paint.Style.FILL
    }

    private var page: PdfDocument.Page? = null
    private var canvas: Canvas? = null
    private var y = ReportPdfRenderer.MARGIN

    init {
        newPage()
    }

    fun finish() {
        page?.let(document::finishPage)
        page = null
        canvas = null
    }

    fun drawTitle(text: String) {
        ensureSpace(30f)
        drawText(text, ReportPdfRenderer.MARGIN, y + 18f, titlePaint)
        y += 28f
    }

    fun drawSectionTitle(text: String) {
        ensureSpace(26f)
        drawText(text, ReportPdfRenderer.MARGIN, y + 15f, sectionPaint)
        y += 24f
    }

    fun drawMutedText(text: String) {
        ensureSpace(16f)
        drawText(text, ReportPdfRenderer.MARGIN, y + 10f, mutedPaint)
        y += 14f
    }

    fun addSpace(space: Float) {
        y += space
    }

    fun ensureSpace(requiredHeight: Float) {
        if (y + requiredHeight > ReportPdfRenderer.PAGE_HEIGHT - ReportPdfRenderer.MARGIN) {
            newPage()
        }
    }

    fun drawSummary(state: BlindlyUiState) {
        val measurableWindows = state.windows.filter { it.windowType != WindowType.BAY }
        val readyCount = measurableWindows.count { it.status == WindowStatus.READY_TO_ORDER }
        val needsReviewCount = measurableWindows.count { it.status == WindowStatus.NEEDS_REVIEW }
        val openCount = measurableWindows.count {
            it.status == WindowStatus.NOT_STARTED || it.status == WindowStatus.IN_PROGRESS
        }

        val metrics = listOf(
            "Rooms" to state.rooms.size.toString(),
            "Windows / Panels" to measurableWindows.size.toString(),
            "Ready" to readyCount.toString(),
            "Needs Review" to needsReviewCount.toString(),
            "Open" to openCount.toString()
        )

        ensureSpace(54f)
        val left = ReportPdfRenderer.MARGIN
        val width = (ReportPdfRenderer.PAGE_WIDTH - ReportPdfRenderer.MARGIN * 2) / metrics.size
        val top = y
        val bottom = y + 46f

        metrics.forEachIndexed { index, metric ->
            val cellLeft = left + index * width
            canvas?.drawRect(cellLeft, top, cellLeft + width, bottom, headerFillPaint)
            canvas?.drawRect(cellLeft, top, cellLeft + width, bottom, linePaint)
            drawText(metric.second, cellLeft + 8f, top + 20f, sectionPaint)
            drawText(metric.first, cellLeft + 8f, top + 36f, mutedPaint)
        }

        y = bottom
    }

    fun drawRoomTable(
        room: Room,
        state: BlindlyUiState
    ) {
        val parentWindows = state.windows
            .filter { it.roomId == room.id && it.parentWindowId == null }
            .sortedBy { it.sortOrder }

        ensureSpace(62f)
        drawText(room.name, ReportPdfRenderer.MARGIN, y + 14f, boldBodyPaint)
        y += 20f
        drawTableHeader()

        if (parentWindows.isEmpty()) {
            drawTableRow(
                values = listOf("No windows added.", "", "", "", "", "")
            )
        }

        parentWindows.forEach { window ->
            if (window.windowType == WindowType.BAY) {
                ensureSpace(22f)
                drawText(
                    "${window.label} (${state.windows.count { it.parentWindowId == window.id }} panels)",
                    ReportPdfRenderer.MARGIN,
                    y + 12f,
                    boldBodyPaint
                )
                y += 18f

                state.windows
                    .filter { it.parentWindowId == window.id }
                    .sortedBy { it.sortOrder }
                    .forEach { panel ->
                        drawWindowRow(panel)
                    }
            } else {
                drawWindowRow(window)
            }
        }

        addSpace(12f)
    }

    private fun drawTableHeader() {
        drawTableRow(
            values = listOf("Window", "Type", "Suggested", "Depth", "Status", "Warnings"),
            header = true
        )
    }

    private fun drawWindowRow(window: BlindWindow) {
        val suggestion = InsideMountCalculator.calculate(window.measurement)
        val warnings = MeasurementValidator.validateInsideMount(window.measurement)

        drawTableRow(
            values = listOf(
                window.label,
                window.windowType.displayName(),
                "${suggestion.suggestedWidth?.displayText() ?: "-"} x ${suggestion.suggestedHeight?.displayText() ?: "-"}",
                depthText(window.measurement),
                window.status.displayName(),
                if (warnings.isEmpty()) "None" else warnings.joinToString("; ")
            )
        )
    }

    private fun drawTableRow(
        values: List<String>,
        header: Boolean = false
    ) {
        ensureSpace(ReportPdfRenderer.TABLE_ROW_HEIGHT)
        val left = ReportPdfRenderer.MARGIN
        val tableWidth = ReportPdfRenderer.PAGE_WIDTH - ReportPdfRenderer.MARGIN * 2
        val widths = listOf(0.18f, 0.16f, 0.15f, 0.11f, 0.13f, 0.27f).map { tableWidth * it }
        val top = y
        val bottom = y + ReportPdfRenderer.TABLE_ROW_HEIGHT
        val paint = if (header) boldBodyPaint else bodyPaint

        if (header) {
            canvas?.drawRect(left, top, left + tableWidth, bottom, headerFillPaint)
        }

        var x = left
        values.forEachIndexed { index, value ->
            canvas?.drawRect(x, top, x + widths[index], bottom, linePaint)
            drawText(
                value = value,
                x = x + 5f,
                y = top + 18f,
                paint = paint,
                maxWidth = max(8f, widths[index] - 10f)
            )
            x += widths[index]
        }

        y = bottom
    }

    private fun newPage() {
        page?.let(document::finishPage)
        val pageInfo = PdfDocument.PageInfo.Builder(
            ReportPdfRenderer.PAGE_WIDTH,
            ReportPdfRenderer.PAGE_HEIGHT,
            document.pages.size + 1
        ).create()
        page = document.startPage(pageInfo)
        canvas = page?.canvas
        y = ReportPdfRenderer.MARGIN
    }

    private fun drawText(
        value: String,
        x: Float,
        y: Float,
        paint: Paint,
        maxWidth: Float = Float.MAX_VALUE
    ) {
        val text = value.ifBlank { "-" }
        val measured = paint.measureText(text)
        val finalText = if (measured <= maxWidth) {
            text
        } else {
            ellipsize(
                text = text,
                paint = paint,
                maxWidth = maxWidth
            )
        }
        canvas?.drawText(finalText, x, y, paint)
    }

    private fun ellipsize(
        text: String,
        paint: Paint,
        maxWidth: Float
    ): String {
        if (text.length <= 1) return text

        val ellipsis = "..."
        var end = text.length
        while (end > 1 && paint.measureText(text.take(end) + ellipsis) > maxWidth) {
            end--
        }
        return text.take(end) + ellipsis
    }
}

private fun depthText(measurement: WindowMeasurement): String {
    return measurement.depth?.displayText() ?: "-"
}
