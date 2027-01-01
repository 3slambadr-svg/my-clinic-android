package com.drbadr.myclinic.core

/**
 * مولّد QR جوه التطبيق — من غير مكتبة ومن غير نت.
 *
 * الدكتور طلب (٣٠/١٢) رمز في الإعدادات يفتح لينك آخر نسخة. الرمز بيتولّد من **ثابت
 * في الكود** ([DownloadLink.URL]) عشان يشتغل أوفلاين؛ لو اللينك اتغير بيتغيّر الثابت
 * والرمز بيتولّد من نفسه، مفيش صورة محفوظة تتصلّح بإيد.
 *
 * المواصفات: بايت مود (UTF-8)، تصحيح خطأ **M**، والإصدار بيتختار أصغر إصدار بيسع
 * النص. المصفوفة اللي بترجع `true` = مربع أسود.
 *
 * **إزاي اتأكدنا إنه صح:** نفس الخوارزمية اتكتبت في سكريبت خارجي واتقارنت خلية
 * بخلية مع مولّد QR معروف على نفس النص لكل قناع من التمانية — طلعت مطابقة ١٠٠٪،
 * والقناع اللي بيتختار بالعقوبات هو نفسه اللي المولّد المعروف بيختاره. والتست
 * `QrCodeTest` بيثبت المصفوفة الناتجة خلية بخلية على المصفوفة المرجعية دي.
 */
object QrCode {

    /** تصحيح الخطأ M: (عدد كلمات التصحيح لكل بلوك، [(عدد البلوكات، كلمات البيانات)]). */
    private val EC_M: Map<Int, Pair<Int, List<Pair<Int, Int>>>> = mapOf(
        1 to (10 to listOf(1 to 16)),
        2 to (16 to listOf(1 to 28)),
        3 to (26 to listOf(1 to 44)),
        4 to (18 to listOf(2 to 32)),
        5 to (26 to listOf(2 to 43)),
        6 to (18 to listOf(4 to 27)),
        7 to (20 to listOf(4 to 31)),
        8 to (24 to listOf(2 to 38, 2 to 39)),
        9 to (30 to listOf(3 to 36, 2 to 37)),
        10 to (18 to listOf(4 to 43, 1 to 44))
    )

    private val ALIGN: Map<Int, List<Int>> = mapOf(
        1 to listOf(),
        2 to listOf(6, 18),
        3 to listOf(6, 22),
        4 to listOf(6, 26),
        5 to listOf(6, 30),
        6 to listOf(6, 34),
        7 to listOf(6, 22, 38),
        8 to listOf(6, 24, 42),
        9 to listOf(6, 26, 46),
        10 to listOf(6, 28, 50)
    )

