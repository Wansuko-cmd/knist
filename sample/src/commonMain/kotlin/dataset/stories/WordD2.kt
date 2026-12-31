package dataset.stories

import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.batch.d2
import com.wsr.knist.iotype.batch.reduction.maxIndex
import com.wsr.knist.iotype.batch.shape.toList
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.unwrap
import com.wsr.knist.network.converter.Converter
import kotlinx.serialization.Serializable

@Serializable
class WordD2(private val words: List<String>, private val length: Int, private val unknownIndex: Int) : Converter.D2<List<List<String>>>() {
    override val i = length
    override val j = words.size
    private val wordToId = words.mapIndexed { index, word -> word to index }.toMap()

    override fun encode(input: List<List<String>>): Batch<IOType.D2> {
        val result = FloatArray(input.size * i * j)
        repeat(input.size) { b ->
            val offset = b * i * j
            val text = input[b]
            text.forEachIndexed { index, word ->
                val id = wordToId[word] ?: unknownIndex
                result[offset + index * j + id] = 1f
            }
        }
        return Batch.d2(size = input.size, i = i, j = j, value = result)
    }

    override fun decode(input: Batch<IOType.D2>): List<List<String>> = input.maxIndex(axis = 1).toList()
        .map { input ->
            val input = input.unwrap()
            (0 until length).map { words[input[it].toInt()] }
        }
}
