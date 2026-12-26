## Lanes

7 lane job(s): **2 green, 5 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | all | 29 (10) | 1080x1920 420 | en-US | 1.0 | 42 | 38 | 2 | 2 | FAIL | 1113.7 |
| api30-pixel4 | all | 30 (11) | 1080x2280 440 | en-US | 1.0 | 42 | 40 | 1 | 1 | FAIL | 1345.5 |
| api34-arabic | all | 34 (14) | 1080x2340 440 | ar-EG | 1.0 | 42 | 38 | 2 | 2 | FAIL | 1672.2 |
| api34-bigfont | all | 34 (14) | 1080x2340 440 | en-US | 1.3 | 42 | 39 | 1 | 2 | FAIL | 1491.8 |
| api34-pixel5 | all | 34 (14) | 1080x2340 440 | en-US | 1.0 | 42 | 41 | 0 | 1 | PASS | 1495.3 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 42 | 30 | 5 | 7 | FAIL | 1370.2 |
| api35-pixel7 | all | 35 (15) | 1080x2400 420 | en-US | 1.0 | 42 | 41 | 0 | 1 | PASS | 1463.3 |

- **api29-pixel2 / all failed**: C21e, C12d
- **api30-pixel4 / all failed**: C08
- **api34-arabic / all failed**: C19b, C21e
- **api34-bigfont / all failed**: C21e
- **api34-small / all failed**: C24, C20c, C21e, C12d, C24r2
- api29-pixel2 / all not tested (not a pass): C21f, C12b
- api30-pixel4 / all not tested (not a pass): C12b
- api34-arabic / all not tested (not a pass): C21f, C12b
- api34-bigfont / all not tested (not a pass): C21f, C12b
- api34-pixel5 / all not tested (not a pass): C12b
- api34-small / all not tested (not a pass): C20d, C20e, C20f, C20g, C20h, C21f, C12b
- api35-pixel7 / all not tested (not a pass): C12b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-all-51877811926/…`.
