package com.numberhot.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.appopen.AppOpenAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import java.security.MessageDigest
import java.time.LocalDate

private val Forest = Color(0xFF123D2B)
private val Green = Color(0xFF35C96B)
private val Gold = Color(0xFFD7B65D)
private val Paper = Color(0xFFF4F8F3)
private enum class AppLang { HT, EN, ES, FR }
private fun tr(lang: AppLang, key: String): String {
    val data = mapOf(
        "choose" to listOf("Chwazi lang ou","Choose your language","Elige tu idioma","Choisissez votre langue"),
        "register" to listOf("Enskripsyon","Registration","Registro","Inscription"),
        "first" to listOf("Non","First name","Nombre","Prénom"),
        "last" to listOf("Siyati","Surname","Apellido","Nom"),
        "date" to listOf("Dat enskripsyon","Registration date","Fecha de registro","Date d’inscription"),
        "save" to listOf("Anrejistre","Register","Guardar","Enregistrer"),
        "today" to listOf("Boul jodi a","Today's balls","Bolas de hoy","Boules du jour"),
        "tap" to listOf("Peze anprent lan pou dekouvri 3 boul yo","Tap fingerprint to reveal 3 balls","Toca la huella para descubrir 3 bolas","Touchez l’empreinte pour révéler 3 boules"),
        "vip" to listOf("BOL VIP","VIP BALLS","BOLAS VIP","BOULES VIP"),
        "reveal" to listOf("Dekouvri 2 boul VIP","Reveal 2 VIP balls","Descubrir 2 bolas VIP","Révéler 2 boules VIP"),
        "settings" to listOf("Paramèt","Settings","Ajustes","Paramètres"),
        "change" to listOf("Chanje lang","Change language","Cambiar idioma","Changer la langue"),
        "disclaimer" to listOf("Sijesyon chak jou sèlman. Pa gen garanti sou rezilta tiraj.","Daily suggestions only. No lottery result is guaranteed.","Solo sugerencias diarias. No se garantizan resultados.","Suggestions quotidiennes uniquement. Aucun résultat n’est garanti."),
        "privacy" to listOf("Chwa konfidansyalite","Privacy choices","Opciones de privacidad","Options de confidentialité")
    )
    return data[key]?.get(lang.ordinal) ?: key
}
private fun dailyNumberSet(date: String): List<Int> {
    val bytes = MessageDigest.getInstance("SHA-256").digest((date + "|numberhot-daily-v1").toByteArray())
    val pool = (0..99).toMutableList()
    val result = mutableListOf<Int>()
    var i = 0
    while (result.size < 5) {
        val b = bytes[i % bytes.size].toInt() and 255
        val index = (b * 31 + i * 17) % pool.size
        result.add(pool.removeAt(index)); i++
    }
    return result
}

