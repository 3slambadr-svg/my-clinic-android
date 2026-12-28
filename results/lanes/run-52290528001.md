## Lanes

5 lane job(s): **1 green, 4 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api34-arabic | all | 34 (14) | 1080x2340 440 | ar-EG | 1.0 | 46 | 31 | 2 | 13 | FAIL | 1647.0 |
| api34-font2 | all | 34 (14) | 1080x2340 440 | en-US | 2.0 | 46 | 30 | 5 | 11 | FAIL | 1580.1 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 46 | 29 | 6 | 11 | FAIL | 1494.9 |
| api34-small | proof | 34 (14) | 768x1280 320 | en-US | 1.0 | 6 | 6 | 0 | 0 | PASS | 247.2 |
| api34-small-bigfont | all | 34 (14) | 768x1280 320 | en-US | 1.3 | 46 | 29 | 6 | 11 | FAIL | 1529.2 |

- **api34-arabic / all failed**: C20a, C21e
- **api34-font2 / all failed**: C20a, C21e, C28, C29b, C15
- **api34-small / all failed**: C22, C20a, C21e, C28, C22r2, C15
- **api34-small-bigfont / all failed**: C22, C20a, C21e, C28, C22r2, C15
- api34-arabic / all not tested (not a pass): C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21f, C12b, C12c, C12d, C29, C29b
- api34-font2 / all not tested (not a pass): C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21f, C12b, C12c, C12d
- api34-small / all not tested (not a pass): C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21f, C12b, C12c, C12d
- api34-small-bigfont / all not tested (not a pass): C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21f, C12b, C12c, C12d

Screenshots and the full summary.md for each lane are in its artifact: `lane-api34-arabic-all-52290528001/…`.
