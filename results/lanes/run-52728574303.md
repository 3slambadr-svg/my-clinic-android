## Lanes

9 lane job(s): **0 green, 7 red, 2 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | all | 29 (10) | 1080x1920 420 | en-US | 1.0 | 46 | 16 | 9 | 21 | FAIL | 2387.3 |
| api30-pixel4 | all | 30 (11) | 1080x2280 440 | en-US | 1.0 | 46 | 21 | 4 | 21 | FAIL | 3119.2 |
| api34-arabic | all | 34 (14) | 1080x2340 440 | ar-EG | 1.0 | 46 | 21 | 4 | 21 | FAIL | 2977.8 |
| api34-bigfont | all | 34 (14) | 1080x2340 440 | en-US | 1.3 | 46 | 20 | 5 | 21 | FAIL | 3120.4 |
| api34-pixel5 | all | 34 (14) | 1080x2340 440 | en-US | 1.0 | 46 | 21 | 4 | 21 | FAIL | 3116.9 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 46 | 19 | 6 | 21 | FAIL | 3129.3 |
| api34-small-card | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 46 | 20 | 5 | 21 | FAIL | 3244.2 |
| lane-api34-font2-all-52728574303 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |
| lane-api35-pixel7-all-52728574303 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |

- **api29-pixel2 / all failed**: C08, C10, C11, C25, C24q, C20a, C11r2, C24r2, C25r2
- **api30-pixel4 / all failed**: C11, C20a, C11r2, C24r2
- **api34-arabic / all failed**: C11, C20a, C11r2, C24r2
- **api34-bigfont / all failed**: C11, C24q, C20a, C11r2, C24r2
- **api34-pixel5 / all failed**: C11, C20a, C11r2, C24r2
- **api34-small / all failed**: C11, C24q, C20a, C11r2, C22r2, C24r2
- **api34-small-card / all failed**: C11, C20a, C11r2, C22r2, C24r2
- **lane-api34-font2-all-52728574303 /  failed**:  — no lane.json: the lane died before it judged anything
- **lane-api35-pixel7-all-52728574303 /  failed**:  — no lane.json: the lane died before it judged anything
- api29-pixel2 / all not tested (not a pass): C19, C19b, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21a, C21b, C21c, C21d, C21e, C21f, C12b, C12e, C28, C29, C29b, C31
- api30-pixel4 / all not tested (not a pass): C19, C19b, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21a, C21b, C21c, C21d, C21e, C21f, C12b, C12e, C28, C29, C29b, C31
- api34-arabic / all not tested (not a pass): C19, C19b, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21a, C21b, C21c, C21d, C21e, C21f, C12b, C12e, C28, C29, C29b, C31
- api34-bigfont / all not tested (not a pass): C19, C19b, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21a, C21b, C21c, C21d, C21e, C21f, C12b, C12e, C28, C29, C29b, C31
- api34-pixel5 / all not tested (not a pass): C19, C19b, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21a, C21b, C21c, C21d, C21e, C21f, C12b, C12e, C28, C29, C29b, C31
- api34-small / all not tested (not a pass): C19, C19b, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21a, C21b, C21c, C21d, C21e, C21f, C12b, C12e, C28, C29, C29b, C31
- api34-small-card / all not tested (not a pass): C19, C19b, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21a, C21b, C21c, C21d, C21e, C21f, C12b, C12e, C28, C29, C29b, C31

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-all-52728574303/…`.
