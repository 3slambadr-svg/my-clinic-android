## Lanes

2 lane job(s): **1 green, 1 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 42 | 41 | 0 | 1 | PASS | 1712.3 |
| api34-small-bigfont | all | 34 (14) | 768x1280 320 | en-US | 1.3 | 42 | 38 | 3 | 1 | FAIL | 1849.9 |

- **api34-small-bigfont / all failed**: C20e, C20g, C12d
- api34-small / all not tested (not a pass): C12b
- api34-small-bigfont / all not tested (not a pass): C12b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api34-small-all-51939814547/…`.
