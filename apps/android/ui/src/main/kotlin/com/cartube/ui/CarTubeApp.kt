package com.cartube.ui

import android.os.Build
import android.webkit.CookieManager
import android.webkit.WebStorage
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.cartube.model.*
import com.cartube.player.*
import com.cartube.safety.*
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun CarTubeApp(activity: CarTubeActivity) {
    val store = activity.store
    var language by remember { mutableStateOf(store.setting("language","vi")) }
    var theme by remember { mutableStateOf(store.setting("theme","system")) }
    fun tr(vi: String, en: String) = if(language == "vi") vi else en
    var page by rememberSaveable { mutableStateOf("home") }
    var address by rememberSaveable { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var revision by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf<YouTubeLink?>(null) }
    var licensed by remember { mutableStateOf(false) }
    var youtubeView by remember { mutableStateOf<YouTubeView?>(null) }
    var browser by remember { mutableStateOf<SafeBrowserView?>(null) }
    var nativePlayer by remember { mutableStateOf<ExoPlayer?>(null) }
    var browserUrl by rememberSaveable { mutableStateOf("https://www.youtube.com") }
    val tabs = remember { mutableStateListOf(BrowserTab(UUID.randomUUID().toString(),browserUrl)) }
    var tabIndex by remember { mutableIntStateOf(0) }
    var canBack by remember { mutableStateOf(false) }
    var canForward by remember { mutableStateOf(false) }
    var clearConfirm by remember { mutableStateOf(false) }
    val isCar = activity.surface == Surface.AAOS
    val compactPlayer = page in setOf("player","licensed") && LocalConfiguration.current.screenHeightDp < 600
    val allowed = activity.foreground && activity.restriction == Restriction.Permitted
    fun stopAll() {
        youtubeView?.release(); youtubeView=null
        browser?.release(); browser=null
        nativePlayer?.release(); nativePlayer=null
        playing=null; licensed=false
        if(page=="player" || page=="browser" || page=="licensed") page="home"
    }
    SideEffect { activity.stopPlayback = { stopAll() } }
    fun open(value: String) {
        if(!activity.canPlay()) { message=tr("Chưa được nền tảng cho phép.","Platform permission is unavailable.");return }
        message=""
        val link = YouTubeUrls.parse(value)
        stopAll()
        if(link!=null) {
            playing=link;page="player";address=link.canonical
            // History is committed only after actual playback is reported.
        } else if(!isCar) {
            val url=SafeUrl.parse(value)?.toASCIIString()
            if(url==null) message=tr("Cần URL HTTPS hợp lệ.","Enter a valid HTTPS URL.")
            else { browserUrl=url;tabs[tabIndex]=tabs[tabIndex].copy(url=url);page="browser" }
        } else message=tr("AAOS chỉ nhận link YouTube; trình duyệt chưa được bật.","AAOS accepts YouTube links; browser is unavailable.")
    }
    LaunchedEffect(activity.incoming) { activity.incoming?.let { address=it; message=tr("Đã nhận liên kết. Chọn Mở để tiếp tục.","Link received. Select Open to continue.");activity.consumedIncoming() } }
    val dark = theme=="dark" || (theme=="system" && isSystemInDarkTheme())
    val colors = if(dark) darkColorScheme(primary=Color(0xFF63D5F3),background=Color(0xFF0B111B),surface=Color(0xFF142030)) else lightColorScheme(primary=Color(0xFF006781))
    MaterialTheme(colorScheme=colors) {
        Scaffold(topBar={ if(!compactPlayer) TopAppBar(title={ Text("CarTube") }, actions={ TextButton(onClick={stopAll();page="settings"}) {Text(tr("Cài đặt","Settings"))} }) },
            bottomBar={ if(!compactPlayer) NavigationBar {
                listOf("home" to tr("Trang chủ","Home"),"favorites" to tr("Yêu thích","Favorites"),"recent" to tr("Gần đây","Recent")).forEach { (id,title) ->
                    NavigationBarItem(selected=page==id,onClick={stopAll();page=id},icon={Text(when(id){"home"->"⌂";"favorites"->"☆";else->"↺"})},label={Text(title)})
                }
            } }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal=16.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
                if(compactPlayer) Row(Modifier.fillMaxWidth()) {
                    Text(if(page=="player") "YouTube" else tr("PoC — clip tự tạo, không phải YouTube","PoC — authored clip, not YouTube"),Modifier.weight(1f))
                    TextButton(onClick={stopAll()}) {Text(tr("Đóng trình phát","Close player"))}
                } else Text(if(isCar) "Android Automotive OS · ${activity.restriction}" else tr("Điện thoại · ${activity.restriction}","Phone · ${activity.restriction}"), style=MaterialTheme.typography.labelLarge)
                if(!allowed) {
                    Text(tr("Video và trình duyệt đang bị khóa bởi trạng thái nền tảng. Không tự phát lại khi kết nối trở lại.","Video and browsing are blocked by platform state. Playback never resumes automatically."))
                    TextButton(onClick={page="settings"}) { Text(tr("Chẩn đoán","Diagnostics")) }
                } else when(page) {
                    "home" -> {
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                        Text(tr("Nội dung của bạn.\nTrên thiết bị nguyên bản.","Your content.\nOn stock devices."),style=MaterialTheme.typography.headlineMedium)
                        Text(tr("Dán link YouTube hoặc URL HTTPS", "Paste a YouTube link or HTTPS URL"))
                        OutlinedTextField(address,{address=it},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("YouTube / URL")})
                        Button(onClick={open(address)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)) {Text(tr("Mở","Open"))}
                        if(!isCar) OutlinedButton(onClick={open("https://www.youtube.com")},modifier=Modifier.fillMaxWidth()) {Text(tr("Duyệt YouTube","Browse YouTube"))}
                        OutlinedButton(onClick={stopAll();message="";licensed=true;page="licensed"},modifier=Modifier.fillMaxWidth()) {Text(tr("PoC video tự tạo · 8 giây","Authored video PoC · 8 seconds"))}
                        Text(tr("Nội dung bạn lưu và xem gần đây sẽ xuất hiện trong thư viện.","Favorites and recent items appear as you use the app."),style=MaterialTheme.typography.bodyMedium)
                        }
                    }
                    "player" -> playing?.let { link ->
                        if(!compactPlayer) Text("YouTube",style=MaterialTheme.typography.titleLarge)
                        key(link.canonical) {
                            AndroidView(factory={ctx -> YouTubeView(ctx,link,language,{activity.canPlay()}) { type,value ->
                                if(type=="state" && value==1) { store.visit(link.canonical,link.videoId ?: "YouTube playlist");revision++ }
                                if(type=="error") message="YouTube: ${PlaybackErrors.name(value ?: -1)} ($value)"
                                else if(type in setOf("networkError","tlsError","autoplayBlocked","unsupportedWebView")) message=type
                            }.also {youtubeView=it} },modifier=Modifier.fillMaxWidth().weight(1f).heightIn(min=200.dp))
                            DisposableEffect(link.canonical) { onDispose { youtubeView?.release();youtubeView=null } }
                        }
                        if(!compactPlayer) Button(onClick={store.saveBookmark(link.canonical,link.videoId ?: "YouTube playlist");revision++;message=tr("Đã lưu","Saved")}) {Text(tr("Lưu yêu thích","Add favorite"))}
                        if(!isCar && !compactPlayer) TextButton(onClick={val url=link.canonical;stopAll();browserUrl=url;page="browser"}) {Text(tr("Mở trang YouTube trên điện thoại","Open YouTube page on phone"))}
                    }
                    "licensed" -> if(licensed) {
                        if(!compactPlayer) Text(tr("PoC — clip tự tạo, không phải YouTube","PoC — authored clip, not YouTube"))
                        AndroidView(factory={ctx ->
                            val player=ExoPlayer.Builder(ctx).build().also { p ->
                                nativePlayer=p
                                p.addListener(object:Player.Listener { override fun onPlayerError(error: androidx.media3.common.PlaybackException) {message=error.errorCodeName} })
                                p.setMediaItem(MediaItem.fromUri("asset:///cartube-poc.mp4"));p.prepare();p.playWhenReady=false
                            }
                            PlayerView(ctx).apply {this.player=player}
                        },modifier=Modifier.fillMaxWidth().weight(1f))
                        DisposableEffect(Unit) {onDispose {nativePlayer?.release();nativePlayer=null}}
                        if(!compactPlayer) Text(tr("Dùng nút phát của player. Mất quyền/lifecycle sẽ hủy phiên.","Use the player control. Permission or lifecycle loss destroys this session."))
                    }
                    "browser" -> if(!isCar) {
                        OutlinedTextField(browserUrl,{browserUrl=it},singleLine=true,modifier=Modifier.fillMaxWidth(),label={Text("HTTPS URL")})
                        Row(horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                            TextButton(onClick={browser?.navigate(browserUrl)}) {Text(tr("Đi","Go"))}
                            TextButton(enabled=canBack,onClick={browser?.goBack()}) {Text("←")}
                            TextButton(enabled=canForward,onClick={browser?.goForward()}) {Text("→")}
                            TextButton(onClick={browser?.reload()}) {Text("↻")}
                            TextButton(onClick={browser?.stopLoading()}) {Text("×")}
                            TextButton(onClick={store.saveBookmark(browser?.url ?: browserUrl,browser?.title ?: browserUrl);revision++}) {Text("☆")}
                        }
                        Row(horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                            TextButton(enabled=tabs.size>1,onClick={browser?.release();browser=null;tabIndex=(tabIndex+1)%tabs.size;browserUrl=tabs[tabIndex].url}) {Text("Tab ${tabIndex+1}/${tabs.size}")}
                            TextButton(enabled=tabs.size<8,onClick={browser?.release();browser=null;tabs.add(BrowserTab(UUID.randomUUID().toString(),"https://www.youtube.com"));tabIndex=tabs.lastIndex;browserUrl=tabs[tabIndex].url}) {Text("+ Tab")}
                            TextButton(onClick={browser?.release();browser=null;if(tabs.size>1){tabs.removeAt(tabIndex);tabIndex=0;browserUrl=tabs[0].url}else{page="home"}}) {Text(tr("Đóng tab","Close tab"))}
                        }
                        key(tabs[tabIndex].id) {
                            AndroidView(factory={ctx -> SafeBrowserView(ctx,browserUrl,{activity.canPlay()}, {url,title,back,forward ->
                                browserUrl=url;canBack=back;canForward=forward;tabs[tabIndex]=tabs[tabIndex].copy(url=url);store.visit(url,title);revision++
                            },{message=it}).also {browser=it}},modifier=Modifier.fillMaxWidth().weight(1f))
                            DisposableEffect(tabs[tabIndex].id) { val view=browser;onDispose {view?.release()} }
                        }
                    }
                    "favorites", "recent" -> {
                        val rows=remember(page,revision) { if(page=="favorites") store.bookmarks().map {it.url to it.title} else store.history().map {it.url to it.title} }
                        Text(if(page=="favorites") tr("Yêu thích","Favorites") else tr("Lịch sử · 30 ngày","History · 30 days"),style=MaterialTheme.typography.headlineSmall)
                        if(rows.isEmpty()) Text(tr("Chưa có nội dung.","No items yet."))
                        LazyColumn { items(rows,key={it.first}) { (url,title) ->
                            Card(Modifier.fillMaxWidth().padding(vertical=4.dp)) { Column(Modifier.padding(12.dp)) {
                                Text(title,maxLines=2);Text(url,maxLines=1,style=MaterialTheme.typography.bodySmall)
                                Row {TextButton(onClick={open(url)}) {Text(tr("Mở","Open"))};if(page=="favorites") TextButton(onClick={store.removeBookmark(url);revision++}) {Text(tr("Xóa","Remove"))}}
                            }}
                        }}
                    }
                }
                if(page=="settings") LazyColumn(verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    item {Text(tr("Cài đặt & chẩn đoán","Settings & diagnostics"),style=MaterialTheme.typography.headlineSmall)}
                    item {Row {listOf("vi","en").forEach {code -> TextButton(onClick={language=code;store.setSetting("language",code)}) {Text(if(code=="vi") "Tiếng Việt" else "English")}}}}
                    item {Row {listOf("system","dark","light").forEach {value ->TextButton(onClick={theme=value;store.setSetting("theme",value)}) {Text(value)}}}}
                    item {Text("Android ${Build.VERSION.RELEASE} · API ${Build.VERSION.SDK_INT}\n${activity.surface} · ${activity.restriction}\nAndroid Auto video: NOT_SUPPORTED\nYouTube CarPlay/AirPlay: OFF\nStock vehicle test: NOT RUN")}
                    item {Text(tr("Dữ liệu nằm trên thiết bị. YouTube/website có thể dùng cookie và nhận địa chỉ IP. Không tải video, không theo dõi vị trí/VIN. Lịch sử tự xóa sau 30 ngày.","Data stays on this device. YouTube/websites may use cookies and receive your IP address. No video downloads or location/VIN collection. History expires after 30 days."))}
                    item {TextButton(onClick={store.clearHistory();revision++;message=tr("Đã xóa lịch sử","History deleted")}) {Text(tr("Xóa lịch sử","Clear history"))}}
                    item {TextButton(onClick={stopAll();CookieManager.getInstance().removeAllCookies { };WebStorage.getInstance().deleteAllData();message=tr("Đã yêu cầu xóa dữ liệu website","Site data deletion requested")}) {Text(tr("Xóa cookie và dữ liệu website","Clear site data"))}}
                    item {TextButton(onClick={clearConfirm=true}) {Text(tr("Đặt lại ứng dụng","Reset app"))}}
                    if(!isCar) item {TextButton(onClick={open("https://www.youtube.com/t/terms")}) {Text("YouTube Terms")};TextButton(onClick={open("https://policies.google.com/privacy")}) {Text("Google Privacy")}}
                    item {Text("Open-source notices: Kotlin/AndroidX/Media3 — Apache-2.0. Android and YouTube are trademarks of Google. CarTube is independent.")}
                }
                if(message.isNotEmpty()) { Text(message,style=MaterialTheme.typography.bodySmall);TextButton(onClick={message=""}) {Text(tr("Đóng thông báo","Dismiss"))} }
            }
        }
        if(clearConfirm) AlertDialog(onDismissRequest={clearConfirm=false},title={Text(tr("Xóa mọi dữ liệu local?","Delete all local data?"))},text={Text(tr("Yêu thích, lịch sử, cài đặt và cookie sẽ bị xóa.","Favorites, history, settings and cookies will be deleted."))},confirmButton={TextButton(onClick={stopAll();store.reset();CookieManager.getInstance().removeAllCookies {};WebStorage.getInstance().deleteAllData();revision++;language="vi";theme="system";clearConfirm=false}){Text(tr("Xóa","Delete"))}},dismissButton={TextButton(onClick={clearConfirm=false}){Text(tr("Hủy","Cancel"))}})
    }
}
