## Lanes

9 lane job(s): **0 green, 3 red, 6 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api34-arabic | all | 34 (14) | 1080x2340 440 | ar-EG | 1.0 | 44 | 35 | 4 | 5 | FAIL | 3269.8 |
| api34-pixel5 | all | 34 (14) | 1080x2340 440 | en-US | 1.0 | 44 | 36 | 4 | 4 | FAIL | 3226.5 |
| api35-pixel7 | all | 35 (15) | 1080x2400 420 | en-US | 1.0 | 44 | 32 | 3 | 9 | FAIL | 2610.6 |
| lane-api29-pixel2-all-52544678978 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |
| lane-api30-pixel4-all-52544678978 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |
| lane-api34-bigfont-all-52544678978 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |
| lane-api34-font2-all-52544678978 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |
| lane-api34-small-all-52544678978 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |
| lane-api34-small-card-all-52544678978 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |

- **api34-arabic / all failed**: C20d, C20f, C21e, C09r2
- **api34-pixel5 / all failed**: C20d, C20f, C21e, C09r2
- **api35-pixel7 / all failed**: C20b, C21e, C09r2
- **lane-api29-pixel2-all-52544678978 /  failed**:  — no lane.json: the lane died before it judged anything
- **lane-api30-pixel4-all-52544678978 /  failed**:  — no lane.json: the lane died before it judged anything
- **lane-api34-bigfont-all-52544678978 /  failed**:  — no lane.json: the lane died before it judged anything
- **lane-api34-font2-all-52544678978 /  failed**:  — no lane.json: the lane died before it judged anything
- **lane-api34-small-all-52544678978 /  failed**:  — no lane.json: the lane died before it judged anything
- **lane-api34-small-card-all-52544678978 /  failed**:  — no lane.json: the lane died before it judged anything
- api34-arabic / all not tested (not a pass): C21f, C12b, C29, C29b, C31
- api34-pixel5 / all not tested (not a pass): C21f, C12b, C29, C31
- api35-pixel7 / all not tested (not a pass): C20c, C20d, C20e, C20f, C20g, C20h, C21f, C12b, C31

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-all-52544678978/…`.