class MainActivity : ComponentActivity() {
    private var regularInterstitial: InterstitialAd? = null
    private var vipInterstitial: InterstitialAd? = null
    private var appOpenAd: AppOpenAd? = null
    private var appOpenAdLoadedAt = 0L
    private var loadingAppOpenAd = false
    private var showingAppOpenAd = false
    private var resetBallsOnForeground: (() -> Unit)? = null
    private val regularInterstitialId = BuildConfig.ADMOB_REGULAR_INTERSTITIAL_ID
    private val vipInterstitialId = BuildConfig.ADMOB_VIP_INTERSTITIAL_ID
    private val appOpenAdId = BuildConfig.ADMOB_APP_OPEN_AD_ID
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestAdConsent()
        setContent { NumberHotApp(::showRegularAd, ::showVipAd, ::showPrivacyOptions) { reset -> resetBallsOnForeground = reset } }
    }
    override fun onStart() {
        super.onStart()
        resetBallsOnForeground?.invoke()
        val prefs = getSharedPreferences("numberhot", 0)
        val hasOpenedBefore = prefs.getBoolean("has_opened_before", false)
        if (hasOpenedBefore) showAppOpenAdIfAvailable()
        else prefs.edit().putBoolean("has_opened_before", true).apply()
    }
    private var adsInitialized = false
    private fun requestAdConsent() {
        val consentInfo = UserMessagingPlatform.getConsentInformation(this)
        val params = ConsentRequestParameters.Builder().build()
        consentInfo.requestConsentInfoUpdate(
            this,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(this) {
                    initializeAdsIfAllowed(consentInfo.canRequestAds())
                }
            },
            {
                initializeAdsIfAllowed(consentInfo.canRequestAds())
            }
        )
    }
    private fun initializeAdsIfAllowed(allowed: Boolean) {
        if (!allowed || adsInitialized) return
        adsInitialized = true
        MobileAds.initialize(this) {
            loadRegularInterstitial()
            loadVipInterstitial()
            loadAppOpenAd()
        }
    }
    private fun showPrivacyOptions() {
        val consentInfo = UserMessagingPlatform.getConsentInformation(this)
        if (consentInfo.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED) {
            UserMessagingPlatform.showPrivacyOptionsForm(this) {
                initializeAdsIfAllowed(consentInfo.canRequestAds())
            }
        }
    }
    private fun loadRegularInterstitial() {
        InterstitialAd.load(this, regularInterstitialId, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(ad: InterstitialAd) { regularInterstitial = ad }
            override fun onAdFailedToLoad(error: LoadAdError) { regularInterstitial = null }
        })
    }
    private fun loadVipInterstitial() {
        InterstitialAd.load(this, vipInterstitialId, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(ad: InterstitialAd) { vipInterstitial = ad }
            override fun onAdFailedToLoad(error: LoadAdError) { vipInterstitial = null }
        })
    }
    private fun showRegularAd(done: () -> Unit) {
        val ad = regularInterstitial
        if (ad == null) { done(); loadRegularInterstitial(); return }
        regularInterstitial = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { done(); loadRegularInterstitial() }
            override fun onAdFailedToShowFullScreenContent(error: AdError) { done(); loadRegularInterstitial() }
        }
        ad.show(this)
    }
    private fun showVipAd(done: () -> Unit) {
        val ad = vipInterstitial
        if (ad == null) { done(); loadVipInterstitial(); return }
        vipInterstitial = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdFailedToShowFullScreenContent(error: AdError) { done(); loadVipInterstitial() }
            override fun onAdDismissedFullScreenContent() { done(); loadVipInterstitial() }
        }
        ad.show(this)
    }
    private fun loadAppOpenAd() {
        if (loadingAppOpenAd || appOpenAd != null) return
        loadingAppOpenAd = true
        AppOpenAd.load(this, appOpenAdId, AdRequest.Builder().build(), object : AppOpenAdLoadCallback() {
            override fun onAdLoaded(ad: AppOpenAd) {
                appOpenAd = ad
                appOpenAdLoadedAt = System.currentTimeMillis()
                loadingAppOpenAd = false
            }
            override fun onAdFailedToLoad(error: LoadAdError) {
                appOpenAd = null
                loadingAppOpenAd = false
            }
        })
    }
    private fun showAppOpenAdIfAvailable() {
        if (showingAppOpenAd) return
        val ad = appOpenAd
        val fresh = System.currentTimeMillis() - appOpenAdLoadedAt < 4 * 60 * 60 * 1000L
        if (ad == null || !fresh) {
            appOpenAd = null
            loadAppOpenAd()
            return
        }
        showingAppOpenAd = true
        appOpenAd = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                showingAppOpenAd = false
                loadAppOpenAd()
            }
            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                showingAppOpenAd = false
                loadAppOpenAd()
            }
        }
        ad.show(this)
    }
}