    private val EXP = IntArray(512)
    private val LOG = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            EXP[i] = x
            LOG[x] = i
            x = x shl 1
            if (x and 0x100 != 0) x = x xor 0x11D
        }
        for (i in 255 until 512) EXP[i] = EXP[i - 255]
    }

    private fun mul(a: Int, b: Int): Int = if (a == 0 || b == 0) 0 else EXP[LOG[a] + LOG[b]]

    private fun generator(n: Int): IntArray {
        var g = intArrayOf(1)
        for (i in 0 until n) {
            val ng = IntArray(g.size + 1)
            for (j in g.indices) {
                ng[j] = ng[j] xor g[j]
                ng[j + 1] = ng[j + 1] xor mul(g[j], EXP[i])
            }
            g = ng
        }
        return g
    }

    private fun rsEncode(data: IntArray, ecLen: Int): IntArray {
        val g = generator(ecLen)
        val res = IntArray(data.size + ecLen)
        data.copyInto(res)
        for (i in data.indices) {
            val coef = res[i]
            if (coef != 0) {
                for (j in g.indices) res[i + j] = res[i + j] xor mul(g[j], coef)
            }
        }
        return res.copyOfRange(data.size, res.size)
    }

    private fun countBits(version: Int) = if (version < 10) 8 else 16

    private fun dataCodewords(version: Int): Int = EC_M.getValue(version).second.sumOf { it.first * it.second }

    private fun capacityBytes(version: Int): Int =
        (dataCodewords(version) * 8 - 4 - countBits(version)) / 8

    private fun pickVersion(n: Int): Int {
        for (v in EC_M.keys.sorted()) if (capacityBytes(v) >= n) return v
        throw IllegalArgumentException("النص أطول من أكبر إصدار بيدعمه المولّد")
    }

    private fun dataCodewords(payload: ByteArray, version: Int): IntArray {
        val total = dataCodewords(version)
        val bits = ArrayList<Int>(total * 8)

        fun put(value: Int, n: Int) {
            for (i in n - 1 downTo 0) bits.add((value shr i) and 1)
        }

        put(0b0100, 4)
        put(payload.size, countBits(version))
        for (b in payload) put(b.toInt() and 0xFF, 8)
        val cap = total * 8
        require(bits.size <= cap) { "النص مش داخل في الإصدار" }
        put(0, minOf(4, cap - bits.size))
        while (bits.size % 8 != 0) bits.add(0)
        val out = IntArray(bits.size / 8)
        for (i in out.indices) {
            var v = 0
            for (j in 0 until 8) v = (v shl 1) or bits[i * 8 + j]
            out[i] = v
        }
        val padded = IntArray(total)
        out.copyInto(padded, 0, 0, minOf(out.size, total))
        var k = 0
        for (i in out.size until total) {
            padded[i] = if (k % 2 == 0) 0xEC else 0x11
            k++
        }
        return padded
    }

    private fun interleave(data: IntArray, version: Int): IntArray {
        val (ecPerBlock, groups) = EC_M.getValue(version)
        val blocks = ArrayList<IntArray>()
        val ecBlocks = ArrayList<IntArray>()
        var pos = 0
        for ((count, dlen) in groups) {
            repeat(count) {
                val chunk = data.copyOfRange(pos, pos + dlen)
                pos += dlen
                blocks.add(chunk)
                ecBlocks.add(rsEncode(chunk, ecPerBlock))
            }
        }
        val out = ArrayList<Int>()
        val maxD = blocks.maxOf { it.size }
        for (i in 0 until maxD) for (b in blocks) if (i < b.size) out.add(b[i])
        for (i in 0 until ecPerBlock) for (b in ecBlocks) out.add(b[i])
        return out.toIntArray()
    }

    /** المصفوفة النهائية: `true` = مربع أسود. */
    fun encode(text: String): Array<BooleanArray> {
        val payload = text.toByteArray(Charsets.UTF_8)
        val version = pickVersion(payload.size)
        val bits = ArrayList<Int>()
        for (b in interleave(dataCodewords(payload, version), version)) {
            for (i in 7 downTo 0) bits.add((b shr i) and 1)
        }
        val size = 17 + 4 * version

        var best: Array<BooleanArray>? = null
        var bestScore = Int.MAX_VALUE
        for (mask in 0..7) {
            val m = Array(size) { arrayOfNulls<Boolean>(size) }
            placeFunctionPatterns(m, version)
            val reserved = Array(size) { r -> BooleanArray(size) { c -> m[r][c] != null } }
            placeData(m, bits, version)
            applyMask(m, mask, reserved)
            placeFormat(m, mask)
            m[size - 8][8] = true
            val matrix = Array(size) { r -> BooleanArray(size) { c -> m[r][c] == true } }
            val score = penalty(matrix)
            if (score < bestScore) {
                bestScore = score
                best = matrix
            }
        }
        return best!!
    }

    private fun placeFunctionPatterns(m: Array<Array<Boolean?>>, version: Int) {
        val size = m.size

        fun finder(r0: Int, c0: Int) {
            for (r in -1..7) for (c in -1..7) {
                val rr = r0 + r
                val cc = c0 + c
                if (rr in 0 until size && cc in 0 until size) {
                    val inside = r in 0..6 && c in 0..6
                    val border = r == 0 || r == 6 || c == 0 || c == 6
                    val core = r in 2..4 && c in 2..4
                    m[rr][cc] = inside && (border || core)
                }
            }
        }

        finder(0, 0)
        finder(0, size - 7)
        finder(size - 7, 0)
        for (i in 8 until size - 8) {
            m[6][i] = i % 2 == 0
            m[i][6] = i % 2 == 0
        }
        val centers = ALIGN.getValue(version)
        if (centers.isNotEmpty()) {
            val last = centers.last()
            for (r in centers) for (c in centers) {
                if ((r == 6 && c == 6) || (r == 6 && c == last) || (r == last && c == 6)) continue
                for (dr in -2..2) for (dc in -2..2) {
                    val rr = r + dr
                    val cc = c + dc
                    if (rr in 0 until size && cc in 0 until size && m[rr][cc] == null) {
                        m[rr][cc] = maxOf(kotlin.math.abs(dr), kotlin.math.abs(dc)) != 1
                    }
                }
            }
        }
        m[size - 8][8] = true
        for (i in 0..8) {
            if (m[8][i] == null) m[8][i] = false
            if (m[i][8] == null) m[i][8] = false
        }
        for (i in 0 until 8) {
            m[8][size - 1 - i] = false
            m[size - 1 - i][8] = false
        }
    }

    private fun placeData(m: Array<Array<Boolean?>>, bits: List<Int>, version: Int) {
        val size = m.size
        var i = 0
        var right = size - 1
        var upward = true
        while (right >= 1) {
            if (right == 6) right = 5
            val rows = if (upward) (size - 1 downTo 0) else (0 until size)
            for (r in rows) {
                for (c in intArrayOf(right, right - 1)) {
                    if (m[r][c] == null) {
                        val bit = if (i < bits.size) bits[i] else 0
                        i++
                        m[r][c] = bit == 1
                    }
                }
            }
            upward = !upward
            right -= 2
        }
    }

    private fun maskBit(mask: Int, r: Int, c: Int): Boolean = when (mask) {
        0 -> (r + c) % 2 == 0
        1 -> r % 2 == 0
        2 -> c % 3 == 0
        3 -> (r + c) % 3 == 0
        4 -> (r / 2 + c / 3) % 2 == 0
        5 -> (r * c) % 2 + (r * c) % 3 == 0
        6 -> ((r * c) % 2 + (r * c) % 3) % 2 == 0
        else -> ((r + c) % 2 + (r * c) % 3) % 2 == 0
    }

    private fun applyMask(m: Array<Array<Boolean?>>, mask: Int, reserved: Array<BooleanArray>) {
        for (r in m.indices) for (c in m.indices) {
            if (!reserved[r][c] && maskBit(mask, r, c)) m[r][c] = m[r][c] != true
        }
    }

    private fun formatBits(mask: Int): IntArray {
        val data = (0b00 shl 3) or mask // مستوى M
        var rem = data shl 10
        for (i in 4 downTo 0) {
            if (rem and (1 shl (i + 10)) != 0) rem = rem xor (0x537 shl i)
        }
        val bits = ((data shl 10) or rem) xor 0x5412
        return IntArray(15) { i -> (bits shr (14 - i)) and 1 }
    }

    private fun placeFormat(m: Array<Array<Boolean?>>, mask: Int) {
        val size = m.size
        val f = formatBits(mask)
        for (i in 0 until 6) m[8][i] = f[i] == 1
        m[8][7] = f[6] == 1
        m[8][8] = f[7] == 1
        m[7][8] = f[8] == 1
        for (i in 9..14) m[14 - i][8] = f[i] == 1
        for (i in 0 until 7) m[size - 1 - i][8] = f[i] == 1
        for (i in 7..14) m[8][size - 15 + i] = f[i] == 1
    }

    private fun penalty(m: Array<BooleanArray>): Int {
        val size = m.size
        var score = 0
        val lines = ArrayList<BooleanArray>(size * 2)
        for (r in 0 until size) lines.add(m[r])
        for (c in 0 until size) lines.add(BooleanArray(size) { r -> m[r][c] })

        for (line in lines) {
            var run = 1
            for (i in 1 until size) {
                if (line[i] == line[i - 1]) run++ else {
                    if (run >= 5) score += run - 2
                    run = 1
                }
            }
            if (run >= 5) score += run - 2
        }
        for (r in 0 until size - 1) for (c in 0 until size - 1) {
            val v = m[r][c]
            if (v == m[r][c + 1] && v == m[r + 1][c] && v == m[r + 1][c + 1]) score += 3
        }
        val pat1 = booleanArrayOf(true, false, true, true, true, false, true, false, false, false, false)
        val pat2 = booleanArrayOf(false, false, false, false, true, false, true, true, true, false, true)
        for (line in lines) for (i in 0..size - 11) {
            var same1 = true
            var same2 = true
            for (k in 0 until 11) {
                if (line[i + k] != pat1[k]) same1 = false
                if (line[i + k] != pat2[k]) same2 = false
            }
            if (same1 || same2) score += 40
        }
        var dark = 0
        for (row in m) for (v in row) if (v) dark++
        val pct = dark * 100 / (size * size)
        score += 10 * (kotlin.math.abs(pct - 50) / 5)
        return score
    }
}
