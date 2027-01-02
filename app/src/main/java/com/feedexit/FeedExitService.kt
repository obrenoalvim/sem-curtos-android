package com.feedexit

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.accessibilityservice.GestureDescription.StrokeDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

const val INSTAGRAM = "com.instagram.android"
private const val YOUTUBE = "com.google.android.youtube"
private const val SNAPCHAT = "com.snapchat.android"
private const val ESPERA_ENTRE_SAIDAS_MS = 700L
private const val INTERVALO_DO_RELOGIO_MS = 1_000L
private const val INTERVALO_TELA_APAGADA_MS = 5_000L
private const val INTERVALO_DA_TAMPA_MS = 250L
private const val INTERVALO_ROLANDO_MS = 16L
private const val DURACAO_DO_PULO_MS = 250L
private const val FREADA_MS = 80L
private const val ESPERA_DO_INICIO_AUTOMATICO_MS = 20_000L

var servico by mutableStateOf<FeedExitService?>(null)
    private set

class FeedExitService : AccessibilityService() {
    private val relogio = Handler(Looper.getMainLooper())
    private val tampa by lazy { TampaDeVideos(this) }
    private val cobrirDeNovo = Runnable(::cobrirVideos)
    private val conferirDeNovo = Runnable(::conferirTela)
    private var descendo: Boolean? = null
    private var puladas = emptyList<Rect>()
    private var ultimaSaida = 0L
    private var vistoEm: Long? = null
    private var appVisto: String? = null

    override fun onServiceConnected() {
        servico = this
        terminarPausa()
        tirarAvisoDeParada()
        agendarVigia()
        relogio.postDelayed(::avisarInicioAutomatico, ESPERA_DO_INICIO_AUTOMATICO_MS)
        observarBancos()
        relogio.postDelayed({ conferir(rootInActiveWindow?.packageName?.toString()) }, INTERVALO_DO_RELOGIO_MS)
    }

    override fun onDestroy() {
        relogio.removeCallbacksAndMessages(null)
        tampa.tirar()
        servico = null
        super.onDestroy()
    }

    override fun onAccessibilityEvent(evento: AccessibilityEvent) {
        if (evento.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED && evento.scrollDeltaY != 0) descendo = evento.scrollDeltaY > 0
        conferir(evento.packageName?.toString())
    }

    private fun conferir(pacote: String?) {
        if (pacote in bancos) return pausarParaBanco()
        conferirTela()
        cobrirVideos()
    }

    override fun onInterrupt() = Unit

    fun observarBancos() {
        serviceInfo = serviceInfo.apply { packageNames = (APPS_DE_VIDEO + bancos).toTypedArray() }
    }

