package ru.ifmo.se.common.datasource

import com.zaxxer.hikari.HikariDataSource
import org.springframework.beans.factory.ObjectProvider
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.jdbc.DataSourceBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary
import org.springframework.jdbc.datasource.LazyConnectionDataSourceProxy
import javax.sql.DataSource

/**
 * Two connection pools, `spring.datasource.master` and `spring.datasource.slave` (properties of Hikari), and a
 * primary data source that routes by [ReadOnlyDataAccess] and [WriteDataAccess]. Without the slave pool the replica
 * reads go to the master.
 */
@AutoConfiguration(beforeName = ["org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration"])
@ConditionalOnClass(
    name = [
        "com.zaxxer.hikari.HikariDataSource",
        "org.springframework.boot.jdbc.DataSourceBuilder",
        "org.aspectj.lang.annotation.Aspect",
    ],
)
class DataSourceRoutingAutoConfiguration {
    @Bean
    fun dataSourceContext(): DataSourceContext = DataSourceContext()

    @Bean
    fun dataSourceAspect(context: DataSourceContext): DataSourceAspect = DataSourceAspect(context)

    @Bean
    @ConfigurationProperties("spring.datasource.master")
    fun masterDataSource(): HikariDataSource = DataSourceBuilder.create().type(HikariDataSource::class.java).build()

    @Bean
    @ConditionalOnProperty(prefix = "spring.datasource.slave", name = ["jdbc-url"])
    @ConfigurationProperties("spring.datasource.slave")
    fun slaveDataSource(): HikariDataSource = DataSourceBuilder.create().type(HikariDataSource::class.java).build()

    @Bean
    fun dynamicRoutingDataSource(
        @Qualifier("masterDataSource") master: DataSource,
        @Qualifier("slaveDataSource") slave: ObjectProvider<DataSource>,
        context: DataSourceContext,
    ): DynamicRoutingDataSource =
        DynamicRoutingDataSource(context).apply {
            setTargetDataSources(
                mapOf<Any, Any>(
                    DataSourceType.MASTER to master,
                    DataSourceType.SLAVE to (slave.ifAvailable ?: master),
                ),
            )
            setDefaultTargetDataSource(master)
            afterPropertiesSet()
        }

    @Bean
    @Primary
    fun dataSource(
        @Qualifier("dynamicRoutingDataSource") routing: DataSource,
    ): DataSource = LazyConnectionDataSourceProxy(routing)
}
