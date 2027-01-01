package com.music.ochord.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.ochord.data.settings.AppSettings
import com.music.ochord.playback.audio.*
import com.music.ochord.playback.audio.bitperfect.BitPerfectOutput
import com.music.ochord.ui.components.IosSwitch
import com.music.ochord.ui.components.SUPPORTED_LANGUAGES
import com.music.ochord.ui.components.panelGlass
import com.music.ochord.ui.components.ochordButtonFace
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable private fun GlassOptions(title: String, close: () -> Unit, secure: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    Dialog(onDismissRequest=close,properties=DialogProperties(usePlatformDefaultWidth=false,
        securePolicy=if (secure) androidx.compose.ui.window.SecureFlagPolicy.SecureOn else androidx.compose.ui.window.SecureFlagPolicy.Inherit)) {
        Column(Modifier.padding(12.dp).widthIn(max=510.dp).fillMaxWidth().fillMaxHeight(.92f)
            .then(panelGlass(RoundedCornerShape(30.dp),MaterialTheme.colorScheme.background))
            .padding(horizontal=20.dp,vertical=14.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Text(title,Modifier.weight(1f),style=MaterialTheme.typography.titleLarge,color=MaterialTheme.colorScheme.onSurface)
                GlassAction("Close",close)
            }
            HorizontalDivider(Modifier.padding(vertical=10.dp),color=MaterialTheme.colorScheme.outline.copy(alpha=.25f))
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(bottom=12.dp),
                verticalArrangement=Arrangement.spacedBy(12.dp),content=content)
        }
    }
}

@Composable private fun GlassAction(label:String, action:()->Unit) {
    val colors=MaterialTheme.colorScheme
    Text(label,Modifier.clip(CircleShape).ochordButtonFace(colors.surfaceVariant,colors.onSurface,CircleShape)
        .clickable(onClick=action).padding(horizontal=16.dp,vertical=12.dp),
        style=MaterialTheme.typography.labelLarge,color=colors.primary)
}

@Composable private fun OptionSwitch(label:String, checked:Boolean, change:(Boolean)->Unit) {
    SettingsGroup(topSpacing = 0.dp) {
        SettingsRow(title = label, trailing = { IosSwitch(checked, change) })
    }
}

