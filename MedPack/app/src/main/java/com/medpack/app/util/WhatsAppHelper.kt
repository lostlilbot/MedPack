package com.medpack.app.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.telephony.SmsManager
import android.widget.Toast

object WhatsAppHelper {
    
    /**
     * Check if WhatsApp is installed on the device
     */
    fun isWhatsAppInstalled(context: Context): Boolean {
        return try {
            context.packageManager.getPackageInfo("com.whatsapp", PackageManager.GET_ACTIVITIES)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }
    
    /**
     * Send order details via WhatsApp
     * @param context Application context
     * @param phoneNumber Target phone number (with country code, e.g., +50412345678)
     * @param orderNumber Order ID
     * @param buyerName Buyer's name
     * @param total Order total
     * @param salespersonName Salesperson's name
     * @param pdfUri Optional PDF attachment URI
     * @return true if intent was sent successfully
     */
    fun sendOrderViaWhatsApp(
        context: Context,
        phoneNumber: String,
        orderNumber: String,
        buyerName: String,
        total: Double,
        salespersonName: String,
        pdfUri: Uri? = null
    ): Boolean {
        val message = buildString {
            append("New Order #$orderNumber\n")
            append("From: $buyerName\n")
            append("Total: L$total\n")
            append("Salesperson: $salespersonName\n")
            append("\nSent via MedPack App")
        }
        
        return try {
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                type = if (pdfUri != null) "application/pdf" else "text/plain"
                putExtra(Intent.EXTRA_PHONE_NUMBER, phoneNumber)
                putExtra(Intent.EXTRA_TEXT, message)
                if (pdfUri != null) {
                    putExtra(Intent.EXTRA_STREAM, pdfUri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                setPackage("com.whatsapp")
            }
            
            context.startActivity(sendIntent)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Failed to open WhatsApp", Toast.LENGTH_SHORT).show()
            false
        }
    }
    
    /**
     * Send order details to multiple WhatsApp numbers
     */
    fun sendOrderToMultipleNumbers(
        context: Context,
        phoneNumbers: List<String>,
        orderNumber: String,
        buyerName: String,
        total: Double,
        salespersonName: String,
        pdfUri: Uri? = null
    ) {
        for (phoneNumber in phoneNumbers) {
            sendOrderViaWhatsApp(
                context = context,
                phoneNumber = phoneNumber,
                orderNumber = orderNumber,
                buyerName = buyerName,
                total = total,
                salespersonName = salespersonName,
                pdfUri = pdfUri
            )
        }
    }
    
    /**
     * Fallback to SMS if WhatsApp is not available
     */
    fun sendOrderViaSms(
        context: Context,
        phoneNumber: String,
        orderNumber: String,
        buyerName: String,
        total: Double,
        salespersonName: String
    ): Boolean {
        val message = buildString {
            append("New Order #$orderNumber. ")
            append("From: $buyerName. ")
            append("Total: L$total. ")
            append("Salesperson: $salespersonName")
        }
        
        return try {
            val smsManager = context.getSystemService(SmsManager::class.java)
            
            // Split message if too long
            val parts = smsManager.divideMessage(message)
            if (parts.size > 1) {
                smsManager.sendMultipartTextMessage(
                    phoneNumber,
                    null,
                    parts,
                    null,
                    null
                )
            } else {
                smsManager.sendTextMessage(phoneNumber, null, message, null, null)
            }
            
            Toast.makeText(context, "SMS sent successfully", Toast.LENGTH_SHORT).show()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Failed to send SMS", Toast.LENGTH_SHORT).show()
            false
        }
    }
    
    /**
     * Format phone number to international format
     */
    fun formatPhoneNumber(phoneNumber: String): String {
        val digits = phoneNumber.filter { it.isDigit() }
        
        return when {
            digits.startsWith("504") -> "+$digits"
            digits.startsWith("0") && digits.length > 1 -> "+504${digits.substring(1)}"
            digits.length == 8 -> "+504$digits"
            digits.length == 9 -> "+$digits"
            else -> if (digits.startsWith("+")) digits else "+$digits"
        }
    }
    
    /**
     * Open WhatsApp with pre-filled message (without specific phone number - opens contact picker)
     */
    fun openWhatsApp(context: Context, message: String) {
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
                setPackage("com.whatsapp")
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "WhatsApp not installed", Toast.LENGTH_SHORT).show()
        }
    }
}
