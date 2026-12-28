## Lanes

5 lane job(s): **1 green, 4 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api34-arabic | all | 34 (14) | 1080x2340 440 | ar-EG | 1.0 | 46 | 38 | 2 | 6 | FAIL | 2063.5 |
| api34-font2 | all | 34 (14) | 1080x2340 440 | en-US | 2.0 | 46 | 36 | 6 | 4 | FAIL | 2082.7 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 46 | 37 | 5 | 4 | FAIL | 2008.9 |
| api34-small | proof | 34 (14) | 768x1280 320 | en-US | 1.0 | 6 | 6 | 0 | 0 | PASS | 250.4 |
| api34-small-bigfont | all | 34 (14) | 768x1280 320 | en-US | 1.3 | 46 | 35 | 7 | 4 | FAIL | 2109.4 |

- **api34-arabic / all failed**: C21e, C25r2
- **api34-font2 / all failed**: C20e, C21e, C28, C29b, C25r2, C15
- **api34-small / all failed**: C22, C21e, C28, C22r2, C15
- **api34-small-bigfont / all failed**: C22, C20e, C21e, C28, C22r2, C25r2, C15
- api34-arabic / all not tested (not a pass): C21f, C12b, C12c, C12d, C29, C29b
- api34-font2 / all not tested (not a pass): C21f, C12b, C12c, C12d
- api34-small / all not tested (not a pass): C21f, C12b, C12c, C12d
- api34-small-bigfont / all not tested (not a pass): C21f, C12b, C12c, C12d

Screenshots and the full summary.md for each lane are in its artifact: `lane-api34-arabic-all-52187260525/…`.
