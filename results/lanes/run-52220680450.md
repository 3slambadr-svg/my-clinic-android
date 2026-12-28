## Lanes

2 lane job(s): **0 green, 2 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 43 | 7 | 16 | 20 | FAIL | 1750.2 |
| api35-pixel7 | all | 35 (15) | 1080x2400 420 | en-US | 1.0 | 43 | 8 | 15 | 20 | FAIL | 2932.7 |

- **api34-small / all failed**: C09, C10, C11, C22, C23, C24, C25, C17, C20a, C09r2, C10r2, C11r2, C22r2, C23r2, C24r2, C25r2
- **api35-pixel7 / all failed**: C09, C11, C22, C23, C24, C25, C17, C20a, C09r2, C10r2, C11r2, C22r2, C23r2, C24r2, C25r2
- api34-small / all not tested (not a pass): C19, C19b, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21a, C21b, C21c, C21d, C21e, C21f, C12b, C12e, C28, C29, C29b
- api35-pixel7 / all not tested (not a pass): C19, C19b, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21a, C21b, C21c, C21d, C21e, C21f, C12b, C12e, C28, C29, C29b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api34-small-all-52220680450/…`.
