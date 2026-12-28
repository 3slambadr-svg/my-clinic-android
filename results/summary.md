# gate — 38989a669003dc20a2b36e83432e29ebfe0dd09b

RUN 52290681259  commit 38989a669003  written 2026-12-28T12:11:25Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: 484 tests, 5 failed, 0 skipped, 78 result files
- device tests: not measured — no device lane ran in this run
- static gates: 25 PASS, 0 FAIL, 2 not applicable

## red

- unit com.drbadr.myclinic.CheckoutFollowUpTest.an empty box writes nothing and leaves the open follow-up alone
- unit com.drbadr.myclinic.CheckoutFollowUpTest.a typed date with no open follow-up writes a new one tied to the booking
- unit com.drbadr.myclinic.CheckoutFollowUpTest.the clear button cancels the open follow-up instead of deleting it
- unit com.drbadr.myclinic.CheckoutFollowUpTest.an empty box with no open follow-up writes nothing at all
- unit com.drbadr.myclinic.FollowupAttendTest.attending closes the same follow-up and leaves its date alone
