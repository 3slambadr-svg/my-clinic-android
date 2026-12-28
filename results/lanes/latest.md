## Lanes

2 lane job(s): **0 green, 2 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 43 | 19 | 4 | 20 | FAIL | 2358.5 |
| api34-small-card | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 43 | 19 | 4 | 20 | FAIL | 2495.8 |

- **api34-small / all failed**: C11, C17, C20a, C11r2
- **api34-small-card / all failed**: C11, C17, C20a, C11r2
- api34-small / all not tested (not a pass): C19, C19b, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21a, C21b, C21c, C21d, C21e, C21f, C12b, C12e, C28, C29, C29b
- api34-small-card / all not tested (not a pass): C19, C19b, C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21a, C21b, C21c, C21d, C21e, C21f, C12b, C12e, C28, C29, C29b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api34-small-all-52283751626/…`.
