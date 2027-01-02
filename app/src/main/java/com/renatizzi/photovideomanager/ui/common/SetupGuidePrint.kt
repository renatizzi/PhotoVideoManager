package com.renatizzi.photovideomanager.ui.common

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.core.content.FileProvider
import com.renatizzi.photovideomanager.domain.setup.SetupCasoACopy
import java.io.File

@Composable
fun SetupGuidePrintRow(
    modifier: Modifier = Modifier,
    onOpenGuide: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    Text(
        text = buildAnnotatedString {
            append(SetupCasoACopy.PRINT_TEXT)
            append(' ')
            withStyle(
                SpanStyle(
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic,
                ),
            ) {
                append(SetupCasoACopy.PRINT_ACTION)
            }
        },
        style = MaterialTheme.typography.bodyMedium,
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                if (onOpenGuide != null) onOpenGuide() else openCasoASetupGuide(context)
            },
    )
}

fun openCasoASetupGuide(context: Context) {
    runCatching {
        val dir = File(context.cacheDir, "setup_guide").apply { mkdirs() }
        val out = File(dir, "Guida_Setup_Caso_A.pdf")
        if (!out.isFile || out.length() == 0L) {
            context.assets.open(SetupCasoACopy.GUIDE_ASSET).use { input ->
                out.outputStream().use { output -> input.copyTo(output) }
            }
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            out,
        )
        val view = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(view)
    }
}
