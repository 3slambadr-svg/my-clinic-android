## Lanes

2 lane job(s): **0 green, 2 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 43 | 37 | 5 | 1 | FAIL | 2136.3 |
| api35-pixel7 | all | 35 (15) | 1080x2400 420 | en-US | 1.0 | 43 | 40 | 2 | 1 | FAIL | 1941.5 |

- **api34-small / all failed**: C22, C25, C28, C22r2, C15
- **api35-pixel7 / all failed**: C25, C28
- api34-small / all not tested (not a pass): C12b
- api35-pixel7 / all not tested (not a pass): C12b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api34-small-all-52190551439/…`.
