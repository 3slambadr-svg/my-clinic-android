## Lanes

9 lane job(s): **0 green, 9 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | all | 29 (10) | 1080x1920 420 | en-US | 1.0 | 43 | 17 | 6 | 20 | FAIL | 1946.7 |
| api30-pixel4 | all | 30 (11) | 1080x2280 440 | en-US | 1.0 | 43 | 19 | 4 | 20 | FAIL | 2059.6 |
| api34-arabic | all | 34 (14) | 1080x2340 440 | ar-EG | 1.0 | 43 | 37 | 2 | 4 | FAIL | 2408.8 |
| api34-bigfont | all | 34 (14) | 1080x2340 440 | en-US | 1.3 | 43 | 36 | 4 | 3 | FAIL | 2591.2 |
| api34-font2 | all | 34 (14) | 1080x2340 440 | en-US | 2.0 | 43 | 34 | 6 | 3 | FAIL | 2533.9 |
| api34-pixel5 | all | 34 (14) | 1080x2340 440 | en-US | 1.0 | 43 | 38 | 2 | 3 | FAIL | 2226.0 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 43 | 37 | 2 | 4 | FAIL | 2383.4 |
| api34-small-card | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 43 | 30 | 1 | 12 | FAIL | 1827.5 |
| api35-pixel7 | all | 35 (15) | 1080x2400 420 | en-US | 1.0 | 43 | 33 | 2 | 8 | FAIL | 1905.5 |

- **api29-pixel2 / all failed**: C11, C24, C17, C20a, C11r2, C24r2
- **api30-pixel4 / all failed**: C11, C17, C20a, C11r2
- **api34-arabic / all failed**: C20d, C21e
- **api34-bigfont / all failed**: C20d, C21e, C28, C29b
- **api34-font2 / all failed**: C17, C20d, C20e, C21e, C28, C29b
- **api34-pixel5 / all failed**: C20d, C21e
- **api34-small / all failed**: C20d, C21d
- **api34-small-card / all failed**: C21d
- **api35-pixel7 / all failed**: C20b, C21e
- api29-pixel2 / all not tested (not a pass): C19, C19b, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21a, C21b, C21c, C21d, C21e, C21f, C12b, C12e, C28, C29, C29b
- api30-pixel4 / all not tested (not a pass): C19, C19b, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21a, C21b, C21c, C21d, C21e, C21f, C12b, C12e, C28, C29, C29b
- api34-arabic / all not tested (not a pass): C21f, C12b, C29, C29b
- api34-bigfont / all not tested (not a pass): C21f, C12b, C29
- api34-font2 / all not tested (not a pass): C21f, C12b, C29
- api34-pixel5 / all not tested (not a pass): C21f, C12b, C29
- api34-small / all not tested (not a pass): C21e, C21f, C12b, C29
- api34-small-card / all not tested (not a pass): C20a, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21e, C21f, C12b, C29
- api35-pixel7 / all not tested (not a pass): C20c, C20d, C20e, C20f, C20g, C20h, C21f, C12b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-all-52332523447/…`.
