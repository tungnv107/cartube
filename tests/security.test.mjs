import test from 'node:test';import assert from 'node:assert/strict';import {readFileSync} from 'node:fs';
test('generated native player templates match shared source',()=>{
 const expected=readFileSync('packages/youtube-player-web/template.html','utf8').replace('__SCRIPT__',readFileSync('packages/youtube-player-web/player.js','utf8'));
 for(const p of ['apps/android/core-player/src/main/assets/youtube-player.html','apps/ios/CarTube/Resources/youtube-player.html'])assert.equal(readFileSync(p,'utf8'),expected);
});
test('domain contract contains every required boundary',()=>{const schema=JSON.parse(readFileSync('packages/contracts/domain.schema.json'));for(const key of ['VideoItem','VideoSource','Bookmark','WatchHistory','BrowserTab','UserSettings','PlaybackSession','CarCapability','PlaybackRestriction','PlaybackDecision','PlaybackError','PlayerMessage'])assert.ok(schema.$defs[key]);assert.equal(schema.$defs.PlayerMessage.additionalProperties,false)});
