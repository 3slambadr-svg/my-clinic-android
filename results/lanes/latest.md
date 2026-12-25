## Lanes

6 lane job(s): **0 green, 6 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | all | 29 (10) | 1080x1920 420 | en-US | 1.0 | 63 | 59 | 2 | 2 | FAIL | 1531.0 |
| api34-arabic | all | 34 (14) | 1080x2340 440 | ar-EG | 1.0 | 63 | 58 | 3 | 2 | FAIL | 2260.3 |
| api34-bigfont | all | 34 (14) | 1080x2340 440 | en-US | 1.3 | 63 | 59 | 2 | 2 | FAIL | 2109.3 |
| api34-pixel5 | all | 34 (14) | 1080x2340 440 | en-US | 1.0 | 63 | 61 | 1 | 1 | FAIL | 2249.6 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 63 | 51 | 5 | 7 | FAIL | 1956.5 |
| api35-pixel7 | all | 35 (15) | 1080x2400 420 | en-US | 1.0 | 63 | 61 | 1 | 1 | FAIL | 2096.0 |

- **api29-pixel2 / all failed**: C21e, C12d
- **api34-arabic / all failed**: C19b, C21e, C12d
- **api34-bigfont / all failed**: C21e, C12d
- **api34-pixel5 / all failed**: C12d
- **api34-small / all failed**: C24, C20c, C21e, C12d, C24r2
- **api35-pixel7 / all failed**: C12d
- api29-pixel2 / all not tested (not a pass): C21f, C12b
- api34-arabic / all not tested (not a pass): C21f, C12b
- api34-bigfont / all not tested (not a pass): C21f, C12b
- api34-pixel5 / all not tested (not a pass): C12b
- api34-small / all not tested (not a pass): C20d, C20e, C20f, C20g, C20h, C21f, C12b
- api35-pixel7 / all not tested (not a pass): C12b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-all-51791821744/…`.
