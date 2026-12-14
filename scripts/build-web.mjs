import {readFileSync, writeFileSync, mkdirSync} from 'node:fs';
const template = readFileSync('packages/youtube-player-web/template.html','utf8');
const script = readFileSync('packages/youtube-player-web/player.js','utf8');
const html = template.replace('__SCRIPT__', script);
for (const dir of ['apps/android/core-player/src/main/assets','apps/ios/CarTube/Resources','artifacts/player-web']) {
  mkdirSync(dir,{recursive:true}); writeFileSync(`${dir}/youtube-player.html`,html);
}
console.log('Built player template for Android, iOS and optional HTTPS hosting. No deploy performed.');
