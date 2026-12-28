package com.drbadr.myclinic.stress

/**
 * سقف العدّة نفسها، مش حكم على التطبيق.
 *
 * `rule.waitUntil` بترمي `ComposeTimeoutException` برسالة واحدة: «Condition still not
 * satisfied after 15000 ms» — من غير سطر واحد يقول الشاشة كانت إيه، ولا أي انتظار من
 * الخمسة هو اللي فشل. ده اللي خلّى تشغيل 52329306533 على api34-small يبان «تذبذب في
 * التطبيق» وفيه واحد فشل على شاشة المرضى وواحد على الحجوزات.
 *
 * النوع ده اسمه في `gate/test_split.py` **timeout** مش assertion، لأنه سقف عدّة: الفشل
 * بيقول إن القياس ماحصلش، مش إن التطبيق غلط. والفرق بينهم في الرسالة بس — فبنكتب
 * الرسالة بنفسنا: الشرط اللي فشل، والسقف، واللي كان على الشاشة في آخر لحظة.
 */
class HarnessTimeout(message: String) : AssertionError(message)
