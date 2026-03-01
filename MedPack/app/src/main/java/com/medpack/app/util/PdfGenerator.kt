package com.medpack.app.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.medpack.app.domain.model.Order
import com.medpack.app.domain.model.OrderItem
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfGenerator {
    
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 40
    private const val LINE_HEIGHT = 20
    
    fun generateOrderPdf(
        context: Context,
        order: Order,
        buyerName: String,
        buyerAddress: String,
        buyerPhone: String,
        salespersonName: String,
        isDraft: Boolean = false
    ): Uri? {
        val document = PdfDocument()
        
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas
            
            var yPosition = MARGIN.toFloat()
            
            // Title Paint
            val titlePaint = Paint().apply {
                color = Color.parseColor("#1E88E5")
                textSize = 24f
                isFakeBoldText = true
                isAntiAlias = true
            }
            
            // Header Paint
            val headerPaint = Paint().apply {
                color = Color.BLACK
                textSize = 12f
                isFakeBoldText = true
                isAntiAlias = true
            }
            
            // Body Paint
            val bodyPaint = Paint().apply {
                color = Color.BLACK
                textSize = 11f
                isAntiAlias = true
            }
            
            // Small Paint
            val smallPaint = Paint().apply {
                color = Color.GRAY
                textSize = 9f
                isAntiAlias = true
            }
            
            // Table Header Paint
            val tableHeaderPaint = Paint().apply {
                color = Color.WHITE
                textSize = 10f
                isFakeBoldText = true
                isAntiAlias = true
            }
            
            // Draw header
            canvas.drawText("MedPack", MARGIN.toFloat(), yPosition + 24, titlePaint)
            yPosition += 35f
            
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            canvas.drawText("Order Invoice", MARGIN.toFloat(), yPosition, headerPaint)
            yPosition += LINE_HEIGHT.toFloat()
            
            canvas.drawText("Date: ${dateFormat.format(order.createdAt)}", MARGIN.toFloat(), yPosition, bodyPaint)
            yPosition += LINE_HEIGHT.toFloat()
            
            canvas.drawText("Order #: ${order.orderNumber}", MARGIN.toFloat(), yPosition, bodyPaint)
            yPosition += LINE_HEIGHT.toFloat() * 2
            
            // Customer Details
            canvas.drawText("CUSTOMER DETAILS", MARGIN.toFloat(), yPosition, headerPaint)
            yPosition += LINE_HEIGHT.toFloat()
            
            canvas.drawText("Name: $buyerName", MARGIN.toFloat(), yPosition, bodyPaint)
            yPosition += LINE_HEIGHT.toFloat()
            
            canvas.drawText("Address: $buyerAddress", MARGIN.toFloat(), yPosition, bodyPaint)
            yPosition += LINE_HEIGHT.toFloat()
            
            canvas.drawText("Phone: $buyerPhone", MARGIN.toFloat(), yPosition, bodyPaint)
            yPosition += LINE_HEIGHT.toFloat()
            
            if (salespersonName.isNotEmpty()) {
                canvas.drawText("Salesperson: $salespersonName", MARGIN.toFloat(), yPosition, bodyPaint)
                yPosition += LINE_HEIGHT.toFloat()
            }
            yPosition += LINE_HEIGHT.toFloat()
            
            // Table Header
            val tableTop = yPosition
            val colProduct = MARGIN
            val colQty = 350
            val colPrice = 420
            val colTotal = 500
            
            // Draw table header background
            val headerBgPaint = Paint().apply {
                color = Color.parseColor("#1E88E5")
                style = Paint.Style.FILL
            }
            canvas.drawRect(
                MARGIN.toFloat(), 
                tableTop, 
                (PAGE_WIDTH - MARGIN).toFloat(), 
                tableTop + 25, 
                headerBgPaint
            )
            
            canvas.drawText("Product", (colProduct + 5).toFloat(), tableTop + 16, tableHeaderPaint)
            canvas.drawText("Qty", (colQty + 5).toFloat(), tableTop + 16, tableHeaderPaint)
            canvas.drawText("Price", (colPrice + 5).toFloat(), tableTop + 16, tableHeaderPaint)
            canvas.drawText("Total", (colTotal + 5).toFloat(), tableTop + 16, tableHeaderPaint)
            
            yPosition = tableTop + 30f
            
            // Table Rows
            val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)
            var alternate = false
            for (item in order.items) {
                val rowBgPaint = Paint().apply {
                    color = if (alternate) Color.parseColor("#F5F5F5") else Color.WHITE
                    style = Paint.Style.FILL
                }
                canvas.drawRect(
                    MARGIN.toFloat(), 
                    yPosition - 14, 
                    (PAGE_WIDTH - MARGIN).toFloat(), 
                    yPosition + 2, 
                    rowBgPaint
                )
                
                val productName = item.productName.take(30)
                canvas.drawText(productName, colProduct.toFloat(), yPosition, bodyPaint)
                canvas.drawText(item.quantity.toString(), colQty.toFloat(), yPosition, bodyPaint)
                canvas.drawText(currencyFormat.format(item.price), colPrice.toFloat(), yPosition, bodyPaint)
                canvas.drawText(currencyFormat.format(item.price * item.quantity), colTotal.toFloat(), yPosition, bodyPaint)
                
                yPosition += LINE_HEIGHT.toFloat()
                alternate = !alternate
            }
            
            yPosition += LINE_HEIGHT.toFloat()
            
            // Total
            val totalBgPaint = Paint().apply {
                color = Color.parseColor("#E3F2FD")
                style = Paint.Style.FILL
            }
            canvas.drawRect(
                350.toFloat(), 
                yPosition - 14, 
                (PAGE_WIDTH - MARGIN).toFloat(), 
                yPosition + 8, 
                totalBgPaint
            )
            
            canvas.drawText("TOTAL:", 350.toFloat(), yPosition, headerPaint)
            canvas.drawText(currencyFormat.format(order.total), colTotal.toFloat(), yPosition, headerPaint)
            
            yPosition += LINE_HEIGHT.toFloat() * 3
            
            // Status
            canvas.drawText("Status: ${order.status.uppercase()}", MARGIN.toFloat(), yPosition, bodyPaint)
            yPosition += LINE_HEIGHT.toFloat() * 2
            
            // Footer
            val footerY = (PAGE_HEIGHT - MARGIN).toFloat()
            canvas.drawText("Nett prices, no returns. Payment due within 30 days.", MARGIN.toFloat(), footerY - 20, smallPaint)
            canvas.drawText("Generated by MedPack App", MARGIN.toFloat(), footerY, smallPaint)
            
            // Watermark if draft
            if (isDraft) {
                val watermarkPaint = Paint().apply {
                    color = Color.parseColor("#33000000")
                    textSize = 60f
                    isFakeBoldText = true
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText("DRAFT", PAGE_WIDTH / 2f, PAGE_HEIGHT / 2f, watermarkPaint)
            }
            
            document.finishPage(page)
            
            // Save to file
            val fileName = "order_${order.orderNumber}.pdf"
            val file = File(context.cacheDir, fileName)
            FileOutputStream(file).use { outputStream ->
                document.writeTo(outputStream)
            }
            
            return FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        } finally {
            document.close()
        }
    }
    
    fun generateSimpleOrderPdf(
        context: Context,
        orderNumber: String,
        items: List<OrderItem>,
        total: Double,
        buyerName: String,
        buyerAddress: String,
        buyerPhone: String,
        salespersonName: String
    ): Uri? {
        val order = Order(
            id = orderNumber,
            orderNumber = orderNumber,
            buyerId = "",
            items = items,
            total = total,
            status = "pending",
            createdAt = Date(),
            buyerName = buyerName,
            buyerAddress = buyerAddress,
            buyerPhone = buyerPhone,
            salespersonName = salespersonName
        )
        
        return generateOrderPdf(context, order, buyerName, buyerAddress, buyerPhone, salespersonName)
    }
}
