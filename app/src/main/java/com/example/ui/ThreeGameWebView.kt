package com.example.ui

import android.annotation.SuppressLint
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.ByteArrayInputStream
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.RoomPlayer
import com.example.ui.theme.AmberGold
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import org.json.JSONArray
import org.json.JSONObject

class GameEngineController {
    private var webView: WebView? = null
    private var pageReady = false
    private val pendingScripts = mutableListOf<String>()

    fun attach(view: WebView) {
        webView = view
    }

    fun markReady() {
        pageReady = true
        val copy = pendingScripts.toList()
        pendingScripts.clear()
        copy.forEach { eval(it) }
    }

    fun detach() {
        webView = null
        pageReady = false
        pendingScripts.clear()
    }

    private fun eval(js: String) {
        val wv = webView ?: return
        if (!pageReady) {
            pendingScripts.add(js)
            return
        }
        wv.post { wv.evaluateJavascript(js, null) }
    }

    fun setLobbyState(
        charId: String,
        weaponId: String,
        skinId: String,
        subMode: String,
        volume: Float,
        muted: Boolean,
        sensitivity: Float,
        graphicsQuality: String = "HIGH"
    ) {
        val c = JSONObject.quote(charId)
        val w = JSONObject.quote(weaponId)
        val s = JSONObject.quote(skinId)
        val m = JSONObject.quote(subMode)
        val g = JSONObject.quote(graphicsQuality)
        eval("window.LBR && window.LBR.setLobbyState($c,$w,$s,$m,$volume,$muted,$sensitivity,$g);")
    }

    fun enterMatch(
        uid: String,
        training: Boolean,
        charId: String,
        weaponId: String,
        skinId: String,
        planeAngleDeg: Double,
        zoneCenterX: Double,
        zoneCenterZ: Double,
        zoneRadius: Double,
        sensitivity: Float,
        glooSkinId: String = "gloo_default",
        carSkinId: String = "car_default",
        vaultLoadoutJson: String = "",
        teamMode: String = "SOLO",
        targetPlayers: Int = 50,
        weaponSkinsJson: String = "{}",
        graphicsQuality: String = "HIGH"
    ) {
        val cfg = JSONObject().apply {
            put("uid", uid)
            put("training", training)
            put("characterId", charId)
            put("weaponId", weaponId)
            put("weaponSkinId", skinId)
            put("glooSkinId", glooSkinId)
            put("carSkinId", carSkinId)
            put("graphicsQuality", graphicsQuality)
            if (vaultLoadoutJson.isNotBlank()) {
                runCatching { JSONObject(vaultLoadoutJson) }.getOrNull()?.let {
                    put("vaultLoadout", it)
                }
            }
            put("teamMode", teamMode)
            put("targetPlayers", targetPlayers)
            put("weaponSkins", runCatching { JSONObject(weaponSkinsJson) }.getOrElse { JSONObject() })
            put("planeAngleDeg", planeAngleDeg)
            put("zoneCenterX", zoneCenterX)
            put("zoneCenterZ", zoneCenterZ)
            put("zoneRadius", zoneRadius)
            put("sensitivity", sensitivity.toDouble())
        }
        eval("window.LBR && window.LBR.enterMatch($cfg);")
    }

    fun setGraphicsQuality(quality: String) =
        eval("window.LBR && window.LBR.setGraphicsQuality(${JSONObject.quote(quality)});")

