## Lanes

9 lane job(s): **0 green, 3 red, 6 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | home | 29 (10) | 1080x1920 420 | en-US | 1.0 | 11 | 8 | 2 | 1 | FAIL | 723.0 |
| api29-pixel2 | money | 29 (10) | 1080x1920 420 | en-US | 1.0 | 14 | 5 | 1 | 8 | NOT-MEASURED | 594.5 |
| api29-pixel2 | prescription | 29 (10) | 1080x1920 420 | en-US | 1.0 | 8 | 5 | 0 | 3 | NOT-MEASURED | 623.8 |
| api30-pixel4 | home | 30 (11) | 1080x2280 440 | en-US | 1.0 | 11 | 9 | 1 | 1 | FAIL | 888.3 |
| api30-pixel4 | money | 30 (11) | 1080x2280 440 | en-US | 1.0 | 14 | 5 | 1 | 8 | NOT-MEASURED | 780.2 |
| api30-pixel4 | prescription | 30 (11) | 1080x2280 440 | en-US | 1.0 | 8 | 5 | 0 | 3 | NOT-MEASURED | 780.2 |
| api34-pixel5 | home | 34 (14) | 1080x2340 440 | en-US | 1.0 | 11 | 9 | 1 | 1 | FAIL | 999.4 |
| api34-pixel5 | money | 34 (14) | 1080x2340 440 | en-US | 1.0 | 14 | 5 | 1 | 8 | NOT-MEASURED | 892.5 |
| lane-api34-pixel5-prescription-52682545314 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |

- **api29-pixel2 / home failed**: C10, C11
- **api29-pixel2 / money failed**: C20a
- **api30-pixel4 / home failed**: C11
- **api30-pixel4 / money failed**: C20a
- **api34-pixel5 / home failed**: C11
- **api34-pixel5 / money failed**: C20a
- **lane-api34-pixel5-prescription-52682545314 /  failed**:  — no lane.json: the lane died before it judged anything
- api29-pixel2 / home not tested (not a pass): C31
- api29-pixel2 / money not tested (not a pass): C20b, C20c, C20d, C20e, C20f, C20g, C20h, C31
- api29-pixel2 / prescription not tested (not a pass): C19, C19b, C31
- api30-pixel4 / home not tested (not a pass): C31
- api30-pixel4 / money not tested (not a pass): C20b, C20c, C20d, C20e, C20f, C20g, C20h, C31
- api30-pixel4 / prescription not tested (not a pass): C19, C19b, C31
- api34-pixel5 / home not tested (not a pass): C31
- api34-pixel5 / money not tested (not a pass): C20b, C20c, C20d, C20e, C20f, C20g, C20h, C31

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-home-52682545314/…`.