    private fun conferirTela() {
        relogio.removeCallbacks(conferirDeNovo)
        if (!getSystemService(PowerManager::class.java).isInteractive) {
            vistoEm = null
            if (appVisto != null) relogio.postDelayed(conferirDeNovo, INTERVALO_TELA_APAGADA_MS)
            return
        }
        val espera = ultimaSaida + ESPERA_ENTRE_SAIDAS_MS - SystemClock.uptimeMillis()
        if (espera > 0) {
            relogio.postDelayed(conferirDeNovo, espera)
            return
        }
        val tela = rootInActiveWindow
        val pacote = tela?.packageName?.toString()
        val conversas = tela?.let(::conversasFechadas)
        val miniatura = windows.firstOrNull { it.isInPictureInPictureMode }?.root
        val limitado = pacote?.takeIf(::temLimite)?.takeIf { it != INSTAGRAM || !soConversas && (conversas != null || telaSemAbasForaDasConversas(tela)) }
            ?: miniatura?.packageName?.toString()?.takeIf(::temLimite)
        if (limitado != null) contarTempo(limitado) else vistoEm = null
        appVisto = limitado ?: appVisto?.takeIf { visto -> windows.any { it.root?.packageName?.toString() == visto } }
        if (appVisto != null) relogio.postDelayed(conferirDeNovo, INTERVALO_DO_RELOGIO_MS)
        miniatura?.takeIf { acabou(it.packageName?.toString()) }?.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_DISMISS.id)
        if (tela == null || !sairDaTela(tela, conversas)) return
        ultimaSaida = SystemClock.uptimeMillis()
        Log.i("FeedExit", "saiu de $pacote")
    }

    private fun sairDaTela(tela: AccessibilityNodeInfo, conversas: AccessibilityNodeInfo?): Boolean {
        val pacote = tela.packageName?.toString()
        val acabou = acabou(pacote)
        if (conversas != null && (soConversas || acabou) && conversas.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true
        if (acabou && pacote != INSTAGRAM) return fecharPorTempo(pacote)
        if (acabou && telaSemAbasForaDasConversas(tela)) return performGlobalAction(GLOBAL_ACTION_BACK)
        return saidaDoCurto(tela)?.invoke() == true
    }

    private fun acabou(pacote: String?) = pacote != null && temLimite(pacote) && acabouOTempo(limiteDe(pacote), usoDeHoje(pacote))

    private fun fecharPorTempo(pacote: String?): Boolean {
        Toast.makeText(this, getString(R.string.tempo_acabou, pacote?.let(::nomeDoApp)), Toast.LENGTH_LONG).show()
        return performGlobalAction(GLOBAL_ACTION_HOME)
    }

    private fun temLimite(pacote: String) = pacote in APPS_COM_LIMITE && limiteDe(pacote) > 0

    private fun cobrirVideos() {
        relogio.removeCallbacks(cobrirDeNovo)
        val tela = rootInActiveWindow.takeIf { getSystemService(PowerManager::class.java).isInteractive }
        val abas = tela?.let(::conversasFechadas)?.area()
        val feed = abas?.let { Rect(0, topoDoFeed(tela), resources.displayMetrics.widthPixels, it.top) }
        val videos = feed?.let { videosDoFeed(tela, it) }.orEmpty()
        val mudou = tampa.cobrir(videos)
        when {
            feed == null -> descendo = null
            mudou -> puladas = emptyList()
            else -> pularVideo(feed, videos)
        }
        val instagramNaTela = tampa.visivel || windows.any { it.root?.packageName?.toString() == INSTAGRAM }
        if (instagramNaTela) relogio.postDelayed(cobrirDeNovo, if (mudou) INTERVALO_ROLANDO_MS else INTERVALO_DA_TAMPA_MS)
    }

    private fun topoDoFeed(tela: AccessibilityNodeInfo) =
        listOfNotNull(tela.visivel("$INSTAGRAM:id/main_feed_action_bar"), tela.visivel("$INSTAGRAM:id/overlay_stories_tray_container"))
            .filter { it.refresh() && it.isVisibleToUser }
            .maxOfOrNull { it.area().bottom } ?: 0

    private fun videosDoFeed(tela: AccessibilityNodeInfo, feed: Rect) =
        tela.findAccessibilityNodeInfosByViewId("$INSTAGRAM:id/video_container")
            .filter { it.refresh() && it.isVisibleToUser }
            .map { it.area() }
            .filter { it.intersect(feed) }
            .distinct()

    private fun pularVideo(feed: Rect, videos: List<Rect>) {
        val paraBaixo = descendo ?: return
        val video = videos.maxByOrNull { it.height() } ?: return
        if (video.height() < feed.height() / 2 || videos == puladas) return
        puladas = videos
        val x = video.exactCenterX()
        val inicio = if (paraBaixo) feed.bottom - 1f else feed.top + 1f
        val distancia = if (paraBaixo) video.bottom - feed.top else feed.bottom - video.top
        val fim = if (paraBaixo) inicio - distancia else inicio + distancia
        val arrasto = StrokeDescription(Path().apply { moveTo(x, inicio); lineTo(x, fim.coerceAtLeast(0f)) }, 0, DURACAO_DO_PULO_MS, true)
        val freada = arrasto.continueStroke(Path().apply { moveTo(x, fim.coerceAtLeast(0f)) }, 0, FREADA_MS, false)
        dispatchGesture(GestureDescription.Builder().addStroke(arrasto).build(), object : GestureResultCallback() {
            override fun onCompleted(gesto: GestureDescription) {
                dispatchGesture(GestureDescription.Builder().addStroke(freada).build(), null, null)
            }
        }, null)
    }

    private fun AccessibilityNodeInfo.area() = Rect().also(::getBoundsInScreen)

    private fun saidaDoCurto(tela: AccessibilityNodeInfo): (() -> Boolean)? {
        val voltar = { performGlobalAction(GLOBAL_ACTION_BACK) }
        val irParaInicio = { performGlobalAction(GLOBAL_ACTION_HOME) }
        val fecharReels = { sairDoReels(tela) }
        return when (tela.packageName?.toString()) {
            INSTAGRAM -> when {
                tela.mostra("$INSTAGRAM:id/clips_viewer_view_pager") -> fecharReels.takeUnless { videoDeConversaLiberado(tela) }
                tela.mostra("$INSTAGRAM:id/context_menu_options_list") -> voltar.takeIf { previaDeVideo() }
                else -> null
            }
            YOUTUBE -> voltar.takeIf { tela.mostra("$YOUTUBE:id/reel_recycler") || tela.mostra("$YOUTUBE:id/reel_player_page_container") }
            SNAPCHAT -> voltar.takeIf { tela.mostra("$SNAPCHAT:id/spotlight_container") }
            in NAVEGADORES -> voltar.takeIf { tela.abriuEnderecoCurto() }
            in APPS_SO_DE_CURTOS -> irParaInicio
            else -> null
        }
    }

    private fun contarTempo(pacote: String) {
        val agora = SystemClock.uptimeMillis()
        val passou = vistoEm?.takeIf { appVisto == pacote }?.let { agora - it } ?: 0
        if (passou in 1 until INTERVALO_DO_RELOGIO_MS) return
        vistoEm = agora
        val antes = usoDeHoje(pacote)
        val depois = antes.mais(passou.coerceAtMost(2 * INTERVALO_DO_RELOGIO_MS))
        guardarUso(pacote, depois)
        if (entrouNoUltimoMinuto(limiteDe(pacote), antes, depois)) {
            Toast.makeText(this, getString(R.string.tempo_acabando, nomeDoApp(pacote)), Toast.LENGTH_LONG).show()
        }
    }

    private fun sairDoReels(tela: AccessibilityNodeInfo): Boolean {
        val naAbaReels = tela.visivel("$INSTAGRAM:id/clips_tab")?.isSelected == true
        val inicio = tela.visivel("$INSTAGRAM:id/feed_tab")
        if (naAbaReels && inicio?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true) return true
        return performGlobalAction(GLOBAL_ACTION_BACK)
    }

    private fun conversasFechadas(tela: AccessibilityNodeInfo) =
        tela.takeIf { it.packageName?.toString() == INSTAGRAM }?.visivel("$INSTAGRAM:id/direct_tab")?.takeUnless { it.isSelected }

    private fun telaSemAbasForaDasConversas(tela: AccessibilityNodeInfo) =
        !tela.mostra("$INSTAGRAM:id/direct_tab") && !tela.mostra("$INSTAGRAM:id/direct_thread_header") &&
            TELAS_FORA_DAS_CONVERSAS.any { tela.mostra("$INSTAGRAM:id/$it") }

    private fun videoDeConversaLiberado(tela: AccessibilityNodeInfo) =
        liberarConversas && veioDeConversa(comentando(tela)) { tela.mostra("$INSTAGRAM:id/$it") }

    private fun comentando(tela: AccessibilityNodeInfo) =
        tela.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)?.viewIdResourceName == "$INSTAGRAM:id/$CAIXA_DE_COMENTARIO"

    private fun previaDeVideo() = windows
        .firstNotNullOfOrNull { it.root?.visivel("$INSTAGRAM:id/peek_container") }
        ?.mostra("$INSTAGRAM:id/row_feed_photo_imageview") == false

    private fun AccessibilityNodeInfo.visivel(id: String) =
        findAccessibilityNodeInfosByViewId(id).firstOrNull { it.isVisibleToUser }

    private fun AccessibilityNodeInfo.mostra(id: String) = visivel(id) != null

    private fun AccessibilityNodeInfo.abriuEnderecoCurto(): Boolean {
        val barra = findAccessibilityNodeInfosByViewId("$packageName:id/url_bar").firstOrNull() ?: return false
        return !barra.isFocused && enderecoCurto(barra.text?.toString().orEmpty())
    }

    companion object {
        private val NAVEGADORES = setOf("com.brave.browser", "com.android.chrome", "com.microsoft.emmx", "com.vivaldi.browser")
        private val APPS_SO_DE_CURTOS =
            setOf("com.zhiliaoapp.musically", "com.zhiliaoapp.musically.go", "com.ss.android.ugc.trill", "com.ss.android.ugc.aweme", "com.kwai.video")
        private val TELAS_FORA_DAS_CONVERSAS =
            listOf("profile_header_container", "profile_tabs_container", "row_feed_profile_header", "row_feed_view_group_buttons", "search_tab_bar_layout", "reel_viewer_root")
        val APPS_COM_LIMITE = listOf(INSTAGRAM, YOUTUBE) + NAVEGADORES
        val APPS_DE_VIDEO = NAVEGADORES + APPS_SO_DE_CURTOS + INSTAGRAM + YOUTUBE + SNAPCHAT
    }
}
