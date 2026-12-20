package com.example

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.tabletest.junit.Description
import org.tabletest.junit.TableTest
import org.tabletest.junit.TypeConverter
import java.math.BigDecimal

class ShippingCostCalculatorTest {

    private val calculator = ShippingCostCalculator()

    @DisplayName("Prices a parcel from its zone and weight tier")
    @Description(
        """
        Parcels are 10 x 10 x 10 cm with no options, so dimensional weight never exceeds actual weight.
        The weight tiers share their limits across zones, so both sides of each limit are shown for EU
        standard only; the other zones have one row per tier. No carrier changes the price.
        """
    )
    @TableTest(
        """
        Scenario                        | Zone                          | Weight (kg)   | Carrier           | Cost?
        EU standard, up to 1 kg         | [region: EU, speed: standard] | {0.5, 1.0}    | {DHL, UPS, FEDEX} | 5.00
        EU standard, over 1 up to 5 kg  | [region: EU, speed: standard] | {1.01, 5.0}   | {DHL, UPS, FEDEX} | 7.50
        EU standard, over 5 up to 15 kg | [region: EU, speed: standard] | {5.01, 15.0}  | {DHL, UPS, FEDEX} | 12.50
        EU standard, over 15 kg         | [region: EU, speed: standard] | {15.01, 25.0} | {DHL, UPS, FEDEX} | 20.00
        EU express, up to 1 kg          | [region: EU, speed: express]  | 0.5           | {DHL, UPS, FEDEX} | 8.00
        EU express, over 1 up to 5 kg   | [region: EU, speed: express]  | 3.0           | {DHL, UPS, FEDEX} | 12.00
        EU express, over 5 up to 15 kg  | [region: EU, speed: express]  | 10.0          | {DHL, UPS, FEDEX} | 20.00
        EU express, over 15 kg          | [region: EU, speed: express]  | 25.0          | {DHL, UPS, FEDEX} | 32.00
        US standard, up to 1 kg         | [region: US, speed: standard] | 0.5           | {DHL, UPS, FEDEX} | 7.00
        US standard, over 1 up to 5 kg  | [region: US, speed: standard] | 3.0           | {DHL, UPS, FEDEX} | 10.50
        US standard, over 5 up to 15 kg | [region: US, speed: standard] | 10.0          | {DHL, UPS, FEDEX} | 17.50
        US standard, over 15 kg         | [region: US, speed: standard] | 25.0          | {DHL, UPS, FEDEX} | 28.00
        US express, up to 1 kg          | [region: US, speed: express]  | 0.5           | {DHL, UPS, FEDEX} | 11.00
        US express, over 1 up to 5 kg   | [region: US, speed: express]  | 3.0           | {DHL, UPS, FEDEX} | 16.50
        US express, over 5 up to 15 kg  | [region: US, speed: express]  | 10.0          | {DHL, UPS, FEDEX} | 30.00
        US express, over 15 kg          | [region: US, speed: express]  | 25.0          | {DHL, UPS, FEDEX} | 45.00
        """
    )
    fun pricesParcelFromZoneAndWeightTier(
        zone: ShippingZone, weight: Double, carrier: Carrier, cost: BigDecimal
    ) {
        val actual = calculator.calculateShippingCost(zone, weight, listOf(10, 10, 10), PackageOptions(), carrier)
        assertCost(cost, actual)
    }

    @DisplayName("Prices a parcel by the larger of actual and dimensional weight")
    @Description(
        """
        The dimensional weight is not observable, so it is verified through the cost it selects; an accessor
        for it would allow a separate table. Carrier DHL and no options throughout.
        """
    )
    @TableTest(
        """
        Scenario                               | Zone                          | Weight (kg) | Dimensions (cm) | Dimensional Divisor (cm³/kg) | Cost?
        Actual weight above dimensional weight | [region: EU, speed: standard] | 3.0         | [30, 20, 15]    | 5000                         | 7.50
        Dimensional weight at a tier limit     | [region: EU, speed: standard] | 0.5         | [25, 20, 10]    | 5000                         | 5.00
        Dimensional weight past a tier limit   | [region: EU, speed: standard] | 0.5         | [26, 20, 10]    | 5000                         | 7.50
        Dimensional weight above actual weight | [region: EU, speed: standard] | 1.0         | [70, 50, 10]    | 5000                         | 12.50
        """
    )
    fun pricesParcelByLargerOfActualAndDimensionalWeight(
        zone: ShippingZone, weight: Double, dimensions: List<Int>, dimensionalDivisor: Int, cost: BigDecimal
    ) {
        // The divisor is fixed inside the calculator; the column states the boundary the rows straddle.
        val actual = calculator.calculateShippingCost(zone, weight, dimensions, PackageOptions(), Carrier.DHL)
        assertCost(cost, actual)
    }

