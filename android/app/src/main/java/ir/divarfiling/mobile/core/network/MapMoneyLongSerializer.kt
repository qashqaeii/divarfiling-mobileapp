package ir.divarfiling.mobile.core.network

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.nullable
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import java.math.RoundingMode

/** Older map APIs may emit whole tomans as decimal JSON values. */
object MapMoneyLongSerializer : KSerializer<Long?> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("MapMoneyLong", PrimitiveKind.LONG).nullable

    override fun deserialize(decoder: Decoder): Long? {
        if (decoder is JsonDecoder) {
            val value = decoder.decodeJsonElement()
            if (value == JsonNull || value !is JsonPrimitive) return null
            return runCatching { value.content.toBigDecimal().setScale(0, RoundingMode.HALF_UP).longValueExact() }.getOrNull()
        }
        return if (decoder.decodeNotNullMark()) decoder.decodeLong() else decoder.decodeNull()
    }

    override fun serialize(encoder: Encoder, value: Long?) {
        if (value == null) encoder.encodeNull() else encoder.encodeLong(value)
    }
}
