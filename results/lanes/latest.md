## Lanes

3 lane job(s): **0 green, 2 red, 1 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api34-font2 | all | 34 (14) | 1080x2340 440 | en-US | 2.0 | 46 | 31 | 4 | 11 | FAIL | 1598.9 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 46 | 29 | 6 | 11 | FAIL | 1573.6 |
| lane-api34-small-proof-52316287971 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |

- **api34-font2 / all failed**: C20a, C21e, C28, C15
- **api34-small / all failed**: C22, C20a, C21e, C28, C22r2, C15
- **lane-api34-small-proof-52316287971 /  failed**:  — no lane.json: the lane died before it judged anything
- api34-font2 / all not tested (not a pass): C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21f, C12b, C12c, C12d
- api34-small / all not tested (not a pass): C20b, C20c, C20d, C20e, C20f, C20g, C20h, C21f, C12b, C12c, C12d

Screenshots and the full summary.md for each lane are in its artifact: `lane-api34-font2-all-52316287971/…`.
