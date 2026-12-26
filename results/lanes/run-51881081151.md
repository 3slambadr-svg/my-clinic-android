## Lanes

2 lane job(s): **0 green, 2 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | all | 29 (10) | 1080x1920 420 | en-US | 1.0 | 42 | 37 | 3 | 2 | FAIL | 1160.5 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 42 | 30 | 5 | 7 | FAIL | 1367.5 |

- **api29-pixel2 / all failed**: C21e, C12d, C24r2
- **api34-small / all failed**: C24, C20c, C21e, C12d, C24r2
- api29-pixel2 / all not tested (not a pass): C21f, C12b
- api34-small / all not tested (not a pass): C20d, C20e, C20f, C20g, C20h, C21f, C12b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-all-51881081151/…`.
