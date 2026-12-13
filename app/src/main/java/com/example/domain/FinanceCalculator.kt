package com.example.domain

data class FinanceProjection(
    val volumeM: Double,
    val variableCostPerUnit: Double,
    val marginPerUnit: Double,
    val revenueBn: Double,
    val operatingResultBn: Double,
    val breakEvenM: Double,
    val totalFixedPlusMktBn: Double
)

object FinanceCalculator {
    private val defaultYearlyVolumes = listOf(3.6, 7.2, 10.8)
    val fixedCostsBn = listOf(2.4, 3.0, 3.6)
    val marketingCostsBn = listOf(3.0, 3.6, 4.0)
    private val scenarioScale = listOf(0.8, 1.0, 1.2)
    private val costScale = listOf(1.05, 1.0, 0.98)
    val marketingBudgetBreakdown = listOf(1.0, 0.8, 0.4, 0.4, 0.2, 0.2)

    fun calculateYear(
        yearIndex: Int,
        scenarioIndex: Int,
        priceUzs: Int,
        year1VolumeM: Double
    ): FinanceProjection {
        val y = yearIndex.coerceIn(0, 2)
        val sc = scenarioIndex.coerceIn(0, 2)
        val baseVol = if (y == 0) year1VolumeM else defaultYearlyVolumes[y]
        val v = baseVol * scenarioScale[sc]
        val vc = 2300.0 * costScale[sc]
        val margin = priceUzs - vc
        val rev = v * priceUzs / 1000.0
        val fixedAndMkt = fixedCostsBn[y] + marketingCostsBn[y]
        val op = v * margin / 1000.0 - fixedAndMkt
        val be = if (margin > 0.0) fixedAndMkt * 1000.0 / margin else 0.0
        return FinanceProjection(
            volumeM = v,
            variableCostPerUnit = vc,
            marginPerUnit = margin,
            revenueBn = rev,
            operatingResultBn = op,
            breakEvenM = be,
            totalFixedPlusMktBn = fixedAndMkt
        )
    }

    fun calculatePaybackMonths(
        scenarioIndex: Int,
        priceUzs: Int,
        year1VolumeM: Double
    ): Double? {
        val y1 = calculateYear(0, scenarioIndex, priceUzs, year1VolumeM)
        val y2 = calculateYear(1, scenarioIndex, priceUzs, year1VolumeM)
        return if (y1.operatingResultBn < 0.0 && y2.operatingResultBn > 0.0) {
            12.0 + (-y1.operatingResultBn) / (y2.operatingResultBn / 12.0)
        } else {
            null
        }
    }
}
