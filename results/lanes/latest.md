## Lanes

6 lane job(s): **0 green, 6 red, 0 with no verdict**.

| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |
|---|---|---|---|---|---|---|---|---|---|---|---|
| api29-pixel2 | all | 29 (10) | 1080x1920 420 | en-US | 1.0 | 51 | 45 | 3 | 3 | FAIL | 1330.3 |
| api34-arabic | all | 34 (14) | 1080x2340 440 | ar-EG | 1.0 | 51 | 47 | 2 | 2 | FAIL | 1905.7 |
| api34-bigfont | all | 34 (14) | 1080x2340 440 | en-US | 1.3 | 51 | 46 | 2 | 3 | FAIL | 1709.3 |
| api34-pixel5 | all | 34 (14) | 1080x2340 440 | en-US | 1.0 | 51 | 48 | 1 | 2 | FAIL | 1714.2 |
| api34-small | all | 34 (14) | 768x1280 320 | en-US | 1.0 | 51 | 37 | 6 | 8 | FAIL | 1565.3 |
| api35-pixel7 | all | 35 (15) | 1080x2400 420 | en-US | 1.0 | 51 | 48 | 1 | 2 | FAIL | 1706.4 |

- **api29-pixel2 / all failed**: C26h, C21e, C12d
- **api34-arabic / all failed**: C19b, C26h
- **api34-bigfont / all failed**: C26h, C21e
- **api34-pixel5 / all failed**: C26h
- **api34-small / all failed**: C24, C20c, C26h, C21e, C12d, C24r2
- **api35-pixel7 / all failed**: C26h
- api29-pixel2 / all not tested (not a pass): C26i, C21f, C12b
- api34-arabic / all not tested (not a pass): C26i, C12b
- api34-bigfont / all not tested (not a pass): C26i, C21f, C12b
- api34-pixel5 / all not tested (not a pass): C26i, C12b
- api34-small / all not tested (not a pass): C20d, C20e, C20f, C20g, C20h, C26i, C21f, C12b
- api35-pixel7 / all not tested (not a pass): C26i, C12b

Screenshots and the full summary.md for each lane are in its artifact: `lane-api29-pixel2-all-51730715987/…`.
