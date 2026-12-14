import test from 'node:test';
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
import vm from 'node:vm';

// Isolated IFrame API double; proves wrapper behavior only, never provider playback.
function harness(overrides={}) {
 const messages=[],listeners={},windowEvents={}; let options, destroyed=0,created=0;
 const config={session:'12345678-1234-1234-1234-123456789abc',origin:'https://com.cartube.mobile',videoId:'dQw4w9WgXcQ',playlistId:null,language:'vi',...overrides};
 const window={CarTubeBridge:{postMessage:s=>messages.push(JSON.parse(s))},addEventListener:(name,f)=>windowEvents[name]=f};
 const document={hidden:false,head:{appendChild(){}},createElement:()=>({}),addEventListener:(name,f)=>listeners[name]=f};
 const YT={Player:function(_id,opts){options=opts;created++;this.destroy=()=>destroyed++;}};
 const script=readFileSync('packages/youtube-player-web/player.js','utf8').replace('__CONFIG__',JSON.stringify(config));
 vm.runInNewContext(script,{window,document,YT});
 return {window,document,messages,listeners,windowEvents,get options(){return options},get destroyed(){return destroyed},get created(){return created}};
}
test('official wrapper never autoplays and retains provider controls',()=>{
 const h=harness();h.window.onYouTubeIframeAPIReady();assert.equal(h.options.playerVars.autoplay,0);assert.equal(h.options.playerVars.controls,1);assert.equal(h.options.playerVars.origin,'https://com.cartube.mobile');h.options.events.onReady();assert.equal(h.messages[0].type,'ready');
});
test('restriction before asynchronous API ready cannot create player',()=>{const h=harness();h.window.CarTube.stop();h.window.onYouTubeIframeAPIReady();assert.equal(h.created,0)});
test('hidden player is destroyed and never automatically resumes',()=>{const h=harness();h.window.onYouTubeIframeAPIReady();h.document.hidden=true;h.listeners.visibilitychange();assert.equal(h.destroyed,1);h.document.hidden=false;h.window.onYouTubeIframeAPIReady();assert.equal(h.created,1)});
test('late buffering callback cannot continue after cancellation',()=>{const h=harness();h.window.onYouTubeIframeAPIReady();h.window.CarTube.stop();h.options.events.onStateChange({data:1});assert.equal(h.messages.length,0);assert.equal(h.destroyed,1)});
test('provider error and autoplay blocked are forwarded with session',()=>{const h=harness();h.window.onYouTubeIframeAPIReady();for(const code of [2,5,100,101,150,153])h.options.events.onError({data:code});h.options.events.onAutoplayBlocked();assert.equal(h.messages.length,7);assert.ok(h.messages.every(m=>m.session==='12345678-1234-1234-1234-123456789abc'))});
test('invalid IDs are rejected before network player initialization',()=>{for(const videoId of ['bad','<script>','../12345678']){const h=harness({videoId});assert.equal(h.created,0);assert.equal(h.messages[0].value,2)}});
test('playlist is passed through official list parameters',()=>{const h=harness({videoId:null,playlistId:'PL1234567890'});h.window.onYouTubeIframeAPIReady();assert.equal(h.options.playerVars.listType,'playlist');assert.equal(h.options.playerVars.list,'PL1234567890')});
