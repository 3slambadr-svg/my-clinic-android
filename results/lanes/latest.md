## Lanes

8 lane job(s): **0 green, 8 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | all | 29 (10) | 1080x1920 420 | en-US | 1.0 | 42 | 37 | 3 | 2 | FAIL | 1502.8 |
| api30-pixel4 | all | 30 (11) | 1080x2280 440 | en-US | 1.0 | 42 | 38 | 3 | 1 | FAIL | 1702.8 |
| api34-arabic | all | 34 (14) | 1080x2340 440 | ar-EG | 1.0 | 42 | 38 | 1 | 3 | FAIL | 1943.4 |
| api34-bigfont | all | 34 (14) | 1080x2340 440 | en-US | 1.3 | 42 | 38 | 3 | 1 | FAIL | 1871.1 |
| api34-font2 | all | 34 (14) | 1080x2340 440 | en-US | 2.0 | 42 | 37 | 4 | 1 | FAIL | 2075.4 |
| api34-pixel5 | all | 34 (14) | 1080x2340 440 | en-US | 1.0 | 42 | 38 | 3 | 1 | FAIL | 1869.7 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 42 | 36 | 5 | 1 | FAIL | 2064.7 |
| api35-pixel7 | all | 35 (15) | 1080x2400 420 | en-US | 1.0 | 42 | 39 | 2 | 1 | FAIL | 1901.8 |

- **api29-pixel2 / all failed**: C21, C28, C24r2
- **api30-pixel4 / all failed**: C21, C28, C15
- **api34-arabic / all failed**: C21
- **api34-bigfont / all failed**: C21, C28, C15
- **api34-font2 / all failed**: C20e, C21, C28, C15
- **api34-pixel5 / all failed**: C21, C28, C15
- **api34-small / all failed**: C22, C21, C28, C22r2, C15
- **api35-pixel7 / all failed**: C21, C28
- api29-pixel2 / all not tested (not a pass): C12b, C29b
- api30-pixel4 / all not tested (not a pass): C12b
- api34-arabic / all not tested (not a pass): C12b, C29, C29b
- api34-bigfont / all not tested (not a pass): C12b
- api34-font2 / all not tested (not a pass): C12b
- api34-pixel5 / all not tested (not a pass): C12b
- api34-small / all not tested (not a pass): C12b
- api35-pixel7 / all not tested (not a pass): C12b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-all-52177701267/…`.
