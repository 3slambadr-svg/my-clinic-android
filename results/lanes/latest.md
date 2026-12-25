## Lanes

7 lane job(s): **3 green, 4 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | all | 29 (10) | 1080x1920 420 | en-US | 1.0 | 42 | 39 | 1 | 2 | FAIL | 1221.8 |
| api30-pixel4 | all | 30 (11) | 1080x2280 440 | en-US | 1.0 | 42 | 41 | 0 | 1 | PASS | 1247.5 |
| api34-arabic | all | 34 (14) | 1080x2340 440 | ar-EG | 1.0 | 42 | 40 | 1 | 1 | FAIL | 1620.0 |
| api34-bigfont | all | 34 (14) | 1080x2340 440 | en-US | 1.3 | 42 | 39 | 1 | 2 | FAIL | 1454.9 |
| api34-pixel5 | all | 34 (14) | 1080x2340 440 | en-US | 1.0 | 42 | 41 | 0 | 1 | PASS | 1489.3 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 42 | 40 | 1 | 1 | FAIL | 1499.3 |
| api35-pixel7 | all | 35 (15) | 1080x2400 420 | en-US | 1.0 | 42 | 41 | 0 | 1 | PASS | 1468.5 |

- **api29-pixel2 / all failed**: C21e
- **api34-arabic / all failed**: C19b
- **api34-bigfont / all failed**: C21e
- **api34-small / all failed**: C12d
- api29-pixel2 / all not tested (not a pass): C21f, C12b
- api30-pixel4 / all not tested (not a pass): C12b
- api34-arabic / all not tested (not a pass): C12b
- api34-bigfont / all not tested (not a pass): C21f, C12b
- api34-pixel5 / all not tested (not a pass): C12b
- api34-small / all not tested (not a pass): C12b
- api35-pixel7 / all not tested (not a pass): C12b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-all-51757821432/…`.
