## Lanes

2 lane job(s): **1 green, 1 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api34-pixel5 | money | 34 (14) | 1080x2340 440 | en-US | 1.0 | 14 | 13 | 0 | 1 | PASS | 1443.2 |
| api34-pixel5 | prescription | 34 (14) | 1080x2340 440 | en-US | 1.0 | 8 | 6 | 1 | 1 | FAIL | 918.3 |

- **api34-pixel5 / prescription failed**: C19
- api34-pixel5 / money not tested (not a pass): C31
- api34-pixel5 / prescription not tested (not a pass): C31

Screenshots and the full summary.md for each lane are in its artifact: `lane-api34-pixel5-money-52717434179/…`.
