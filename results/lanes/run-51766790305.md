## Lanes

3 lane job(s): **2 green, 1 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api30-pixel4 | all | 30 (11) | 1080x2280 440 | en-US | 1.0 | 28 | 24 | 3 | 1 | FAIL | 720.7 |
| api34-pixel5 | all | 34 (14) | 1080x2340 440 | en-US | 1.0 | 28 | 27 | 0 | 1 | PASS | 861.7 |
| api35-pixel7 | all | 35 (15) | 1080x2400 420 | en-US | 1.0 | 28 | 27 | 0 | 1 | PASS | 810.5 |

- **api30-pixel4 / all failed**: C11, C11r2, C14
- api30-pixel4 / all not tested (not a pass): C12b
- api34-pixel5 / all not tested (not a pass): C12b
- api35-pixel7 / all not tested (not a pass): C12b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api30-pixel4-all-51766790305/…`.
