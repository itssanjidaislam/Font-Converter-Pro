package com.fontconverterpro.conversion.bijoy

/** Bijoy (SutonnyMJ) ANSI <-> Unicode. Unknown characters are kept as they are and reported. */
object BijoyConverter {
    data class Result(val text: String, val unsupported: Set<Char>)

    private const val H = '্'
    private const val REPH = "\u0001"
    private const val PRE_I = "\u0002"
    private const val PRE_E = "\u0003"
    private const val PRE_AI = "\u0004"
    private const val AU_MARK = "\u0005"

    // Unicode to its preferred Bijoy code.
    private val letters = listOf(
        "অ" to "A", "ই" to "B", "ঈ" to "C", "উ" to "D", "ঊ" to "E", "ঋ" to "F", "এ" to "G", "ঐ" to "H",
        "ও" to "I", "ঔ" to "J", "ক" to "K", "খ" to "L", "গ" to "M", "ঘ" to "N", "ঙ" to "O", "চ" to "P",
        "ছ" to "Q", "জ" to "R", "ঝ" to "S", "ঞ" to "T", "ট" to "U", "ঠ" to "V", "ড" to "W", "ঢ" to "X",
        "ণ" to "Y", "ত" to "Z", "থ" to "_", "দ" to "`", "ধ" to "a", "ন" to "b", "প" to "c", "ফ" to "d",
        "ব" to "e", "ভ" to "f", "ম" to "g", "য" to "h", "র" to "i", "ল" to "j", "শ" to "k", "ষ" to "l",
        "স" to "m", "হ" to "n", "ড়" to "o", "ঢ়" to "p", "য়" to "q", "ৎ" to "r", "ং" to "s", "ঃ" to "t",
        "ঁ" to "u", "া" to "v", "ী" to "x", "ু" to "y", "ূ" to "~", "ৃ" to "„", "।" to "|", "৳" to "$",
        "‘" to "Ô", "’" to "Õ", "“" to "Ò", "”" to "Ó",
        "০" to "0", "১" to "1", "২" to "2", "৩" to "3", "৪" to "4",
        "৫" to "5", "৬" to "6", "৭" to "7", "৮" to "8", "৯" to "9",
    )

    private val conjuncts = listOf(
        "ক্ত" to "³", "ক্র" to "µ", "ক্ষ" to "¶", "ক্স" to "·", "গু" to "¸", "গ্ধ" to "»", "ঙ্ক" to "¼",
        "ঙ্গ" to "½", "জ্জ" to "¾", "জ্ঞ" to "Á", "ঞ্চ" to "Â", "ঞ্ছ" to "Ã", "ঞ্জ" to "Ä", "ট্ট" to "Æ",
        "ণ্ট" to "È", "ণ্ঠ" to "É", "ত্ত" to "Ë", "ত্থ" to "Ì", "ত্র" to "Î", "দ্দ" to "Ï", "দ্ধ" to "×",
        "দ্ব" to "Ø", "দ্ম" to "Ù", "ন্ড" to "Û", "ন্ধ" to "Ü", "ন্স" to "Ý", "প্ট" to "Þ", "প্ত" to "ß",
        "প্প" to "à", "ব্দ" to "ã", "ব্ধ" to "ä", "ভ্র" to "å", "ল্ক" to "é", "ল্প" to "í", "শু" to "ï",
        "শ্চ" to "ð", "ষ্ণ" to "ò", "ষ্ট" to "ó", "ষ্ঠ" to "ô", "স্ট" to "÷", "স্ফ" to "ù", "হু" to "û",
        "হৃ" to "ü", "হ্ন" to "ý", "হ্ম" to "þ",
        "ন্ত" to "šÍ", "ন্থ" to "š’", "ন্দ" to "›`", "স্ত" to "¯Í", "স্থ" to "¯’", "স্তু" to "¯‘",
        "ম্প" to "¤ú", "স্প" to "¯ú", "রু" to "i“", "রূ" to "iƒ",
    )

