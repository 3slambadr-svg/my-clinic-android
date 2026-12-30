## Lanes

6 lane job(s): **2 green, 4 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | home | 29 (10) | 1080x1920 420 | en-US | 1.0 | 11 | 10 | 1 | 0 | FAIL | 776.9 |
| api29-pixel2 | money | 29 (10) | 1080x1920 420 | en-US | 1.0 | 14 | 14 | 0 | 0 | PASS | 1109.9 |
| api29-pixel2 | prescription | 29 (10) | 1080x1920 420 | en-US | 1.0 | 8 | 7 | 1 | 0 | FAIL | 661.7 |
| api30-pixel4 | home | 30 (11) | 1080x2280 440 | en-US | 1.0 | 11 | 10 | 1 | 0 | FAIL | 846.6 |
| api30-pixel4 | money | 30 (11) | 1080x2280 440 | en-US | 1.0 | 14 | 14 | 0 | 0 | PASS | 1253.0 |
| api30-pixel4 | prescription | 30 (11) | 1080x2280 440 | en-US | 1.0 | 8 | 7 | 1 | 0 | FAIL | 757.3 |

- **api29-pixel2 / home failed**: C10
- **api29-pixel2 / prescription failed**: C19
- **api30-pixel4 / home failed**: C08
- **api30-pixel4 / prescription failed**: C19

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-home-52759559858/…`.
