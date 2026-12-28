# gate — bf74d4c7a42b1d7b56eae7b6c22e7e8b7b139070

RUN 52313407270  commit bf74d4c7a42b  written 2026-12-28T14:26:00Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: 484 tests, 4 failed, 0 skipped, 78 result files
- device tests: not measured — no device lane ran in this run
- static gates: 25 PASS, 0 FAIL, 2 not applicable

## red

- unit com.drbadr.myclinic.BookingDocOracleTest.a booking whose gross was not stored still settles right
- unit com.drbadr.myclinic.BookingDocOracleTest.a discounted booking is settled at 500 gross and 400 net by the page
- unit com.drbadr.myclinic.BookingDocOracleTest.a booking without a discount is unchanged
- unit com.drbadr.myclinic.BookingDocOracleTest.a follow-up booking with no price does not invent money
