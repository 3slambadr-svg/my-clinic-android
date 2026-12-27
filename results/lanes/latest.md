## Lanes

10 lane job(s): **1 green, 5 red, 4 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | all | 29 (10) | 1080x1920 420 | en-US | 1.0 | 46 | 38 | 3 | 5 | FAIL | 1446.9 |
| api30-pixel4 | all | 30 (11) | 1080x2280 440 | en-US | 1.0 | 46 | 39 | 2 | 5 | FAIL | 1721.9 |
| api34-arabic | all | 34 (14) | 1080x2340 440 | ar-EG | 1.0 | 46 | 39 | 1 | 6 | FAIL | 1988.3 |
| api34-pixel5 | all | 34 (14) | 1080x2340 440 | en-US | 1.0 | 46 | 39 | 3 | 4 | FAIL | 1806.8 |
| api34-small | proof | 34 (14) | 768x1280 320 | en-US | 1.0 | 6 | 6 | 0 | 0 | PASS | 235.8 |
| api35-pixel7 | all | 35 (15) | 1080x2400 420 | en-US | 1.0 | 46 | 40 | 2 | 4 | FAIL | 1915.3 |
| lane-api34-bigfont-all-52131972658 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |
| lane-api34-font2-all-52131972658 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |
| lane-api34-small-all-52131972658 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |
| lane-api34-small-bigfont-all-52131972658 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |

- **api29-pixel2 / all failed**: C21e, C28, C24r2
- **api30-pixel4 / all failed**: C21e, C15
- **api34-arabic / all failed**: C21e
- **api34-pixel5 / all failed**: C21e, C28, C15
- **api35-pixel7 / all failed**: C21e, C28
- **lane-api34-bigfont-all-52131972658 /  failed**:  — no lane.json: the lane died before it judged anything
- **lane-api34-font2-all-52131972658 /  failed**:  — no lane.json: the lane died before it judged anything
- **lane-api34-small-all-52131972658 /  failed**:  — no lane.json: the lane died before it judged anything
- **lane-api34-small-bigfont-all-52131972658 /  failed**:  — no lane.json: the lane died before it judged anything
- api29-pixel2 / all not tested (not a pass): C21f, C12b, C12c, C12d, C29b
- api30-pixel4 / all not tested (not a pass): C21f, C12b, C12c, C12d, C28
- api34-arabic / all not tested (not a pass): C21f, C12b, C12c, C12d, C29, C29b
- api34-pixel5 / all not tested (not a pass): C21f, C12b, C12c, C12d
- api35-pixel7 / all not tested (not a pass): C21f, C12b, C12c, C12d

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-all-52131972658/…`.
