package org.riezki.record.core.data.remote.model

import org.riezki.record.core.domain.model.BackgroundDataWsDomain
import kotlinx.serialization.Serializable

@Serializable
data class BackgroundMsgDto(
    val error: String? = null,
    val message: String? = null,
    val data: DataWs? = null
) {
    fun toBackgroundDataWsDomain() : BackgroundDataWsDomain {
        return BackgroundDataWsDomain(
            message = message ?: "",
            backgroundJsonOne = data?.backgroundJsonOne ?: "",
            backgroundJsonTwo = data?.backgroundJsonTwo ?: "",
            error = error.toString(),
        )
    }
}

@Serializable
data class DataWs(
    val backgroundJsonOne: String? = null,
    val backgroundJsonTwo: String? = null,
)

private val testWs = """
{
  error: "no error",
  message: "test",
  data: {
          backgroundJsonOne: "testJson1",
          backgroundJsonTwo: "testJson2"
        }
}
""".trimIndent()