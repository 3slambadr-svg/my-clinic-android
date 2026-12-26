## Lanes

7 lane job(s): **6 green, 1 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | all | 29 (10) | 1080x1920 420 | en-US | 1.0 | 29 | 29 | 0 | 0 | PASS | 775.0 |
| api34-arabic | all | 34 (14) | 1080x2340 440 | ar-EG | 1.0 | 29 | 29 | 0 | 0 | PASS | 1151.3 |
| api34-bigfont | all | 34 (14) | 1080x2340 440 | en-US | 1.3 | 4 | 2 | 2 | 0 | FAIL | 244.1 |
| api34-font2 | all | 34 (14) | 1080x2340 440 | en-US | 2.0 | 29 | 29 | 0 | 0 | PASS | 1299.7 |
| api34-pixel5 | all | 34 (14) | 1080x2340 440 | en-US | 1.0 | 29 | 29 | 0 | 0 | PASS | 1139.4 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 29 | 29 | 0 | 0 | PASS | 1083.4 |
| api35-pixel7 | all | 35 (15) | 1080x2400 420 | en-US | 1.0 | 29 | 29 | 0 | 0 | PASS | 1104.6 |

- **api34-bigfont / all failed**: P00, P99 — P00: the device stopped answering (no answer from the device in 239 s): «Pixel Launcher isn't responding» was on screen and P00 gave up after 240 s instead of retrying into the job's sixty-minute ceiling; P99: stopped at P00: the app never reached its home screen, so no later check was measured

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-all-51963069093/…`.
