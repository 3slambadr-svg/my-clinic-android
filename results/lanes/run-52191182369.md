## Lanes

3 lane job(s): **0 green, 3 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api34-arabic | all | 34 (14) | 1080x2340 440 | ar-EG | 1.0 | 43 | 40 | 0 | 3 | FAIL | 1928.8 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 43 | 38 | 4 | 1 | FAIL | 2053.6 |
| api35-pixel7 | all | 35 (15) | 1080x2400 420 | en-US | 1.0 | 43 | 41 | 1 | 1 | FAIL | 1888.9 |

- **api34-small / all failed**: C22, C28, C22r2, C15
- **api35-pixel7 / all failed**: C28
- api34-arabic / all not tested (not a pass): C12b, C29, C29b
- api34-small / all not tested (not a pass): C12b
- api35-pixel7 / all not tested (not a pass): C12b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api34-arabic-all-52191182369/…`.
