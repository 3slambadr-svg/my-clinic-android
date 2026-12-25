## Lanes

3 lane job(s): **2 green, 1 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api30-pixel4 | all | 30 (11) | 1080x2280 440 | en-US | 1.0 | 42 | 41 | 0 | 1 | PASS | 1341.9 |
| api34-pixel5 | all | 34 (14) | 1080x2340 440 | en-US | 1.0 | 42 | 41 | 0 | 1 | PASS | 1514.6 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 42 | 38 | 2 | 2 | FAIL | 1669.0 |

- **api34-small / all failed**: C21e, C12d
- api30-pixel4 / all not tested (not a pass): C12b
- api34-pixel5 / all not tested (not a pass): C12b
- api34-small / all not tested (not a pass): C21f, C12b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api30-pixel4-all-51773793305/…`.
