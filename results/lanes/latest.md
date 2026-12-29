## Lanes

9 lane job(s): **0 green, 5 red, 4 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | all | 29 (10) | 1080x1920 420 | en-US | 1.0 | 44 | 19 | 4 | 21 | FAIL | 2904.6 |
| api30-pixel4 | all | 30 (11) | 1080x2280 440 | en-US | 1.0 | 44 | 20 | 3 | 21 | FAIL | 2750.0 |
| api34-arabic | all | 34 (14) | 1080x2340 440 | ar-EG | 1.0 | 44 | 35 | 4 | 5 | FAIL | 3241.8 |
| api34-pixel5 | all | 34 (14) | 1080x2340 440 | en-US | 1.0 | 44 | 34 | 6 | 4 | FAIL | 3175.7 |
| api35-pixel7 | all | 35 (15) | 1080x2400 420 | en-US | 1.0 | 44 | 32 | 3 | 9 | FAIL | 2700.4 |
| lane-api34-bigfont-all-52447568741 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |
| lane-api34-font2-all-52447568741 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |
| lane-api34-small-all-52447568741 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |
| lane-api34-small-card-all-52447568741 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |

- **api29-pixel2 / all failed**: C11, C20a, C11r2, C22r2
- **api30-pixel4 / all failed**: C11, C20a, C11r2
- **api34-arabic / all failed**: C20d, C20f, C21e, C09r2
- **api34-pixel5 / all failed**: C20d, C20f, C21e, C28, C29b, C09r2
- **api35-pixel7 / all failed**: C20b, C21e, C09r2
- **lane-api34-bigfont-all-52447568741 /  failed**:  — no lane.json: the lane died before it judged anything
- **lane-api34-font2-all-52447568741 /  failed**:  — no lane.json: the lane died before it judged anything
- **lane-api34-small-all-52447568741 /  failed**:  — no lane.json: the lane died before it judged anything
- **lane-api34-small-card-all-52447568741 /  failed**:  — no lane.json: the lane died before it judged anything
- api29-pixel2 / all not tested (not a pass): C19, C19b, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21a, C21b, C21c, C21d, C21e, C21f, C12b, C12e, C28, C29, C29b, C31
- api30-pixel4 / all not tested (not a pass): C19, C19b, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21a, C21b, C21c, C21d, C21e, C21f, C12b, C12e, C28, C29, C29b, C31
- api34-arabic / all not tested (not a pass): C21f, C12b, C29, C29b, C31
- api34-pixel5 / all not tested (not a pass): C21f, C12b, C29, C31
- api35-pixel7 / all not tested (not a pass): C20c, C20d, C20e, C20f, C20g, C20h, C21f, C12b, C31

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-all-52447568741/…`.
