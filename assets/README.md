# PoC media

`cartube-poc.mp4` is an 8-second synthetic test pattern with a quiet sine tone,
created locally for this project using FFmpeg. It contains no YouTube footage or third-party media.
This clip verifies a media pipeline only; it is never evidence of YouTube compatibility.

Generation:
```
ffmpeg -f lavfi -i testsrc2=size=640x360:rate=24 -f lavfi -i sine=frequency=440:sample_rate=44100 -t 8 -c:v libx264 -pix_fmt yuv420p -c:a aac -b:a 64k -af volume=0.04 -movflags +faststart cartube-poc.mp4
```

SHA-256: `8539a419fd38c71f194f2fd2a7ff920c5d7b9e2b09e76755db0c7cc126ed441d`.