    fun enterLobby() = eval("window.LBR && window.LBR.enterLobby();")
    fun setJoystick(jx: Float, jy: Float) = eval("window.LBR && window.LBR.setJoystick($jx,$jy);")
    fun setFiring(active: Boolean) = eval("window.LBR && window.LBR.setFiring($active);")
    fun toggleAim() = eval("window.LBR && window.LBR.toggleAim();")
    fun toggleCrouch() = eval("window.LBR && window.LBR.toggleCrouch();")
    fun toggleProne() = eval("window.LBR && window.LBR.toggleProne();")
    fun interact() = eval("window.LBR && window.LBR.interact();")
    fun pickupLoot(lootId: String) = eval("window.LBR && window.LBR.pickupLoot(${JSONObject.quote(lootId)});")
    fun previewShopItem(json: String) = eval("window.LBR && window.LBR.previewShopItem(${JSONObject.quote(json)});")
    fun previewVaultItem(json: String) = eval("window.LBR && window.LBR.previewVaultItem(${JSONObject.quote(json)});")
    fun previewShowcaseWeapon(weaponId: String, skinId: String) =
        eval("window.LBR && window.LBR.previewShowcaseWeapon(${JSONObject.quote(weaponId)},${JSONObject.quote(skinId)});")
    fun setWeaponSkins(json: String) = eval("window.LBR && window.LBR.setWeaponSkins(${JSONObject.quote(json)});")
    fun setLobbyWeapon(weaponId: String) = eval("window.LBR && window.LBR.setLobbyWeapon(${JSONObject.quote(weaponId)});")
    fun applyVaultLoadout(json: String) = eval("window.LBR && window.LBR.applyVaultLoadout(${JSONObject.quote(json)});")
    fun playEmote(emoteId: String) = eval("window.LBR && window.LBR.playEmote(${JSONObject.quote(emoteId)});")
    fun playMatchEmote(emoteId: String) = eval("window.LBR && window.LBR.playMatchEmote(${JSONObject.quote(emoteId)});")
    fun setFashionStyle(json: String) = eval("window.LBR && window.LBR.setFashionStyle(${JSONObject.quote(json)});")
    fun setGlooSkin(skinId: String) = eval("window.LBR && window.LBR.setGlooSkin(${JSONObject.quote(skinId)});")
    fun setCarSkin(skinId: String) = eval("window.LBR && window.LBR.setCarSkin(${JSONObject.quote(skinId)});")
    fun setPetSkin(skinId: String) = eval("window.LBR && window.LBR.setPetSkin(${JSONObject.quote(skinId)});")
    fun resetPreviewRotation() = eval("window.LBR && window.LBR.resetPreviewRotation();")
    fun jump() = eval("window.LBR && window.LBR.jump();")
    fun reload() = eval("window.LBR && window.LBR.reload();")
    fun eject() = eval("window.LBR && window.LBR.eject();")
    fun throwGrenade() = eval("window.LBR && window.LBR.throwGrenade();")
    fun deployGlooWall() = eval("window.LBR && window.LBR.deployGlooWall();")
    fun useMedkit() = eval("window.LBR && window.LBR.useMedkit();")
    fun switchWeapon(weaponId: String) = eval("window.LBR && window.LBR.switchWeapon(${JSONObject.quote(weaponId)});")
    fun setSprintLock(active: Boolean) = eval("window.LBR && window.LBR.setSprintLock($active);")
    fun playUiClick() = eval("window.LBR && window.LBR.playUiClick();")
    fun setAudio(vol: Float, muted: Boolean) = eval("window.LBR && window.LBR.setAudio($vol,$muted);")

    fun syncRemotePlayers(players: List<RoomPlayer>) {
        val arr = JSONArray()
        players.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("playerId", p.playerId)
                    put("displayName", p.displayName)
                    put("characterId", p.characterId)
                    put("weaponId", p.weaponId)
                    put("weaponSkinId", p.weaponSkinId)
                    put("phase", p.phase)
                    put("posX", p.posX)
                    put("posY", p.posY)
                    put("posZ", p.posZ)
                    put("yaw", p.yaw)
                    put("hp", p.hp)
                    put("fireSeq", p.fireSeq)
                }
            )
        }
        val quoted = JSONObject.quote(arr.toString())
        eval("window.LBR && window.LBR.syncRemotePlayers($quoted);")
    }
}