@Composable private fun Note(text:String) {
    Text(text,style=MaterialTheme.typography.bodyMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable private fun <T> Picker(title:String, value:T, choices:List<T>, label:(T)->String, change:(T)->Unit) {
    var open by remember { mutableStateOf(false) }
    SettingsGroup(topSpacing = 0.dp) {
        SettingsRow(title = title, value = label(value), onClick = { open = true })
    }
    if (open) GlassOptions(title, { open = false }) {
        ChoiceGroup(choices, value, { label(it) }, footer = null) {
            open = false
            change(it)
        }
    }
}

@Composable private fun Level(name:String,value:Int,range:ClosedFloatingPointRange<Float> = 0f..100f,
                              unit:String="%",change:(Int)->Unit) {
    SettingsGroup(topSpacing = 0.dp) {
        SliderRow(com.music.ochord.ui.icons.OchordIcons.Infinity, name, value.toString()+unit,
            value.toFloat(), { change(it.roundToInt()) }, range, 0)
    }
}

@Composable internal fun OrbitPanel(close:()->Unit) {
    val config by OrbitAudio.settings.collectAsStateWithLifecycle()
    val exclusive by BitPerfectOutput.ready.collectAsStateWithLifecycle()
    val headphones by OrbitAudio.headphones.collectAsStateWithLifecycle()
    val stereo by OrbitAudio.stereo.collectAsStateWithLifecycle()
    fun adjust(next: OrbitSettings) = OrbitAudio.save(next.copy(preset=OrbitPreset.CUSTOM))
    GlassOptions("8D Audio",close) {
        OptionSwitch("Enable 8D Audio",config.enabled) { OrbitAudio.save(config.copy(enabled=it)) }
        Note(when {
            exclusive -> "Bypassed during bit-perfect playback."
            config.headphonesOnly && !headphones -> "Connect headphones to hear the effect."
            !stereo -> "Available during stereo playback."
            config.enabled -> "Active on stereo playback."
            else -> "Use headphones for the clearest sense of motion."
        })
        Picker("Preset",config.preset,OrbitPreset.entries,{it.label}) { OrbitAudio.save(config.select(it)) }
        Picker("Rotation speed",config.speed,OrbitSpeed.entries,{it.label}) { adjust(config.copy(speed=it)) }
        if(config.speed==OrbitSpeed.CUSTOM)
            Level("One rotation",config.seconds.toInt(),3f..60f," s") { adjust(config.copy(seconds=it.toFloat())) }
        Picker("Direction",config.direction,OrbitDirection.entries,{it.label}) { adjust(config.copy(direction=it)) }
        Level("Spatial intensity",config.intensity) { adjust(config.copy(intensity=it)) }
        Picker("Surround distance",config.distance,OrbitDistance.entries,{it.label}) { adjust(config.copy(distance=it)) }
        Level("Reverb",config.reverb) { adjust(config.copy(reverb=it)) }
        OptionSwitch("Headphones only",config.headphonesOnly) { OrbitAudio.save(config.copy(headphonesOnly=it)) }
        Note("Wired, USB and Bluetooth headphones are supported. Android may report a Bluetooth speaker as a headset.")
    }
}

@Composable internal fun IntelligencePanel(close:()->Unit) {
    val scope=rememberCoroutineScope()
    var o by remember { mutableStateOf(Intelligence.settings.value) }
    var language by remember { mutableStateOf(AppSettings.lyricsTranslationLanguage.value) }
    var secret by remember(o.provider,o.custom) { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var stored by remember(o.provider,o.custom) { mutableStateOf(Intelligence.hasKey(o)) }
    fun runAction(block:suspend ()->String) {
        if(busy) return
        busy=true
        message=""
        scope.launch {
            try { message=block() }
            catch(e:kotlinx.coroutines.CancellationException) { throw e }
            catch(_:Exception) { message="Could not complete this action. Check the key, model, endpoint and network." }
            finally { busy=false }
        }
    }
    GlassOptions("OCHORD Intelligence",close,secure=true) {
        Picker("Lyrics engine",o.enabled,listOf(false,true),{if(it) "AI Enhanced" else "Standard"}) {
            o=o.copy(enabled=it); message=""
        }
        if(!o.enabled) Note("Standard uses OCHORD’s existing translation and pronunciation tools.")
        else {
            Note("AI Enhanced sends lyrics to your chosen provider. API usage can cost money, including connection checks. A chat subscription does not cover API charges.")
            Picker("AI provider",o.provider,AiProvider.entries,{it.label}) {
                o=o.copy(provider=it,model=it.models.firstOrNull().orEmpty()); message=""
            }
            if(o.provider==AiProvider.CUSTOM) {
                Note("Use a trusted HTTPS chat completions URL. Your key and lyrics go directly to that endpoint. No query parameters.")
                OutlinedTextField(o.custom,{o=o.copy(custom=it.trim())},Modifier.fillMaxWidth(),singleLine=true,label={Text("Full endpoint URL")})
            }
            OutlinedTextField(secret,{secret=it},Modifier.fillMaxWidth(),singleLine=true,
                visualTransformation=PasswordVisualTransformation(),
                label={Text(if(stored) "Saved key · enter to replace" else "API key")})
            if(o.provider.models.isNotEmpty())
                Picker("Model",o.model,o.provider.models,{it}) { o=o.copy(model=it) }
            OutlinedTextField(o.model,{o=o.copy(model=it.trim())},Modifier.fillMaxWidth(),singleLine=true,label={Text("Model ID")})
            GlassAction("Verify connection") {
                val options=o
                val input=secret
                runAction { Intelligence.verify(options,input); "Connection verified · "+options.provider.label+" · "+options.model }
            }
            if(stored) GlassAction("Remove API key") {
                val options=o
                runAction {
                    Intelligence.remove(options)
                    if(options==o) { stored=false; secret="" }
                    "Key removed"
                }
            }
            Picker("Translation style",o.style,Intelligence.styles,{it}) { o=o.copy(style=it) }
            OptionSwitch("AI pronunciation",o.pronunciation) { o=o.copy(pronunciation=it) }
            OptionSwitch("Ask before sending lyrics",o.ask) { o=o.copy(ask=it) }
            if(!o.ask) Note("Uncached lyrics can be sent automatically when Translate or AI pronunciation is on.")
            OptionSwitch("Save translations offline",o.offline) { o=o.copy(offline=it) }
        }
        val languages = listOf("" to "App language") + SUPPORTED_LANGUAGES.map { it.tag to stringResource(it.nameRes) }
        Picker("Language",language,languages.map { it.first },{tag->languages.firstOrNull { it.first==tag }?.second ?: tag}) { language=it }
        GlassAction("Clear AI translation cache") { runAction { Intelligence.clear(); "Cache cleared" } }
        if(busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if(message.isNotBlank()) Note(message)
        Button(modifier=Modifier.fillMaxWidth(),enabled=!busy,onClick={
            val options=o
            val input=secret
            val target=language
            runAction {
                Intelligence.save(options,input)
                AppSettings.setLyricsTranslationLanguage(target)
                close()
                ""
            }
        }) { Text("Save settings") }
    }
}