    private val halves = mapOf('স' to "¯", 'ষ' to "®", 'ম' to "¤", 'ন' to "š")
    private val phalas = mapOf('য' to "¨", 'র' to "ª", 'ল' to "¬", 'ব' to "¦", 'ম' to "§")
    private val raPhalaAlt = setOf('প', 'গ', 'শ')

    // Extra codes that only appear when reading Bijoy.
    private val readOnly = listOf(
        "ক্ষ" to "ÿ", "ু" to "z", "ু" to "“", "ু" to "–", "ু" to "æ", "ূ" to "‚", "ূ" to "ƒ", "ৃ" to "…",
        "্র" to "Ö", "্র" to "«", "্র" to "ª", "্য" to "¨", "্ল" to "¬", "্ল" to "ø", "্ব" to "¦",
        "্ব" to "^", "্ব" to "Ÿ", "্ম" to "§", "্ন" to "œ", "স্" to "¯", "ষ্" to "®", "ম্" to "¤",
        "ন্" to "š", "ন্" to "›", "ত" to "Í", "থ" to "’", "তু" to "‘", "প" to "ú", "্" to "&",
        PRE_I to "w", PRE_E to "†", PRE_E to "‡", PRE_AI to "ˆ", PRE_AI to "‰", AU_MARK to "Š", REPH to "©",
    )

    private val decode: Map<String, String> =
        (letters + conjuncts + readOnly).associate { (unicode, bijoy) -> bijoy to unicode }

    private fun isConsonant(c: Char) = c in 'ক'..'হ' || c in "\u09DC\u09DD\u09DF\u09CE"

    fun toUnicode(input: String): Result {
        val unknown = linkedSetOf<Char>()
        val tokens = ArrayList<String>()
        var i = 0
        while (i < input.length) {
            val pair = if (i + 1 < input.length) decode[input.substring(i, i + 2)] else null
            if (pair != null) {
                tokens.add(pair); i += 2
                continue
            }
            val c = input[i]
            val mapped = decode[c.toString()]
            if (mapped == null && c.code > 127) unknown.add(c)
            tokens.add(mapped ?: c.toString())
            i++
        }

        val out = StringBuilder()
        var clusterStart = -1
        var pre = ""
        var k = 0
        while (k < tokens.size) {
            val t = tokens[k]
            when {
                t == PRE_I || t == PRE_E || t == PRE_AI -> { pre = t; k++ }
                t == REPH -> {
                    if (clusterStart >= 0) out.insert(clusterStart, "র$H") else out.append("র$H")
                    k++
                }
                t.isNotEmpty() && isConsonant(t[0]) -> {
                    clusterStart = out.length
                    out.append(t); k++
                    // Take the rest of the cluster: after a half form, or any phala.
                    while (k < tokens.size && (out.last() == H && isConsonant(tokens[k][0]) || tokens[k].startsWith(H))) {
                        out.append(tokens[k]); k++
                    }
                    when (pre) {
                        PRE_I -> out.append('ি')
                        PRE_AI -> out.append('ৈ')
                        PRE_E -> {
                            // reph can sit between the cluster and the right half of ো / ৌ
                            var reph = false
                            if (k < tokens.size && tokens[k] == REPH) { reph = true; k++ }
                            when (tokens.getOrNull(k)) {
                                "া" -> { out.append('ো'); k++ }
                                AU_MARK -> { out.append('ৌ'); k++ }
                                else -> out.append('ে')
                            }
                            if (reph) out.insert(clusterStart, "র$H")
                        }
                    }
                    pre = ""
                }
                else -> {
                    out.append(if (t == AU_MARK) "ৗ" else t)
                    k++
                }
            }
        }
        if (pre.isNotEmpty()) out.append(if (pre == PRE_I) "ি" else if (pre == PRE_E) "ে" else "ৈ")
        // ঁ is typed before the kar in some documents; Unicode wants it after.
        val text = out.toString().replace("অা", "আ").replace(Regex("ঁ([ািীুূৃেৈোৌ])"), "$1ঁ")
        return Result(text, unknown)
    }

