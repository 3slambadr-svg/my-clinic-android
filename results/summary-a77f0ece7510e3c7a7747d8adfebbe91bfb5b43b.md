# gate — a77f0ece7510e3c7a7747d8adfebbe91bfb5b43b

RUN 52315068881  commit a77f0ece7510  written 2026-12-28T14:37:05Z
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
