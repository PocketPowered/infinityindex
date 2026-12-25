package com.wongislandd.infinityindex.transformers.util

import com.wongislandd.infinityindex.infra.networking.models.EntityReference
import com.wongislandd.infinityindex.infra.networking.models.NetworkSummary
import com.wongislandd.infinityindex.infra.util.EntityType
import com.wongislandd.infinityindex.infra.util.Transformer
import com.wongislandd.infinityindex.infra.util.safeLet
import com.wongislandd.infinityindex.transformers.previewUrl

class EntityReferenceTransformer : Transformer<NetworkSummary, EntityReference?> {
    override fun transform(input: NetworkSummary): EntityReference? {
        return safeLet(input.resourceURI, input.name) { resourceURI, name ->
            val entityTypeStr = extractPathBeforeId(resourceURI)
            val entityId = resourceURI.substringAfterLast("/").substringAfterLast("/").toInt()
            val identifiedEntityType = EntityType.entries.find { it.key == entityTypeStr }
            identifiedEntityType?.let {
                EntityReference(it, entityId, name, input.image?.previewUrl())
            }
        }
    }

    private fun extractPathBeforeId(url: String): String? {
        val regex = Regex(".*/([^/]+)/\\d+$")
        val matchResult = regex.find(url)
        return matchResult?.groupValues?.get(1)
    }
}
