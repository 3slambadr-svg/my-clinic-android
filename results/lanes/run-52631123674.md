## Lanes

9 lane job(s): **0 green, 7 red, 2 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | all | 29 (10) | 1080x1920 420 | en-US | 1.0 | 44 | 17 | 6 | 21 | FAIL | 2454.5 |
| api30-pixel4 | all | 30 (11) | 1080x2280 440 | en-US | 1.0 | 44 | 20 | 3 | 21 | FAIL | 2656.8 |
| api34-arabic | all | 34 (14) | 1080x2340 440 | ar-EG | 1.0 | 44 | 20 | 3 | 21 | FAIL | 2802.6 |
| api34-bigfont | all | 34 (14) | 1080x2340 440 | en-US | 1.3 | 44 | 20 | 3 | 21 | FAIL | 3104.0 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 44 | 19 | 4 | 21 | FAIL | 3091.9 |
| api34-small-card | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 44 | 19 | 4 | 21 | FAIL | 3034.2 |
| api35-pixel7 | all | 35 (15) | 1080x2400 420 | en-US | 1.0 | 44 | 20 | 3 | 21 | FAIL | 3009.0 |
| lane-api34-font2-all-52631123674 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |
| lane-api34-pixel5-all-52631123674 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |

- **api29-pixel2 / all failed**: C10, C11, C25, C20a, C11r2, C25r2
- **api30-pixel4 / all failed**: C11, C20a, C11r2
- **api34-arabic / all failed**: C11, C20a, C11r2
- **api34-bigfont / all failed**: C11, C20a, C11r2
- **api34-small / all failed**: C11, C20a, C11r2, C22r2
- **api34-small-card / all failed**: C11, C20a, C11r2, C22r2
- **api35-pixel7 / all failed**: C11, C20a, C11r2
- **lane-api34-font2-all-52631123674 /  failed**:  — no lane.json: the lane died before it judged anything
- **lane-api34-pixel5-all-52631123674 /  failed**:  — no lane.json: the lane died before it judged anything
- api29-pixel2 / all not tested (not a pass): C19, C19b, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21a, C21b, C21c, C21d, C21e, C21f, C12b, C12e, C28, C29, C29b, C31
- api30-pixel4 / all not tested (not a pass): C19, C19b, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21a, C21b, C21c, C21d, C21e, C21f, C12b, C12e, C28, C29, C29b, C31
- api34-arabic / all not tested (not a pass): C19, C19b, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21a, C21b, C21c, C21d, C21e, C21f, C12b, C12e, C28, C29, C29b, C31
- api34-bigfont / all not tested (not a pass): C19, C19b, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21a, C21b, C21c, C21d, C21e, C21f, C12b, C12e, C28, C29, C29b, C31
- api34-small / all not tested (not a pass): C19, C19b, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21a, C21b, C21c, C21d, C21e, C21f, C12b, C12e, C28, C29, C29b, C31
- api34-small-card / all not tested (not a pass): C19, C19b, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21a, C21b, C21c, C21d, C21e, C21f, C12b, C12e, C28, C29, C29b, C31
- api35-pixel7 / all not tested (not a pass): C19, C19b, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21a, C21b, C21c, C21d, C21e, C21f, C12b, C12e, C28, C29, C29b, C31

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-all-52631123674/…`.
