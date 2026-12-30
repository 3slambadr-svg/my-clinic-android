## Lanes

9 lane job(s): **0 green, 6 red, 3 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | all | 29 (10) | 1080x1920 420 | en-US | 1.0 | 44 | 33 | 9 | 2 | FAIL | 2200.7 |
| api30-pixel4 | all | 30 (11) | 1080x2280 440 | en-US | 1.0 | 44 | 39 | 2 | 3 | FAIL | 2711.0 |
| api34-arabic | all | 34 (14) | 1080x2340 440 | ar-EG | 1.0 | 44 | 38 | 2 | 4 | FAIL | 3246.2 |
| api34-bigfont | all | 34 (14) | 1080x2340 440 | en-US | 1.3 | 44 | 39 | 2 | 3 | FAIL | 2938.4 |
| api34-pixel5 | all | 34 (14) | 1080x2340 440 | en-US | 1.0 | 44 | 39 | 2 | 3 | FAIL | 3032.7 |
| api35-pixel7 | all | 35 (15) | 1080x2400 420 | en-US | 1.0 | 44 | 40 | 2 | 2 | FAIL | 3029.3 |
| lane-api34-font2-all-52774632240 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |
| lane-api34-small-all-52774632240 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |
| lane-api34-small-card-all-52774632240 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |

- **api29-pixel2 / all failed**: C10, C24, C25, C19, C28, C09r2, C10r2, C24r2, C25r2
- **api30-pixel4 / all failed**: C19, C09r2
- **api34-arabic / all failed**: C19, C09r2
- **api34-bigfont / all failed**: C19, C09r2
- **api34-pixel5 / all failed**: C19, C09r2
- **api35-pixel7 / all failed**: C19, C09r2
- **lane-api34-font2-all-52774632240 /  failed**:  — no lane.json: the lane died before it judged anything
- **lane-api34-small-all-52774632240 /  failed**:  — no lane.json: the lane died before it judged anything
- **lane-api34-small-card-all-52774632240 /  failed**:  — no lane.json: the lane died before it judged anything
- api29-pixel2 / all not tested (not a pass): C12b, C29b
- api30-pixel4 / all not tested (not a pass): C12b, C29, C31
- api34-arabic / all not tested (not a pass): C12b, C29, C29b, C31
- api34-bigfont / all not tested (not a pass): C12b, C29, C31
- api34-pixel5 / all not tested (not a pass): C12b, C29, C31
- api35-pixel7 / all not tested (not a pass): C12b, C31

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-all-52774632240/…`.
