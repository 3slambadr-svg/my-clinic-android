## Lanes

6 lane job(s): **4 green, 2 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | home | 29 (10) | 1080x1920 420 | en-US | 1.0 | 11 | 11 | 0 | 0 | PASS | 722.5 |
| api29-pixel2 | money | 29 (10) | 1080x1920 420 | en-US | 1.0 | 14 | 14 | 0 | 0 | PASS | 1077.1 |
| api29-pixel2 | prescription | 29 (10) | 1080x1920 420 | en-US | 1.0 | 8 | 7 | 1 | 0 | FAIL | 667.3 |
| api30-pixel4 | home | 30 (11) | 1080x2280 440 | en-US | 1.0 | 11 | 11 | 0 | 0 | PASS | 814.0 |
| api30-pixel4 | money | 30 (11) | 1080x2280 440 | en-US | 1.0 | 14 | 14 | 0 | 0 | PASS | 1306.0 |
| api30-pixel4 | prescription | 30 (11) | 1080x2280 440 | en-US | 1.0 | 8 | 7 | 1 | 0 | FAIL | 762.6 |

- **api29-pixel2 / prescription failed**: C19
- **api30-pixel4 / prescription failed**: C19

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-home-52774208040/…`.
