## Lanes

3 lane job(s): **0 green, 3 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api30-pixel4 | all | 30 (11) | 1080x2280 440 | en-US | 1.0 | 42 | 38 | 2 | 2 | FAIL | 1329.2 |
| api34-pixel5 | all | 34 (14) | 1080x2340 440 | en-US | 1.0 | 42 | 38 | 2 | 2 | FAIL | 1479.8 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 42 | 38 | 2 | 2 | FAIL | 1622.8 |

- **api30-pixel4 / all failed**: C21e, C12d
- **api34-pixel5 / all failed**: C21e, C12d
- **api34-small / all failed**: C21e, C12d
- api30-pixel4 / all not tested (not a pass): C21f, C12b
- api34-pixel5 / all not tested (not a pass): C21f, C12b
- api34-small / all not tested (not a pass): C21f, C12b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api30-pixel4-all-51771756804/…`.
