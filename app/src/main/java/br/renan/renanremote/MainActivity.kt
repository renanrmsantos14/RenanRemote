package br.renan.renanremote

import android.app.Application
import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.renan.renanremote.catalog.CatalogAssets
import br.renan.renanremote.devices.DeviceStore
import br.renan.renanremote.devices.migrateLegacy
import br.renan.renanremote.ir.IrSender
import br.renan.renanremote.ui.RenanRemoteApp
import br.renan.renanremote.update.UpdateViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/** O que o app cria uma vez só e atravessa a recriação da tela. */
class AppViewModel(app: Application) : AndroidViewModel(app) {
    val catalog = CatalogAssets(app.assets::open)
    val emitter = IrSender(app)

    private val _store = MutableStateFlow<DeviceStore?>(null)

    /** Nulo enquanto lê os aparelhos e migra, para o Início não piscar vazio. */
    val store: StateFlow<DeviceStore?> = _store.asStateFlow()

    init {
        viewModelScope.launch {
            _store.value = withContext(Dispatchers.IO) {
                val store = DeviceStore(File(app.filesDir, "devices.json"))
                val info = app.packageManager.getPackageInfo(app.packageName, 0)
                try {
                    migrateLegacy(
                        prefs = app.getSharedPreferences("remote", Context.MODE_PRIVATE),
                        updated = info.firstInstallTime != info.lastUpdateTime,
                        store = store,
                        catalog = catalog,
                    )
                } catch (e: IOException) {
                    // Catálogo que não leu: o app abre sem os aparelhos antigos e tenta de novo na próxima vez.
                    Log.w("AppViewModel", "Migração não rodou", e)
                }
                store
            }
        }
    }
}

class MainActivity : ComponentActivity() {
    private val app: AppViewModel by viewModels()
    private val updates: UpdateViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val store by app.store.collectAsState()
            val update by updates.state.collectAsState()
            // Até lá fica o fundo preto da janela.
            store?.let {
                RenanRemoteApp(it, app.catalog, app.emitter, update, onInstallUpdate = { updates.install(context) })
            }
        }
    }
}
