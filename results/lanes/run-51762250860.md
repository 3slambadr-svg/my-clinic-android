## Lanes

7 lane job(s): **0 green, 7 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | all | 29 (10) | 1080x1920 420 | en-US | 1.0 | 42 | 38 | 2 | 2 | FAIL | 1107.3 |
| api30-pixel4 | all | 30 (11) | 1080x2280 440 | en-US | 1.0 | 42 | 38 | 2 | 2 | FAIL | 1342.1 |
| api34-arabic | all | 34 (14) | 1080x2340 440 | ar-EG | 1.0 | 42 | 39 | 2 | 1 | FAIL | 1649.6 |
| api34-bigfont | all | 34 (14) | 1080x2340 440 | en-US | 1.3 | 42 | 38 | 2 | 2 | FAIL | 1570.9 |
| api34-pixel5 | all | 34 (14) | 1080x2340 440 | en-US | 1.0 | 42 | 40 | 1 | 1 | FAIL | 1483.3 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 42 | 30 | 5 | 7 | FAIL | 1296.1 |
| api35-pixel7 | all | 35 (15) | 1080x2400 420 | en-US | 1.0 | 42 | 40 | 1 | 1 | FAIL | 1438.8 |

- **api29-pixel2 / all failed**: C21e, C12d
- **api30-pixel4 / all failed**: C21e, C12d
- **api34-arabic / all failed**: C19b, C12d
- **api34-bigfont / all failed**: C21e, C12d
- **api34-pixel5 / all failed**: C12d
- **api34-small / all failed**: C24, C20c, C21e, C12d, C24r2
- **api35-pixel7 / all failed**: C12d
- api29-pixel2 / all not tested (not a pass): C21f, C12b
- api30-pixel4 / all not tested (not a pass): C21f, C12b
- api34-arabic / all not tested (not a pass): C12b
- api34-bigfont / all not tested (not a pass): C21f, C12b
- api34-pixel5 / all not tested (not a pass): C12b
- api34-small / all not tested (not a pass): C20d, C20e, C20f, C20g, C20h, C21f, C12b
- api35-pixel7 / all not tested (not a pass): C12b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-all-51762250860/…`.
