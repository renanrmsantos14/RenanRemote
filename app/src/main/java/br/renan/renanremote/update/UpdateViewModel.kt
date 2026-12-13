package br.renan.renanremote.update

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.renan.renanremote.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Verifica no início se há versão nova no GitHub e conduz o download e a instalação. */
class UpdateViewModel : ViewModel() {
    private val _state = MutableStateFlow<UpdateUi?>(null)
    val state: StateFlow<UpdateUi?> = _state.asStateFlow()

    private var release: Release? = null

    init {
        viewModelScope.launch {
            val latest = Updates.latest() ?: return@launch
            if (latest.build > BuildConfig.VERSION_CODE) {
                release = latest
                _state.value = UpdateUi.Available(latest.version)
            }
        }
    }

    fun install(context: Context) {
        val r = release ?: return
        viewModelScope.launch {
            _state.value = UpdateUi.Downloading(r.version, 0f)
            val apk = Updates.download(context.applicationContext, r) { p ->
                _state.value = UpdateUi.Downloading(r.version, p)
            }
            if (apk == null) {
                _state.value = UpdateUi.Failed(r.version)
            } else {
                Updates.install(context, apk)
                _state.value = UpdateUi.Available(r.version)
            }
        }
    }
}
