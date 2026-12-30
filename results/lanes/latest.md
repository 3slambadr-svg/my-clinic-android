## Lanes

9 lane job(s): **4 green, 3 red, 2 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | home | 29 (10) | 1080x1920 420 | en-US | 1.0 | 11 | 10 | 1 | 0 | FAIL | 699.9 |
| api29-pixel2 | money | 29 (10) | 1080x1920 420 | en-US | 1.0 | 14 | 14 | 0 | 0 | PASS | 1061.7 |
| api29-pixel2 | prescription | 29 (10) | 1080x1920 420 | en-US | 1.0 | 8 | 7 | 1 | 0 | FAIL | 668.4 |
| api30-pixel4 | home | 30 (11) | 1080x2280 440 | en-US | 1.0 | 11 | 11 | 0 | 0 | PASS | 810.1 |
| api30-pixel4 | money | 30 (11) | 1080x2280 440 | en-US | 1.0 | 14 | 14 | 0 | 0 | PASS | 1240.7 |
| api30-pixel4 | prescription | 30 (11) | 1080x2280 440 | en-US | 1.0 | 8 | 7 | 1 | 0 | FAIL | 749.7 |
| api34-pixel5 | home | 34 (14) | 1080x2340 440 | en-US | 1.0 | 11 | 10 | 0 | 1 | PASS | 929.9 |
| lane-api34-pixel5-money-52696549623 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |
| lane-api34-pixel5-prescription-52696549623 |  | () |  |  |  |  | 0 | 0 | 0 | NO VERDICT |  |

- **api29-pixel2 / home failed**: C10
- **api29-pixel2 / prescription failed**: C19
- **api30-pixel4 / prescription failed**: C19
- **lane-api34-pixel5-money-52696549623 /  failed**:  — no lane.json: the lane died before it judged anything
- **lane-api34-pixel5-prescription-52696549623 /  failed**:  — no lane.json: the lane died before it judged anything
- api34-pixel5 / home not tested (not a pass): C31

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-home-52696549623/…`.
