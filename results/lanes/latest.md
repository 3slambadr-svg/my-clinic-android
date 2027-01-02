## Lanes

2 lane job(s): **1 green, 1 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api34-bigfont | all | 34 (14) | 1080x2340 440 | en-US | 1.3 | 43 | 41 | 0 | 2 | PASS | 2912.9 |
| api34-pixel5 | all | 34 (14) | 1080x2340 440 | en-US | 1.0 | 43 | 40 | 1 | 2 | FAIL | 3318.2 |

- **api34-pixel5 / all failed**: C08
- api34-bigfont / all not tested (not a pass): C32, C31
- api34-pixel5 / all not tested (not a pass): C32, C31

Screenshots and the full summary.md for each lane are in its artifact: `lane-api34-bigfont-all-53305809353/…`.
