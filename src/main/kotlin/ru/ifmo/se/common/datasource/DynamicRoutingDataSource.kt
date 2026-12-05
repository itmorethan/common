package ru.ifmo.se.common.datasource

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource

class DynamicRoutingDataSource(
    private val context: DataSourceContext,
) : AbstractRoutingDataSource() {
    override fun determineCurrentLookupKey(): Any = context.getDataSourceType()
}