@Composable
private fun NumberHotApp(showRegularAd: (() -> Unit) -> Unit, showVipAd: (() -> Unit) -> Unit, showPrivacyOptions: () -> Unit, registerReset: ((() -> Unit) -> Unit)) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("numberhot", 0) }
    var lang by remember { mutableStateOf(runCatching { AppLang.valueOf(prefs.getString("lang", "") ?: "") }.getOrNull()) }
    var first by remember { mutableStateOf(prefs.getString("first", "") ?: "") }
    var last by remember { mutableStateOf(prefs.getString("last", "") ?: "") }
    var registered by remember { mutableStateOf(prefs.getBoolean("registered", false)) }
    var settings by remember { mutableStateOf(false) }
    val date = LocalDate.now().toString()
    var regularShown by remember(date) { mutableStateOf(false) }
    var vipShown by remember(date) { mutableStateOf(false) }
    SideEffect { registerReset { regularShown = false; vipShown = false } }
    val daily = remember(date) { dailyNumberSet(date) }
    val regular = daily.take(3)
    val vip = daily.drop(3)
    val current = lang ?: AppLang.ES
    MaterialTheme(colorScheme = lightColorScheme(primary = Forest, secondary = Green, background = Paper)) {
        Surface(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing), color = Paper) {
            when {
                lang == null -> LanguageScreen { selected -> lang = selected; prefs.edit().putString("lang", selected.name).apply() }
                !registered -> RegistrationScreen(current, first, last, { first = it }, { last = it }) {
                    prefs.edit().putString("first", first.trim()).putString("last", last.trim()).putString("registered_date", LocalDate.now().toString()).putBoolean("registered", true).apply()
                    registered = true
                }
                settings -> SettingsScreen(current, { settings = false }, { selected -> lang = selected; prefs.edit().putString("lang", selected.name).apply(); settings = false }, showPrivacyOptions)
                else -> HomeScreen(current, regular, vip, regularShown, vipShown, { settings = true }, { if (!regularShown) showRegularAd { regularShown = true } }, { if (!vipShown) showVipAd { vipShown = true } })
            }
        }
    }
}
@Composable
private fun LanguageScreen(onChoose: (AppLang) -> Unit) {
    Column(Modifier.fillMaxSize().background(Forest).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("NUMBER HOT", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
        Text("CHOOSE YOUR LANGUAGE", color = Color.White)
        Spacer(Modifier.height(24.dp))
        listOf(AppLang.HT to "🇭🇹  Kreyòl", AppLang.EN to "🇺🇸  English", AppLang.ES to "🇪🇸  Español", AppLang.FR to "🇫🇷  Français").forEach { item ->
            Button(onClick = { onChoose(item.first) }, modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Forest)) { Text(item.second, fontSize = 18.sp) }
        }
    }
}
@Composable
private fun RegistrationScreen(lang: AppLang, first: String, last: String, onFirst: (String) -> Unit, onLast: (String) -> Unit, save: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("NUMBER HOT", color = Forest, fontSize = 30.sp, fontWeight = FontWeight.Black)
        Text(tr(lang, "register"), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(first, onFirst, label = { Text(tr(lang, "first")) }, singleLine = true, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(last, onLast, label = { Text(tr(lang, "last")) }, singleLine = true, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        Text(tr(lang, "date") + ": " + LocalDate.now().toString(), color = Forest)
        Spacer(Modifier.height(18.dp))
        Button(onClick = save, enabled = first.isNotBlank() && last.isNotBlank(), modifier = Modifier.fillMaxWidth().height(52.dp)) { Text(tr(lang, "save")) }
    }
}
@Composable
private fun HomeScreen(lang: AppLang, regular: List<Int>, vip: List<Int>, regularShown: Boolean, vipShown: Boolean, settings: () -> Unit, revealRegular: () -> Unit, revealVip: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column { Text("NUMBER HOT", color = Forest, fontSize = 25.sp, fontWeight = FontWeight.Black); Text(tr(lang, "today"), color = Color.Gray) }
            IconButton(onClick = settings) { Icon(Icons.Default.Settings, tr(lang, "settings"), tint = Forest) }
        }
        Spacer(Modifier.height(22.dp))
        Box(Modifier.size(140.dp).background(Green, CircleShape).clickable { if (!regularShown) revealRegular() }, contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Fingerprint, null, tint = Color.White, modifier = Modifier.size(92.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(tr(lang, "tap"), color = Forest, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) { regular.forEach { Ball(it, regularShown, false, Modifier.weight(1f)) } }
        Spacer(Modifier.height(26.dp))
        Button(onClick = revealVip, modifier = Modifier.fillMaxWidth().height(54.dp), colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Forest), shape = RoundedCornerShape(16.dp)) { Text("★  " + tr(lang, "vip"), fontWeight = FontWeight.Black, fontSize = 18.sp) }
        Text(tr(lang, "reveal"), color = Color.Gray, modifier = Modifier.padding(top = 7.dp))
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(18.dp)) { vip.forEach { Ball(it, vipShown, true, Modifier.weight(1f)) } }
        Spacer(Modifier.weight(1f))
        Text(tr(lang, "disclaimer"), color = Color.Gray, fontSize = 11.sp)
    }
}
@Composable
private fun Ball(number: Int, visible: Boolean, vip: Boolean, modifier: Modifier = Modifier) {
    Box(modifier.height(82.dp).background(if (vip) Color(0xFFF1E6C6) else Color.White, CircleShape), contentAlignment = Alignment.Center) {
        Text(if (visible) number.toString().padStart(2, '0') else "?", color = if (vip) Color(0xFF80611C) else Forest, fontSize = 25.sp, fontWeight = FontWeight.Black)
    }
}
@Composable
private fun SettingsScreen(lang: AppLang, back: () -> Unit, change: (AppLang) -> Unit, showPrivacyOptions: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text(tr(lang, "settings"), color = Forest, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        TextButton(onClick = back) { Text("←") }
        Text(tr(lang, "change"), color = Forest, fontWeight = FontWeight.SemiBold)
        AppLang.values().forEach { item ->
            TextButton(onClick = { change(item) }) { Text(when (item) { AppLang.HT -> "🇭🇹 Kreyòl"; AppLang.EN -> "🇺🇸 English"; AppLang.ES -> "🇪🇸 Español"; AppLang.FR -> "🇫🇷 Français" }) }
        }
        Spacer(Modifier.height(16.dp))
        TextButton(onClick = showPrivacyOptions) { Text(tr(lang, "privacy")) }
    }
}
