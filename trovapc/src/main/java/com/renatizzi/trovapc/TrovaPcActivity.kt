package com.renatizzi.trovapc

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlin.concurrent.thread

class TrovaPcActivity : ComponentActivity() {
    private var guidaAperta by mutableStateOf(false)
    private var ricerca by mutableStateOf(false)
    private var wifiOff by mutableStateOf(false)
    private var cercato by mutableStateOf(false)
    private var trovati by mutableStateOf<List<PcTrovato>>(emptyList())
    private var manuale by mutableStateOf("")
    private var erroreManuale by mutableStateOf("")
    private var scelto by mutableStateOf<String?>(null)

    private val permesso = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        avviaRicerca()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                    ) {
                        Text(getString(R.string.titolo), style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(8.dp))
                        if (guidaAperta) {
                            Text(getString(R.string.guida_aperta))
                            Text(getString(R.string.intro))
                            Text(getString(R.string.istruzioni))
                            TextButton(onClick = { guidaAperta = false }) {
                                Text(getString(R.string.chiudi_guida))
                            }
                        } else {
                            TextButton(onClick = { guidaAperta = true }) {
                                Text(getString(R.string.guida))
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        val scelta = scelto
                        if (scelta != null) {
                            Text(getString(R.string.esito))
                            Text(scelta)
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(onClick = { scelto = null }, modifier = Modifier.fillMaxWidth()) {
                                Text(getString(R.string.indietro))
                            }
                        } else {
                            Text(getString(R.string.intro))
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = { chiediECerca() },
                                enabled = !ricerca,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(getString(R.string.cerca))
                            }
                            if (ricerca) {
                                Spacer(Modifier.height(8.dp))
                                Text(getString(R.string.ricerca))
                            }
                            if (wifiOff) {
                                Spacer(Modifier.height(8.dp))
                                Text(getString(R.string.wifi_off))
                            }
                            if (cercato && !ricerca && !wifiOff && trovati.isEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                Text(getString(R.string.nessun_pc))
                            }
                            if (trovati.isNotEmpty() && !ricerca) {
                                Spacer(Modifier.height(8.dp))
                                trovati.forEach { pc ->
                                    val etichetta = if (pc.nome == pc.indirizzo) pc.indirizzo else "${pc.nome} (${pc.indirizzo})"
                                    OutlinedButton(
                                        onClick = { scelto = etichetta },
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(etichetta)
                                    }
                                }
                            }
                            if (cercato && !ricerca) {
                                Spacer(Modifier.height(12.dp))
                                Text(getString(R.string.istruzioni_titolo))
                                Text(getString(R.string.istruzioni))
                                OutlinedTextField(
                                    value = manuale,
                                    onValueChange = {
                                        manuale = it
                                        erroreManuale = ""
                                    },
                                    label = { Text(getString(R.string.campo)) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                )
                                if (erroreManuale.isNotEmpty()) {
                                    Text(erroreManuale)
                                }
                                Button(
                                    onClick = { usaManuale() },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(getString(R.string.usa_manuale))
                                }
                                OutlinedButton(
                                    onClick = { chiediECerca() },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(getString(R.string.riprova))
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { finish() },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(getString(R.string.indietro))
                            }
                        }
                    }
                }
            }
        }
    }

    private fun chiediECerca() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.NEARBY_WIFI_DEVICES) != PackageManager.PERMISSION_GRANTED
        ) {
            permesso.launch(Manifest.permission.NEARBY_WIFI_DEVICES)
            return
        }
        avviaRicerca()
    }

    private fun avviaRicerca() {
        if (!CercaPc.wifiCollegato(this)) {
            wifiOff = true
            ricerca = false
            cercato = true
            trovati = emptyList()
            return
        }
        wifiOff = false
        ricerca = true
        cercato = true
        thread {
            val esito = try {
                CercaPc.cerca(this)
            } catch (_: Exception) {
                emptyList()
            }
            runOnUiThread {
                trovati = esito
                ricerca = false
            }
        }
    }

    private fun usaManuale() {
        val valore = manuale.trim()
        if (!RetePc.manualeValido(valore)) {
            erroreManuale = getString(R.string.manuale_vuoto)
            return
        }
        scelto = valore
    }
}