private class JsBridge(
    private val onHudUpdate: (HudState) -> Unit,
    private val onLocalTransform: (String, Double, Double, Double, Double, Int, Int, Int, Boolean) -> Unit,
    private val onRemoteHit: (String, Int) -> Unit,
    private val onMatchEnded: (Boolean, Int) -> Unit,
    private val onEngineReady: () -> Unit = {}
) {
    @JavascriptInterface
    fun onHudUpdate(jsonStr: String) {
        try {
            val j = JSONObject(jsonStr)
            val blips = mutableListOf<RadarBlip>()
            val blipsArr = j.optJSONArray("radarBlips")
            if (blipsArr != null) {
                for (i in 0 until blipsArr.length()) {
                    val b = blipsArr.optJSONObject(i) ?: continue
                    blips.add(
                        RadarBlip(
                            x = b.optDouble("x", 0.0).toFloat(),
                            z = b.optDouble("z", 0.0).toFloat(),
                            firing = b.optBoolean("firing", false)
                        )
                    )
                }
            }
            val nearLoot = mutableListOf<NearbyLootItem>()
            val lootArr = j.optJSONArray("nearbyLoot")
            if (lootArr != null) {
                for (i in 0 until lootArr.length()) {
                    val l = lootArr.optJSONObject(i) ?: continue
                    nearLoot.add(
                        NearbyLootItem(
                            id = l.optString("id", ""),
                            kind = l.optString("kind", "MED"),
                            name = l.optString("name", "Suprimento"),
                            weaponId = l.optString("weaponId", ""),
                            dist = l.optDouble("dist", 0.0).toFloat()
                        )
                    )
                }
            }
            val slotAmmoMap = mutableMapOf<String, Int>()
            val slotObj = j.optJSONObject("slotAmmo")
            if (slotObj != null) {
                val keys = slotObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    slotAmmoMap[k] = slotObj.optInt(k, 0)
                }
            }
            val carPoints = mutableListOf<MapPoint>()
            val carsArr = j.optJSONArray("carSpots")
            if (carsArr != null) {
                for (i in 0 until carsArr.length()) {
                    val c = carsArr.optJSONObject(i) ?: continue
                    carPoints.add(
                        MapPoint(
                            x = c.optDouble("x", 0.0).toFloat(),
                            z = c.optDouble("z", 0.0).toFloat()
                        )
                    )
                }
            }
            val killEntries = mutableListOf<KillFeedEntry>()
            val kfArr = j.optJSONArray("killFeedItems")
            if (kfArr != null) {
                for (i in 0 until kfArr.length()) {
                    val item = kfArr.optJSONObject(i) ?: continue
                    killEntries.add(
                        KillFeedEntry(
                            killer = item.optString("killer", ""),
                            victim = item.optString("victim", ""),
                            weaponId = item.optString("weaponId", ""),
                            headshot = item.optBoolean("headshot", false),
                            isLocalKill = item.optBoolean("isLocalKill", false),
                            systemText = item.optString("systemText", "")
                        )
                    )
                }
            }
            onHudUpdate(
                HudState(
                    hp = j.optInt("hp", 100),
                    shield = j.optInt("shield", 0),
                    ammo = j.optInt("ammo", 0),
                    magSize = j.optInt("magSize", 0),
                    reserveAmmo = j.optInt("reserveAmmo", 0),
                    reloading = j.optBoolean("reloading", false),
                    phase = j.optString("phase", "PLANE"),
                    dropStage = j.optString("dropStage", "PARACHUTE"),
                    altitudeM = j.optInt("altitudeM", 0),
                    zoneDistance = j.optInt("zoneDistance", 0),
                    zoneRadius = j.optInt("zoneRadius", 245),
                    zonePhase = j.optInt("zonePhase", 1),
                    zoneTimerSec = j.optInt("zoneTimerSec", 45),
                    zoneShrinking = j.optBoolean("zoneShrinking", false),
                    inZone = j.optBoolean("inZone", true),
                    kills = j.optInt("kills", 0),
                    hits = j.optInt("hits", 0),
                    aliveTargets = j.optInt("aliveTargets", 0),
                    matchTimerSec = j.optInt("matchTimerSec", 0),
                    muted = j.optBoolean("muted", false),
                    aiming = j.optBoolean("aiming", false),
                    firing = j.optBoolean("firing", false),
                    recoilSpread = j.optDouble("recoilSpread", 0.0).toFloat(),
                    crouching = j.optBoolean("crouching", false),
                    proning = j.optBoolean("proning", false),
                    sprintLocked = j.optBoolean("sprintLocked", false),
                    selectedWeaponId = j.optString("selectedWeaponId", "melee_fists"),
                    primaryWeaponId = j.optString("primaryWeaponId", ""),
                    secondaryWeaponId = j.optString("secondaryWeaponId", ""),
                    pistolWeaponId = j.optString("pistolWeaponId", ""),
                    armorLevel = j.optInt("armorLevel", 0),
                    helmetLevel = j.optInt("helmetLevel", 0),
                    slotAmmo = slotAmmoMap,
                    nearbyLoot = nearLoot,
                    playerX = j.optDouble("playerX", 0.0).toFloat(),
                    playerZ = j.optDouble("playerZ", 0.0).toFloat(),
                    playerYaw = j.optDouble("playerYaw", 0.0).toFloat(),
                    zoneCenterX = j.optDouble("zoneCenterX", 0.0).toFloat(),
                    zoneCenterZ = j.optDouble("zoneCenterZ", 0.0).toFloat(),
                    radarBlips = blips,
                    carSpots = carPoints,
                    killFeedText = j.optString("killFeedText", ""),
                    killFeedCrit = j.optBoolean("killFeedCrit", false),
                    killFeedItems = killEntries,
                    grenades = j.optInt("grenades", 3),
                    glooWalls = j.optInt("glooWalls", 4),
                    medkits = j.optInt("medkits", 2),
                    healing = j.optBoolean("healing", false),
                    healProgress = j.optDouble("healProgress", 0.0).toFloat(),
                    streakCount = j.optInt("streakCount", 0),
                    streakBanner = j.optString("streakBanner", ""),
                    streakSeq = j.optInt("streakSeq", 0),
                    elimVictimName = j.optString("elimVictimName", ""),
                    elimHeadshot = j.optBoolean("elimHeadshot", false),
                    elimWeaponId = j.optString("elimWeaponId", ""),
                    elimSeq = j.optInt("elimSeq", 0),
                    hitSeq = j.optInt("hitSeq", 0),
                    hitHeadshot = j.optBoolean("hitHeadshot", false),
                    hitCrit = j.optBoolean("hitCrit", false),
                    damageDirDeg = j.optDouble("damageDirDeg", -1.0).toFloat(),
                    airdropActive = j.optBoolean("airdropActive", false),
                    airdropX = j.optDouble("airdropX", 0.0).toFloat(),
                    airdropZ = j.optDouble("airdropZ", 0.0).toFloat(),
                    regionName = j.optString("regionName", "ILHA SOLARIS"),
                    planeAngleDeg = j.optInt("planeAngleDeg", 25),
                    planeProgress = j.optDouble("planeProgress", 0.0).toFloat().coerceIn(0f, 1f),
                    matchEnded = j.optBoolean("matchEnded", false),
                    victory = j.optBoolean("victory", false)
                )
            )
        } catch (_: Exception) {}
    }

    @JavascriptInterface
    fun onLocalTransform(
        phase: String,
        x: Double,
        y: Double,
        z: Double,
        yaw: Double,
        hp: Int,
        ammo: Int,
        kills: Int,
        fired: Boolean
    ) {
        onLocalTransform(phase, x, y, z, yaw, hp, ammo, kills, fired)
    }

    @JavascriptInterface
    fun onRemoteHit(targetUid: String, damage: Int) {
        onRemoteHit(targetUid, damage)
    }

    @JavascriptInterface
    fun onMatchEnded(won: Boolean, kills: Int) {
        onMatchEnded(won, kills)
    }

    @JavascriptInterface
    fun onThumbnailReady(key: String, dataUrl: String) {
        ShopThumbCache.putDataUrl(key, dataUrl)
    }

    @JavascriptInterface
    fun onEngineReady() {
        onEngineReady.invoke()
    }
}

