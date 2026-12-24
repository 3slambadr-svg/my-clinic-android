## Lanes

6 lane job(s): **3 green, 3 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | all | 29 (10) | 1080x1920 420 | en-US | 1.0 | 28 | 17 | 4 | 7 | FAIL | 569.1 |
| api34-arabic | all | 34 (14) | 1080x2340 440 | ar-EG | 1.0 | 28 | 26 | 1 | 1 | FAIL | 1085.2 |
| api34-bigfont | all | 34 (14) | 1080x2340 440 | en-US | 1.3 | 28 | 27 | 0 | 1 | PASS | 759.2 |
| api34-pixel5 | all | 34 (14) | 1080x2340 440 | en-US | 1.0 | 28 | 27 | 0 | 1 | PASS | 812.0 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 28 | 19 | 2 | 7 | FAIL | 736.6 |
| api35-pixel7 | all | 35 (15) | 1080x2400 420 | en-US | 1.0 | 28 | 27 | 0 | 1 | PASS | 784.5 |

- **api29-pixel2 / all failed**: C11, C20b, C11r2, C14
- **api34-arabic / all failed**: C19b
- **api34-small / all failed**: C20b, C12d
- api29-pixel2 / all not tested (not a pass): C20c, C20d, C20e, C20f, C20g, C20h, C12b
- api34-arabic / all not tested (not a pass): C12b
- api34-bigfont / all not tested (not a pass): C12b
- api34-pixel5 / all not tested (not a pass): C12b
- api34-small / all not tested (not a pass): C20c, C20d, C20e, C20f, C20g, C20h, C12b
- api35-pixel7 / all not tested (not a pass): C12b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-all-51658257851/…`.
