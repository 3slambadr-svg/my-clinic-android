## Lanes

6 lane job(s): **3 green, 3 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | home | 29 (10) | 1080x1920 420 | en-US | 1.0 | 11 | 10 | 1 | 0 | FAIL | 687.6 |
| api29-pixel2 | money | 29 (10) | 1080x1920 420 | en-US | 1.0 | 14 | 14 | 0 | 0 | PASS | 1111.9 |
| api29-pixel2 | prescription | 29 (10) | 1080x1920 420 | en-US | 1.0 | 8 | 7 | 1 | 0 | FAIL | 695.2 |
| api30-pixel4 | home | 30 (11) | 1080x2280 440 | en-US | 1.0 | 11 | 11 | 0 | 0 | PASS | 810.4 |
| api30-pixel4 | money | 30 (11) | 1080x2280 440 | en-US | 1.0 | 14 | 14 | 0 | 0 | PASS | 1208.4 |
| api30-pixel4 | prescription | 30 (11) | 1080x2280 440 | en-US | 1.0 | 8 | 7 | 1 | 0 | FAIL | 754.6 |

- **api29-pixel2 / home failed**: C10
- **api29-pixel2 / prescription failed**: C19
- **api30-pixel4 / prescription failed**: C19

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-home-52738910481/…`.
