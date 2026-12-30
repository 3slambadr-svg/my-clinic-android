## Lanes

9 lane job(s): **5 green, 4 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | home | 29 (10) | 1080x1920 420 | en-US | 1.0 | 11 | 10 | 1 | 0 | FAIL | 740.3 |
| api29-pixel2 | money | 29 (10) | 1080x1920 420 | en-US | 1.0 | 14 | 14 | 0 | 0 | PASS | 1068.9 |
| api29-pixel2 | prescription | 29 (10) | 1080x1920 420 | en-US | 1.0 | 8 | 7 | 1 | 0 | FAIL | 686.6 |
| api30-pixel4 | home | 30 (11) | 1080x2280 440 | en-US | 1.0 | 11 | 11 | 0 | 0 | PASS | 819.2 |
| api30-pixel4 | money | 30 (11) | 1080x2280 440 | en-US | 1.0 | 14 | 14 | 0 | 0 | PASS | 1243.7 |
| api30-pixel4 | prescription | 30 (11) | 1080x2280 440 | en-US | 1.0 | 8 | 7 | 1 | 0 | FAIL | 738.7 |
| api34-pixel5 | home | 34 (14) | 1080x2340 440 | en-US | 1.0 | 11 | 10 | 0 | 1 | PASS | 979.6 |
| api34-pixel5 | money | 34 (14) | 1080x2340 440 | en-US | 1.0 | 14 | 13 | 0 | 1 | PASS | 1428.0 |
| api34-pixel5 | prescription | 34 (14) | 1080x2340 440 | en-US | 1.0 | 8 | 6 | 1 | 1 | FAIL | 869.2 |

- **api29-pixel2 / home failed**: C10
- **api29-pixel2 / prescription failed**: C19
- **api30-pixel4 / prescription failed**: C19
- **api34-pixel5 / prescription failed**: C19
- api34-pixel5 / home not tested (not a pass): C31
- api34-pixel5 / money not tested (not a pass): C31
- api34-pixel5 / prescription not tested (not a pass): C31

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-home-52682541960/…`.
