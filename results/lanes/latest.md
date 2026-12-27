## Lanes

10 lane job(s): **1 green, 9 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | all | 29 (10) | 1080x1920 420 | en-US | 1.0 | 46 | 37 | 4 | 5 | FAIL | 1497.1 |
| api30-pixel4 | all | 30 (11) | 1080x2280 440 | en-US | 1.0 | 46 | 39 | 2 | 5 | FAIL | 1769.2 |
| api34-arabic | all | 34 (14) | 1080x2340 440 | ar-EG | 1.0 | 46 | 39 | 1 | 6 | FAIL | 1922.3 |
| api34-bigfont | all | 34 (14) | 1080x2340 440 | en-US | 1.3 | 46 | 39 | 3 | 4 | FAIL | 1896.3 |
| api34-font2 | all | 34 (14) | 1080x2340 440 | en-US | 2.0 | 46 | 38 | 4 | 4 | FAIL | 2043.8 |
| api34-pixel5 | all | 34 (14) | 1080x2340 440 | en-US | 1.0 | 46 | 38 | 4 | 4 | FAIL | 1753.1 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 46 | 39 | 3 | 4 | FAIL | 1947.8 |
| api34-small | proof | 34 (14) | 768x1280 320 | en-US | 1.0 | 6 | 6 | 0 | 0 | PASS | 248.4 |
| api34-small-bigfont | all | 34 (14) | 768x1280 320 | en-US | 1.3 | 46 | 38 | 4 | 4 | FAIL | 1929.9 |
| api35-pixel7 | all | 35 (15) | 1080x2400 420 | en-US | 1.0 | 46 | 40 | 2 | 4 | FAIL | 1907.2 |

- **api29-pixel2 / all failed**: C24, C21e, C28, C24r2
- **api30-pixel4 / all failed**: C21e, C15
- **api34-arabic / all failed**: C21e
- **api34-bigfont / all failed**: C21e, C28, C15
- **api34-font2 / all failed**: C20e, C21e, C28, C15
- **api34-pixel5 / all failed**: C21e, C28, C29b, C15
- **api34-small / all failed**: C21e, C28, C15
- **api34-small-bigfont / all failed**: C20e, C21e, C28, C15
- **api35-pixel7 / all failed**: C21e, C28
- api29-pixel2 / all not tested (not a pass): C21f, C12b, C12c, C12d, C29b
- api30-pixel4 / all not tested (not a pass): C21f, C12b, C12c, C12d, C28
- api34-arabic / all not tested (not a pass): C21f, C12b, C12c, C12d, C29, C29b
- api34-bigfont / all not tested (not a pass): C21f, C12b, C12c, C12d
- api34-font2 / all not tested (not a pass): C21f, C12b, C12c, C12d
- api34-pixel5 / all not tested (not a pass): C21f, C12b, C12c, C12d
- api34-small / all not tested (not a pass): C21f, C12b, C12c, C12d
- api34-small-bigfont / all not tested (not a pass): C21f, C12b, C12c, C12d
- api35-pixel7 / all not tested (not a pass): C21f, C12b, C12c, C12d

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-all-52045810167/…`.