private fun mimeTypeForPath(path: String): String = when {
    path.endsWith(".html") -> "text/html"
    path.endsWith(".js") || path.endsWith(".mjs") -> "application/javascript"
    path.endsWith(".css") -> "text/css"
    path.endsWith(".json") -> "application/json"
    path.endsWith(".glb") -> "model/gltf-binary"
    path.endsWith(".gltf") -> "model/gltf+json"
    path.endsWith(".png") -> "image/png"
    path.endsWith(".jpg") || path.endsWith(".jpeg") -> "image/jpeg"
    path.endsWith(".svg") -> "image/svg+xml"
    else -> "application/octet-stream"
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ThreeGameWebView(
    controller: GameEngineController,
    onHudUpdate: (HudState) -> Unit,
    onLocalTransform: (String, Double, Double, Double, Double, Int, Int, Int, Boolean) -> Unit,
    onRemoteHit: (String, Int) -> Unit,
    onMatchEnded: (Boolean, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var rendererCrashed by remember { mutableStateOf(false) }
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var reloadKey by remember { mutableIntStateOf(0) }
    var webReady by remember(reloadKey) { mutableStateOf(false) }
    val currentOnHudUpdate by rememberUpdatedState(onHudUpdate)
    val currentOnLocalTransform by rememberUpdatedState(onLocalTransform)
    val currentOnRemoteHit by rememberUpdatedState(onRemoteHit)
    val currentOnMatchEnded by rememberUpdatedState(onMatchEnded)
    val bridge = remember {
        JsBridge(
            onHudUpdate = { currentOnHudUpdate(it) },
            onLocalTransform = { p, x, y, z, yaw, hp, ammo, kills, fired ->
                currentOnLocalTransform(p, x, y, z, yaw, hp, ammo, kills, fired)
            },
            onRemoteHit = { uid, dmg -> currentOnRemoteHit(uid, dmg) },
            onMatchEnded = { won, kills -> currentOnMatchEnded(won, kills) },
            onEngineReady = {
                webViewInstance?.post { webReady = true }
            }
        )
    }

    DisposableEffect(controller, reloadKey) {
        onDispose {
            controller.detach()
            webViewInstance?.let { wv ->
                try {
                    wv.stopLoading()
                    wv.removeJavascriptInterface("AndroidBridge")
                    wv.loadUrl("about:blank")
                    wv.clearHistory()
                    wv.destroy()
                } catch (_: Exception) {
                }
            }
            webViewInstance = null
        }
    }

    if (rendererCrashed) {
        Box(
            modifier = modifier.background(ObsidianDeep),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = GlassPanel,
                border = BorderStroke(1.dp, AmberGold)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Renderizador 3D reiniciado",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "O motor gráfico reiniciou para liberar memória.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            rendererCrashed = false
                            reloadKey++
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianDeep),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("RECARREGAR 3D", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        return
    }

    key(reloadKey) {
        Box(modifier = modifier) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->
                    WebView(context).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setLayerType(View.LAYER_TYPE_HARDWARE, null)
                        setBackgroundColor(android.graphics.Color.parseColor("#12152A"))
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            allowFileAccess = false
                            allowContentAccess = false
                            mediaPlaybackRequiresUserGesture = false
                            cacheMode = WebSettings.LOAD_DEFAULT
                            useWideViewPort = true
                            loadWithOverviewMode = true
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onConsoleMessage(consoleMessage: android.webkit.ConsoleMessage?): Boolean {
                                if (consoleMessage?.messageLevel() == android.webkit.ConsoleMessage.MessageLevel.ERROR) {
                                    android.util.Log.e(
                                        "LBR_WebView",
                                        "${consoleMessage.message()} (${consoleMessage.sourceId()}:${consoleMessage.lineNumber()})"
                                    )
                                }
                                return super.onConsoleMessage(consoleMessage)
                            }
                        }
                        webViewClient = object : WebViewClient() {
                            override fun shouldInterceptRequest(
                                view: WebView,
                                request: WebResourceRequest
                            ): WebResourceResponse? {
                                val url = request.url
                                if (url.host == "appassets.androidplatform.net") {
                                    val relPath = (url.path ?: "").removePrefix("/").removePrefix("assets/")
                                    if (relPath.isNotEmpty() && !relPath.contains("..")) {
                                        return try {
                                            val stream = context.assets.open(relPath)
                                            val isStaticBinary = relPath.endsWith(".glb") || relPath.endsWith(".gltf") ||
                                                relPath.endsWith(".fbx") ||
                                                relPath.endsWith(".jpg") || relPath.endsWith(".jpeg") ||
                                                relPath.endsWith(".png") || relPath.endsWith(".webp") ||
                                                relPath.endsWith(".bin")
                                            val headers = mapOf(
                                                "Access-Control-Allow-Origin" to "https://appassets.androidplatform.net",
                                                "Cache-Control" to if (isStaticBinary) "public, max-age=3600" else "no-store"
                                            )
                                            val isText = relPath.endsWith(".html") || relPath.endsWith(".js") || relPath.endsWith(".mjs") || relPath.endsWith(".css") || relPath.endsWith(".json") || relPath.endsWith(".svg")
                                            WebResourceResponse(
                                                mimeTypeForPath(relPath),
                                                if (isText) "UTF-8" else null,
                                                200,
                                                "OK",
                                                headers,
                                                stream
                                            )
                                        } catch (_: Exception) {
                                            WebResourceResponse(
                                                "text/plain",
                                                "UTF-8",
                                                404,
                                                "Not Found",
                                                emptyMap(),
                                                ByteArrayInputStream("Asset not found".toByteArray())
                                            )
                                        }
                                    }
                                }
                                return super.shouldInterceptRequest(view, request)
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                controller.markReady()
                                // Safe fallback in case WebGL software renderer delays first frame callback
                                view?.postDelayed({ webReady = true }, 2600L)
                            }

                            override fun onRenderProcessGone(
                                view: WebView?,
                                detail: RenderProcessGoneDetail?
                            ): Boolean {
                                controller.detach()
                                if (webViewInstance === view) {
                                    webViewInstance = null
                                }
                                try {
                                    view?.destroy()
                                } catch (_: Exception) {
                                }
                                rendererCrashed = true
                                return true
                            }
                        }
                        addJavascriptInterface(bridge, "AndroidBridge")
                        webViewInstance = this
                        controller.attach(this)
                        loadUrl("https://appassets.androidplatform.net/assets/index.html")
                    }
                }
            )
            // Seamless lobby-art backdrop while the 3D scene warms up (prevents black screen flash or image jump!)
            AnimatedVisibility(
                visible = !webReady,
                exit = fadeOut(animationSpec = tween(durationMillis = 450))
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize().clipToBounds()) {
                    val isPortrait = maxHeight > maxWidth
                    Image(
                        painter = painterResource(id = R.drawable.img_lobby_bg),
                        contentDescription = "Carregando cenário 3D",
                        contentScale = ContentScale.Crop,
                        alignment = if (isPortrait) BiasAlignment(0.0f, 0.08f) else Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
