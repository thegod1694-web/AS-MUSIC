package com.music.bitchord.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.music.bitchord.R
import java.math.BigDecimal

private const val AS_MUSIC_UPI_ID = "kewat3672@nyes"
private const val AS_MUSIC_PAYEE = "Ashish Sahani"

@Composable
fun SupportUsScreen(contentPadding: PaddingValues = PaddingValues()) {
    val context = LocalContext.current
    var customAmount by remember { mutableStateOf("") }
    var showThanks by remember { mutableStateOf(false) }

    fun pay(amount: String) {
        val value = amount.toBigDecimalOrNull()
        if (value == null || value <= BigDecimal.ZERO || value > BigDecimal("100000")) {
            Toast.makeText(context, "Enter a valid amount", Toast.LENGTH_SHORT).show()
            return
        }

        val uri = Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", AS_MUSIC_UPI_ID)
            .appendQueryParameter("pn", AS_MUSIC_PAYEE)
            .appendQueryParameter("am", value.stripTrailingZeros().toPlainString())
            .appendQueryParameter("cu", "INR")
            .appendQueryParameter("tn", "Support AS-MUSIC")
            .build()

        val intent = Intent(Intent.ACTION_VIEW, uri)
        try {
            context.startActivity(Intent.createChooser(intent, "Support AS-MUSIC with UPI"))
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "No compatible UPI app found. You can scan the QR code instead.",
                Toast.LENGTH_LONG,
            ).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 72.dp, bottom = contentPadding.calculateBottomPadding() + 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            "Support AS-MUSIC",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Text(
            "AS-MUSIC is free to use. Donations are completely optional and never unlock paid features. " +
                "If you enjoy the app, you can support its continued development.",
            style = MaterialTheme.typography.bodyMedium,
        )

        Card(shape = RoundedCornerShape(20.dp)) {
            Image(
                painter = painterResource(R.drawable.as_music_donation_qr),
                contentDescription = "UPI donation QR code for AS-MUSIC",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .heightIn(max = 320.dp),
                contentScale = ContentScale.Fit,
            )
        }

        Text(
            "Payee: $AS_MUSIC_PAYEE",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            "Scan the QR code with any UPI app, or choose an amount below.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Text("Choose an amount", style = MaterialTheme.typography.titleMedium)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            listOf("10", "20", "50", "100").forEach { amount ->
                OutlinedButton(
                    onClick = { pay(amount) },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                ) {
                    Text("₹$amount")
                }
            }
        }

        OutlinedTextField(
            value = customAmount,
            onValueChange = {
                customAmount = it.filter { ch -> ch.isDigit() || ch == '.' }.take(8)
            },
            label = { Text("Custom amount (₹)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = { pay(customAmount) },
            modifier = Modifier.fillMaxWidth(),
            enabled = customAmount.isNotBlank(),
        ) {
            Text("Continue with UPI")
        }

        OutlinedButton(
            onClick = { showThanks = true },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("I have completed my donation")
        }

        if (showThanks) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                ),
            ) {
                Text(
                    "Thank you so much for supporting AS-MUSIC! ❤️ Your contribution helps us " +
                        "continue developing and improving this project. We truly appreciate your " +
                        "kindness and support. Keep listening. Keep supporting. Keep the music alive! 🎵 " +
                        "— Team AS-MUSIC\n\nThis is an appreciation message, not confirmation that a payment was completed.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        Text(
            "Donations are optional. AS-MUSIC does not automatically verify UPI payments.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
