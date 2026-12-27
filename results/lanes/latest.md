## Lanes

3 lane job(s): **0 green, 3 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api34-bigfont | all | 34 (14) | 1080x2340 440 | en-US | 1.3 | 43 | 37 | 4 | 2 | FAIL | 1951.9 |
| api34-font2 | all | 34 (14) | 1080x2340 440 | en-US | 2.0 | 43 | 36 | 5 | 2 | FAIL | 2118.8 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 43 | 36 | 5 | 2 | FAIL | 2064.1 |

- **api34-bigfont / all failed**: C21e, C28, C29b, C15
- **api34-font2 / all failed**: C20e, C21e, C28, C29b, C15
- **api34-small / all failed**: C22, C21e, C28, C22r2, C15
- api34-bigfont / all not tested (not a pass): C21f, C12b
- api34-font2 / all not tested (not a pass): C21f, C12b
- api34-small / all not tested (not a pass): C21f, C12b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api34-bigfont-all-52171075026/…`.
