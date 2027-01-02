## Lanes

2 lane job(s): **0 green, 2 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api34-bigfont | all | 34 (14) | 1080x2340 440 | en-US | 1.3 | 43 | 40 | 1 | 2 | FAIL | 4185.6 |
| api34-pixel5 | all | 34 (14) | 1080x2340 440 | en-US | 1.0 | 43 | 33 | 1 | 9 | FAIL | 3009.9 |

- **api34-bigfont / all failed**: C08
- **api34-pixel5 / all failed**: C20a
- api34-bigfont / all not tested (not a pass): C32, C31
- api34-pixel5 / all not tested (not a pass): C20b, C20c, C20d, C20e, C20f, C20g, C20h, C32, C31

Screenshots and the full summary.md for each lane are in its artifact: `lane-api34-bigfont-all-53291070950/…`.
