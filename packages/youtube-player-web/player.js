(() => {
  'use strict';
  const config = __CONFIG__;
  const validVideo = value => typeof value === 'string' && /^[A-Za-z0-9_-]{11}$/.test(value);
  const validList = value => typeof value === 'string' && /^[A-Za-z0-9_-]{10,128}$/.test(value);
  let player;
  let stopped = false;
  const fitPlayer = () => {
    if (!stopped && typeof player?.setSize === 'function') {
      player.setSize(Math.max(200, window.innerWidth), Math.max(200, window.innerHeight));
    }
  };
  const send = (type, value = null) => {
    const payload = JSON.stringify({version: 1, session: config.session, type, value});
    if (window.CarTubeBridge) window.CarTubeBridge.postMessage(payload);
    else if (window.webkit?.messageHandlers?.CarTubeBridge) window.webkit.messageHandlers.CarTubeBridge.postMessage(payload);
  };
  window.CarTube = Object.freeze({stop() {
    stopped = true;
    if (player?.destroy) player.destroy();
    player = null;
  }});
  if (!/^[a-f0-9-]{36}$/i.test(config.session) ||
      !(validVideo(config.videoId) || validList(config.playlistId)) ||
      !/^https:\/\/[a-z0-9.-]+$/.test(config.origin)) {
    send('error', 2); return;
  }
  window.onYouTubeIframeAPIReady = () => {
    if (stopped || document.hidden) return;
    const vars = {autoplay: 0, controls: 1, playsinline: 1, origin: config.origin, hl: config.language || 'vi'};
    if (config.playlistId) { vars.listType = 'playlist'; vars.list = config.playlistId; }
    player = new YT.Player('player', {
      width: '100%', height: '100%', videoId: config.videoId || undefined,
      playerVars: vars,
      events: {
        onReady: () => { if (stopped || document.hidden) window.CarTube.stop(); else { fitPlayer(); send('ready'); } },
        onStateChange: event => {
          if (stopped || document.hidden) { window.CarTube.stop(); return; }
          send('state', event.data);
        },
        onError: event => send('error', event.data),
        onAutoplayBlocked: () => send('autoplayBlocked')
      }
    });
  };
  document.addEventListener('visibilitychange', () => { if (document.hidden) window.CarTube.stop(); });
  window.addEventListener('resize', fitPlayer);
  window.addEventListener('pagehide', () => window.CarTube.stop());
  const api = document.createElement('script');
  api.src = 'https://www.youtube.com/iframe_api';
  api.onerror = () => send('networkError');
  document.head.appendChild(api);
})();
