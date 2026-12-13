package com.example.domain

enum class AppLang(val code: String, val label: String) {
    UZ("uz", "UZ"),
    EN("en", "EN"),
    RU("ru", "RU");

    companion object {
        fun fromIndex(index: Int): AppLang = entries.getOrElse(index) { UZ }
    }
}

enum class NavModule(val routeKey: String, val labelKey: String) {
    HOME("home", "home"),
    FINANCE("finance", "finance"),
    GROWTH("growth", "growth"),
    FACTORY("factory", "factory"),
    QUALITY("quality", "quality"),
    BOOKS("books", "books"),
    HR("hr", "hr"),
    MSGS("msgs", "msgs"),
    TASKS("tasks", "tasks"),
    IDEAS("ideas", "ideas")
}

enum class UserRole(
    val key: String,
    val defaultUsername: String,
    val labelKey: String,
    val allowedModules: List<NavModule>
) {
    CEO(
        key = "ceo",
        defaultUsername = "director",
        labelKey = "ceo",
        allowedModules = NavModule.entries.toList()
    ),
    ACCOUNTANT(
        key = "acc",
        defaultUsername = "accountant",
        labelKey = "acc",
        allowedModules = listOf(NavModule.HOME, NavModule.BOOKS, NavModule.MSGS, NavModule.TASKS)
    ),
    OPERATIONS(
        key = "ops",
        defaultUsername = "operations",
        labelKey = "ops",
        allowedModules = listOf(
            NavModule.HOME, NavModule.GROWTH, NavModule.FACTORY,
            NavModule.QUALITY, NavModule.TASKS, NavModule.IDEAS, NavModule.MSGS
        )
    ),
    HR(
        key = "hr",
        defaultUsername = "hr",
        labelKey = "hr",
        allowedModules = listOf(NavModule.HOME, NavModule.HR, NavModule.TASKS, NavModule.MSGS)
    ),
    QUALITY(
        key = "qc",
        defaultUsername = "quality",
        labelKey = "qc",
        allowedModules = listOf(NavModule.HOME, NavModule.QUALITY, NavModule.FACTORY, NavModule.TASKS)
    ),
    STATS(
        key = "stat",
        defaultUsername = "stats",
        labelKey = "stat",
        allowedModules = listOf(NavModule.HOME, NavModule.FINANCE, NavModule.GROWTH, NavModule.MSGS)
    ),
    EMPLOYEE(
        key = "emp",
        defaultUsername = "employee",
        labelKey = "emp",
        allowedModules = listOf(NavModule.FACTORY, NavModule.TASKS)
    );

    val canEditFinance: Boolean get() = this == CEO || this == STATS
    val canEditGrowthKpis: Boolean get() = this == CEO || this == OPERATIONS || this == STATS
    val canManageFactory: Boolean get() = this == CEO || this == OPERATIONS
    val canInspectAndReleaseQuality: Boolean get() = this == QUALITY
    val canManageAccounting: Boolean get() = this == CEO || this == ACCOUNTANT
    val canManageHr: Boolean get() = this == CEO || this == HR
    val canSendExecutiveMessages: Boolean get() = this == CEO
    val canManageTasks: Boolean get() = this == CEO || this == OPERATIONS || this == HR
    val canManageUsers: Boolean get() = this == CEO
    val canResetDemo: Boolean get() = this == CEO

    companion object {
        fun fromKey(key: String): UserRole = entries.firstOrNull { it.key == key } ?: EMPLOYEE
    }
}

data class PeakProduct(
    val index: Int,
    val name: String,
    val code: String,
    val bomPer1000: List<Double>,
    val brixRange: ClosedFloatingPointRange<Double>
)

object PeakCatalog {
    val products = listOf(
        PeakProduct(
            index = 0,
            name = "PEAK Frost 0.5 L PET",
            code = "FROST",
            bomPer1000 = listOf(500.0, 50.0, 2.5, 1000.0, 0.0, 1000.0, 6.0),
            brixRange = 10.0..11.5
        ),
        PeakProduct(
            index = 1,
            name = "PEAK Citrus 0.33 L",
            code = "CITRUS",
            bomPer1000 = listOf(330.0, 33.0, 1.8, 0.0, 1000.0, 0.0, 4.5),
            brixRange = 9.5..11.0
        ),
        PeakProduct(
            index = 2,
            name = "PEAK Berry 1.0 L PET",
            code = "BERRY",
            bomPer1000 = listOf(1000.0, 100.0, 5.0, 1000.0, 0.0, 1000.0, 11.0),
            brixRange = 10.5..12.0
        ),
        PeakProduct(
            index = 3,
            name = "PEAK Zero 0.5 L PET",
            code = "ZERO",
            bomPer1000 = listOf(500.0, 0.0, 2.5, 1000.0, 0.0, 1000.0, 6.0),
            brixRange = 0.0..0.5
        )
    )

    val phRange = 2.8..3.5
    val co2Range = 3.5..4.5
    val fillVolumeRange = 98.0..102.0

    fun specRangeForCheck(productName: String, checkIndex: Int): ClosedFloatingPointRange<Double>? {
        return when (checkIndex) {
            0 -> products.firstOrNull { it.name == productName }?.brixRange ?: (9.5..12.0)
            1 -> phRange
            2 -> co2Range
            3 -> fillVolumeRange
            else -> null
        }
    }
}

data class ChartAccount(
    val code: String,
    val labelKey: String,
    val isPassive: Boolean,
    val openingBalanceM: Double
)

object UzbekistanNasChart {
    val accounts = listOf(
        ChartAccount("0100", "ac0", isPassive = false, openingBalanceM = 600.0),
        ChartAccount("1000", "ac1", isPassive = false, openingBalanceM = 150.0),
        ChartAccount("4010", "ac2", isPassive = false, openingBalanceM = 80.0),
        ChartAccount("5110", "ac3", isPassive = false, openingBalanceM = 270.0),
        ChartAccount("6010", "ac4", isPassive = true, openingBalanceM = 90.0),
        ChartAccount("6710", "ac5", isPassive = true, openingBalanceM = 40.0),
        ChartAccount("8300", "ac6", isPassive = true, openingBalanceM = 800.0),
        ChartAccount("8700", "ac7", isPassive = true, openingBalanceM = 170.0),
        ChartAccount("9010", "ac8", isPassive = true, openingBalanceM = 0.0),
        ChartAccount("9430", "ac9", isPassive = false, openingBalanceM = 0.0)
    )
}

object StrategicBenchmarks {
    val kpiTargets = listOf(3.6, 12.96, 1500.0, 150.0, 100000.0, 35.0, 30.0)
    val quarterlySalesM = listOf(0.4, 0.8, 1.4, 1.0)
    val cumulativeOutlets = listOf(4 to 300.0, 6 to 800.0, 9 to 1500.0, 12 to 1500.0)
    val riskScores = listOf(16, 15, 12, 12, 10)
    val businessIdeas = listOf(5 to 2, 4 to 2, 4 to 3, 4 to 2, 4 to 3, 3 to 2)
    val appIdeas = listOf(5 to 4, 5 to 3, 5 to 4, 4 to 3, 4 to 2, 4 to 3)
    val hrPlannedCounts = listOf(1, 2, 2, 1, 1, 6, 1, 1, 1)
    val launchTimelineRanges = listOf(1..2, 3..3, 4..4, 5..6, 7..9, 10..12)
}
