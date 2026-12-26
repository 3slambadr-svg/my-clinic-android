## Lanes

3 lane job(s): **1 green, 2 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | all | 29 (10) | 1080x1920 420 | en-US | 1.0 | 42 | 39 | 2 | 1 | FAIL | 1223.3 |
| api34-bigfont | all | 34 (14) | 1080x2340 440 | en-US | 1.3 | 42 | 41 | 0 | 1 | PASS | 1603.5 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 42 | 40 | 1 | 1 | FAIL | 1825.4 |

- **api29-pixel2 / all failed**: C24, C12d
- **api34-small / all failed**: C12d
- api29-pixel2 / all not tested (not a pass): C12b
- api34-bigfont / all not tested (not a pass): C12b
- api34-small / all not tested (not a pass): C12b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-all-51911722995/…`.
