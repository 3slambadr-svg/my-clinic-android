## Lanes

2 lane job(s): **0 green, 2 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 43 | 38 | 4 | 1 | FAIL | 2109.1 |
| api35-pixel7 | all | 35 (15) | 1080x2400 420 | en-US | 1.0 | 43 | 41 | 1 | 1 | FAIL | 1925.5 |

- **api34-small / all failed**: C22, C28, C22r2, C15
- **api35-pixel7 / all failed**: C28
- api34-small / all not tested (not a pass): C12b
- api35-pixel7 / all not tested (not a pass): C12b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api34-small-all-52184809888/…`.
