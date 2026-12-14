import {readFileSync,readdirSync,statSync,existsSync} from 'node:fs';
import assert from 'node:assert/strict';
const read=p=>readFileSync(p,'utf8');
const manifests=['app-mobile','app-automotive-video'].map(m=>read(`apps/android/${m}/src/main/AndroidManifest.xml`));
for(const text of manifests){
 assert.ok(!text.includes('CAR_LAUNCHER'),'Unexpected Android Auto launcher');
 assert.ok(!text.includes('distractionOptimized'),'Video must not be distraction optimized');
 assert.ok(!text.includes('background_audio_while_driving'));
 assert.ok(text.includes('usesCleartextTraffic="false"'));
 assert.ok(text.includes('allowBackup="false"'));
}
assert.ok(manifests[1].includes('android.hardware.type.automotive'));
assert.ok(manifests[1].includes('appCategory="video"'));
assert.ok(!manifests[1].includes('<uses-library android:name="android.car"'),'Car API is on the AAOS boot classpath, not an install-time shared-library requirement');
assert.ok(!read('apps/ios/Config/Mobile-Info.plist').includes('carplay-video'));
assert.ok(!read('apps/ios/Config/Mobile-Info.plist').includes('NSAllowsArbitraryLoads'));
const browser=read('apps/android/core-player/src/main/kotlin/com/cartube/player/SafeBrowserView.kt');
assert.ok(!browser.includes('addJavascriptInterface') && !browser.includes('addWebMessageListener'));
assert.ok(browser.includes('handler.cancel()') && read('apps/android/core-player/src/main/kotlin/com/cartube/player/FullscreenChromeClient.kt').includes('request.deny()'));
const player=read('apps/android/core-player/src/main/kotlin/com/cartube/player/YouTubeView.kt');
assert.ok(player.includes('mainFrame') && player.includes('sourceOrigin') && player.includes('text.length > 2048'));
for(const p of ['apps/android/core-player/src/main/assets/youtube-player.html','apps/ios/CarTube/Resources/youtube-player.html']) {
 const html=read(p);assert.ok(html.includes('Content-Security-Policy'));assert.ok(html.includes('strict-origin-when-cross-origin'));assert.ok(html.includes('autoplay: 0'));
}
const walk=dir=>readdirSync(dir).flatMap(name=>{const p=`${dir}/${name}`;if(['build','.gradle','CarTube.xcodeproj'].includes(name))return[];return statSync(p).isDirectory()?walk(p):[p]});
let files=0;
for(const path of ['apps','packages'].flatMap(walk).filter(p=>/\.(kt|swift|xml|html|js|json)$/.test(p))) {
 const text=read(path);assert.ok(!/AIza[0-9A-Za-z_-]{35}/.test(text),`API key in ${path}`);assert.ok(!/-----BEGIN (RSA |EC )?PRIVATE KEY-----/.test(text));files++;
}
for(const name of ['AGENTS.md','IMPLEMENTATION_PLAN.md','docs/ARCHITECTURE.md','docs/PLATFORM_FEASIBILITY.md','docs/STOCK_DEVICE_COMPATIBILITY.md','docs/TEST_MATRIX.md','docs/KNOWN_LIMITATIONS.md']) assert.ok(existsSync(name),`${name} missing`);
console.log(`PASS: bounded source/manifest/bridge/secret checks (${files} source files). This is not runtime or third-party security certification.`);
