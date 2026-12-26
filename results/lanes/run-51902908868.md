## Lanes

3 lane job(s): **0 green, 3 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | all | 29 (10) | 1080x1920 420 | en-US | 1.0 | 42 | 39 | 2 | 1 | FAIL | 1168.5 |
| api34-bigfont | all | 34 (14) | 1080x2340 440 | en-US | 1.3 | 42 | 40 | 1 | 1 | FAIL | 1666.5 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 42 | 39 | 2 | 1 | FAIL | 1684.8 |

- **api29-pixel2 / all failed**: C24, C20g
- **api34-bigfont / all failed**: C20g
- **api34-small / all failed**: C20g, C21f
- api29-pixel2 / all not tested (not a pass): C12b
- api34-bigfont / all not tested (not a pass): C12b
- api34-small / all not tested (not a pass): C12b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-all-51902908868/…`.
