## Lanes

6 lane job(s): **0 green, 6 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | all | 29 (10) | 1080x1920 420 | en-US | 1.0 | 61 | 56 | 3 | 2 | FAIL | 1588.3 |
| api34-arabic | all | 34 (14) | 1080x2340 440 | ar-EG | 1.0 | 61 | 55 | 4 | 2 | FAIL | 2266.5 |
| api34-bigfont | all | 34 (14) | 1080x2340 440 | en-US | 1.3 | 61 | 56 | 3 | 2 | FAIL | 2044.3 |
| api34-pixel5 | all | 34 (14) | 1080x2340 440 | en-US | 1.0 | 61 | 58 | 2 | 1 | FAIL | 2243.0 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 61 | 47 | 6 | 8 | FAIL | 1986.9 |
| api35-pixel7 | all | 35 (15) | 1080x2400 420 | en-US | 1.0 | 61 | 58 | 2 | 1 | FAIL | 2046.9 |

- **api29-pixel2 / all failed**: C29, C21e, C12d
- **api34-arabic / all failed**: C19b, C29, C21e, C12d
- **api34-bigfont / all failed**: C29, C21e, C12d
- **api34-pixel5 / all failed**: C29, C12d
- **api34-small / all failed**: C24, C20b, C29, C21e, C12d, C24r2
- **api35-pixel7 / all failed**: C29, C12d
- api29-pixel2 / all not tested (not a pass): C21f, C12b
- api34-arabic / all not tested (not a pass): C21f, C12b
- api34-bigfont / all not tested (not a pass): C21f, C12b
- api34-pixel5 / all not tested (not a pass): C12b
- api34-small / all not tested (not a pass): C20c, C20d, C20e, C20f, C20g, C20h, C21f, C12b
- api35-pixel7 / all not tested (not a pass): C12b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-all-51763904400/…`.