    @DisplayName("Adds oversize, handling, fragile and insurance surcharges to the base rate")
    @Description(
        """
        Carrier DHL throughout. Insurance is added after the fragile uplift, so the uplift applies to
        the oversize and hazmat fees but not to the premium. Only hazmat handling carries a fee.
        """
    )
    @TableTest(
        """
        Scenario                               | Zone                          | Weight (kg) | Dimensions (cm)                         | Oversize Limit (cm) | Options                                    | Cost?
        No surcharge applies                   | [region: EU, speed: standard] | 3.0         | [30, 20, 15]                            | 100                 | [:]                                        | 7.50
        Longest side at the oversize limit     | [region: EU, speed: standard] | 3.0         | [100, 5, 5]                             | 100                 | [:]                                        | 7.50
        Any side past the oversize limit       | [region: EU, speed: standard] | 3.0         | {[101, 5, 5], [5, 101, 5], [5, 5, 101]} | 100                 | [:]                                        | 17.50
        Hazmat handling                        | [region: EU, speed: standard] | 3.0         | [30, 20, 15]                            | 100                 | [handling: hazmat]                         | 15.50
        Other handling                         | [region: EU, speed: standard] | 3.0         | [30, 20, 15]                            | 100                 | [handling: perishable]                     | 7.50
        Fragile parcel                         | [region: EU, speed: standard] | 3.0         | [30, 20, 15]                            | 100                 | [fragile: true]                            | 8.625
        Insured value up to the break-even     | [region: EU, speed: standard] | 3.0         | [30, 20, 15]                            | 100                 | {[insuredValue: 200], [insuredValue: 500]} | 10.50
        Insured value just past the break-even | [region: EU, speed: standard] | 3.0         | [30, 20, 15]                            | 100                 | [insuredValue: 501]                        | 10.506
        Insured value well past the break-even | [region: EU, speed: standard] | 3.0         | [30, 20, 15]                            | 100                 | [insuredValue: 1000]                       | 13.50
        Fragile and insured                    | [region: EU, speed: standard] | 3.0         | [30, 20, 15]                            | 100                 | [fragile: true, insuredValue: 200]         | 11.625
        Fragile and hazmat                     | [region: EU, speed: standard] | 3.0         | [30, 20, 15]                            | 100                 | [fragile: true, handling: hazmat]          | 17.825
        Fragile and oversize                   | [region: EU, speed: standard] | 3.0         | [101, 5, 5]                             | 100                 | [fragile: true]                            | 20.125
        """
    )
    fun addsSurchargesToBaseRate(
        zone: ShippingZone, weight: Double, dimensions: List<Int>, oversizeLimit: Int,
        options: PackageOptions, cost: BigDecimal
    ) {
        // The limit is fixed inside the calculator; the column states the boundary the rows straddle.
        val actual = calculator.calculateShippingCost(zone, weight, dimensions, options, Carrier.DHL)
        assertCost(cost, actual)
    }

    // Costs compare by numeric value: the calculator strips trailing zeros, so 20.00 comes back as 2E+1.
    private fun assertCost(expected: BigDecimal, actual: BigDecimal) =
        assertEquals(0, expected.compareTo(actual), "expected $expected but was $actual")
}

@TypeConverter
fun parseShippingZone(fields: Map<String, String>): ShippingZone =
    ShippingZone(region = fields.getValue("region"), speed = fields.getValue("speed"))

@TypeConverter
fun parsePackageOptions(fields: Map<String, String>): PackageOptions =
    PackageOptions(
        isFragile = fields["fragile"].toBoolean(),
        insuredValue = fields["insuredValue"]?.let { BigDecimal(it) },
        handling = fields["handling"]
    )
