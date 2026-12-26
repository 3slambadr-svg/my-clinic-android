## Lanes

3 lane job(s): **0 green, 3 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | all | 29 (10) | 1080x1920 420 | en-US | 1.0 | 42 | 37 | 3 | 2 | FAIL | 1181.8 |
| api34-bigfont | all | 34 (14) | 1080x2340 440 | en-US | 1.3 | 42 | 38 | 2 | 2 | FAIL | 1635.8 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 42 | 35 | 5 | 2 | FAIL | 1712.3 |

- **api29-pixel2 / all failed**: C20g, C21e, C12d
- **api34-bigfont / all failed**: C20g, C21e
- **api34-small / all failed**: C24, C20g, C21e, C12d, C24r2
- api29-pixel2 / all not tested (not a pass): C21f, C12b
- api34-bigfont / all not tested (not a pass): C21f, C12b
- api34-small / all not tested (not a pass): C21f, C12b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-all-51889436247/…`.
