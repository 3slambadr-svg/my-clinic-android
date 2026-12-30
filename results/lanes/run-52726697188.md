## Lanes

4 lane job(s): **0 green, 2 red, 2 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | home | 29 (10) | 1080x1920 420 | en-US | 1.0 | 11 | 8 | 2 | 1 | FAIL | 682.4 |
| api29-pixel2 | prescription | 29 (10) | 1080x1920 420 | en-US | 1.0 | 8 | 5 | 0 | 3 | NOT-MEASURED | 603.1 |
| api30-pixel4 | home | 30 (11) | 1080x2280 440 | en-US | 1.0 | 11 | 9 | 1 | 1 | FAIL | 899.7 |
| api30-pixel4 | prescription | 30 (11) | 1080x2280 440 | en-US | 1.0 | 8 | 5 | 0 | 3 | NOT-MEASURED | 764.2 |

- **api29-pixel2 / home failed**: C10, C11
- **api30-pixel4 / home failed**: C11
- api29-pixel2 / home not tested (not a pass): C31
- api29-pixel2 / prescription not tested (not a pass): C19, C19b, C31
- api30-pixel4 / home not tested (not a pass): C31
- api30-pixel4 / prescription not tested (not a pass): C19, C19b, C31

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-home-52726697188/…`.
