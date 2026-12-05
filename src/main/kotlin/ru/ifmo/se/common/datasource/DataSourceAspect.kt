package ru.ifmo.se.common.datasource

import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.springframework.core.annotation.Order

@Aspect
@Order(0)
class DataSourceAspect(
    private val context: DataSourceContext,
) {
    @Around(
        "@annotation(ru.ifmo.se.common.datasource.ReadOnlyDataAccess) || " +
            "@within(ru.ifmo.se.common.datasource.ReadOnlyDataAccess)",
    )
    fun setSlaveDataSource(joinPoint: ProceedingJoinPoint): Any? =
        context.withDataSourceType(DataSourceType.SLAVE) {
            joinPoint.proceed()
        }

    @Around(
        "@annotation(ru.ifmo.se.common.datasource.WriteDataAccess) || " +
            "@within(ru.ifmo.se.common.datasource.WriteDataAccess)",
    )
    fun setMasterDataSource(joinPoint: ProceedingJoinPoint): Any? =
        context.withDataSourceType(DataSourceType.MASTER) {
            joinPoint.proceed()
        }
}
