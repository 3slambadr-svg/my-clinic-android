## Lanes

6 lane job(s): **2 green, 4 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | all | 29 (10) | 1080x1920 420 | en-US | 1.0 | 42 | 40 | 1 | 1 | FAIL | 1240.8 |
| api34-arabic | all | 34 (14) | 1080x2340 440 | ar-EG | 1.0 | 42 | 40 | 1 | 1 | FAIL | 1652.2 |
| api34-bigfont | all | 34 (14) | 1080x2340 440 | en-US | 1.3 | 42 | 41 | 0 | 1 | PASS | 1622.3 |
| api34-pixel5 | all | 34 (14) | 1080x2340 440 | en-US | 1.0 | 42 | 41 | 0 | 1 | PASS | 1566.1 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 42 | 40 | 1 | 1 | FAIL | 1699.8 |
| api34-small-bigfont | all | 34 (14) | 768x1280 320 | en-US | 1.3 | 42 | 38 | 3 | 1 | FAIL | 1623.2 |

- **api29-pixel2 / all failed**: C24r2
- **api34-arabic / all failed**: C19b
- **api34-small / all failed**: C21f
- **api34-small-bigfont / all failed**: C20e, C20g, C12d
- api29-pixel2 / all not tested (not a pass): C12b
- api34-arabic / all not tested (not a pass): C12b
- api34-bigfont / all not tested (not a pass): C12b
- api34-pixel5 / all not tested (not a pass): C12b
- api34-small / all not tested (not a pass): C12b
- api34-small-bigfont / all not tested (not a pass): C12b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-all-51941713487/…`.
