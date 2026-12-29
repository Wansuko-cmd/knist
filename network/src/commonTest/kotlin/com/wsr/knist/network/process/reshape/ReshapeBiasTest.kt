@file:Suppress("NonAsciiCharacters")

package com.wsr.knist.network.process.reshape

import com.wsr.knist.network.GraphId
import com.wsr.knist.network.networkSerializerJson
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.PolymorphicSerializer

class ReshapeBiasTest {
    @Test
    fun `D2のMask=シリアライズして復元できる`() {
        val serializer = PolymorphicSerializer(ReshapeBias.D2::class)
        val mask = ReshapeBias.D2.Mask(nodeId = GraphId(), value = 0f)

        val json = networkSerializerJson.encodeToString(serializer, mask)

        assertEquals(expected = mask, actual = networkSerializerJson.decodeFromString(serializer, json))
    }

    @Test
    fun `D3のMask=シリアライズして復元できる`() {
        val serializer = PolymorphicSerializer(ReshapeBias.D3::class)
        val mask = ReshapeBias.D3.Mask(nodeId = GraphId(), value = 0f)

        val json = networkSerializerJson.encodeToString(serializer, mask)

        assertEquals(expected = mask, actual = networkSerializerJson.decodeFromString(serializer, json))
    }
}