    fun toBijoy(input: String): Result {
        // NFC keeps ড় ঢ় য় decomposed, so fold both spellings to the single-letter keys used here.
        val s = input.replace("ড\u09BC", "\u09DC").replace("ঢ\u09BC", "\u09DD").replace("য\u09BC", "\u09DF")
            .replace("ে\u09BE", "ো").replace("ে\u09D7", "ৌ")
        val table = (letters + conjuncts).associate { (u, b) -> normalize(u) to b }
        val unknown = linkedSetOf<Char>()
        val out = StringBuilder()
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (!isConsonant(c)) {
                when {
                    c == 'আ' -> out.append("Av")
                    else -> {
                        val mapped = table[c.toString()]
                        if (mapped == null && c in '\u0980'..'\u09FF' && c != H && c !in "িেৈোৌ") unknown.add(c)
                        out.append(mapped ?: if (c == H) "&" else c.toString())
                    }
                }
                i++
                continue
            }
            var reph = false
            if (c == 'র' && s.getOrNull(i + 1) == H && s.getOrNull(i + 2)?.let(::isConsonant) == true) {
                reph = true
                i += 2
            }
            var end = i + 1
            while (s.getOrNull(end) == H && s.getOrNull(end + 1)?.let(::isConsonant) == true) end += 2
            var cluster = s.substring(i, end)
            var kar = s.getOrNull(end)?.takeIf { it in "ািীুূৃেৈোৌ" }
            if (kar != null) end++
            // Ligatures that include the vowel sign, such as গু or রু.
            if ((kar == 'ু' || kar == 'ূ' || kar == 'ৃ') && table.containsKey("$cluster$kar")) {
                cluster = "$cluster$kar"
                kar = null
            }
            val body = encodeCluster(cluster, table) + if (reph) "©" else ""
            when (kar) {
                null -> out.append(body)
                'ি' -> out.append('w').append(body)
                'ে' -> out.append(if (atWordStart(out)) '†' else '‡').append(body)
                'ৈ' -> out.append(if (atWordStart(out)) 'ˆ' else '‰').append(body)
                'ো' -> out.append(if (atWordStart(out)) '†' else '‡').append(body).append('v')
                'ৌ' -> out.append(if (atWordStart(out)) '†' else '‡').append(body).append('Š')
                else -> out.append(body).append(table.getValue(kar.toString()))
            }
            i = end
        }
        return Result(out.toString(), unknown)
    }

    private fun normalize(u: String) =
        u.replace("ড\u09BC", "\u09DC").replace("ঢ\u09BC", "\u09DD").replace("য\u09BC", "\u09DF")

    private fun atWordStart(out: StringBuilder) = out.isEmpty() || out.last().isWhitespace()

    private fun encodeCluster(cluster: String, table: Map<String, String>): String {
        val out = StringBuilder()
        var i = 0
        while (i < cluster.length) {
            val match = (cluster.length downTo i + 1).firstOrNull { table.containsKey(cluster.substring(i, it)) }
            val c = cluster[i]
            val next = cluster.getOrNull(i + 1)
            when {
                c == H && next != null && next in phalas && i > 0 -> {
                    out.append(if (next == 'র' && cluster[i - 1] in raPhalaAlt) "Ö" else phalas.getValue(next))
                    i += 2
                }
                match != null && match - i > 1 -> { out.append(table[cluster.substring(i, match)]); i = match }
                next == H && c in halves && cluster.getOrNull(i + 2)?.let { it !in "যর" } == true -> {
                    out.append(halves.getValue(c)); i += 2
                }
                else -> { out.append(table[c.toString()] ?: if (c == H) "&" else c.toString()); i++ }
            }
        }
        return out.toString()
    }
}
