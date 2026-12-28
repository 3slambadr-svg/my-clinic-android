# gate — ba7d5e526de8924c2b7d52dc9523b526cfe18b49

RUN 52315355195  commit ba7d5e526de8  written 2026-12-28T14:37:08Z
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
