package com.example

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.tabletest.junit.Description
import org.tabletest.junit.TableTest
import org.tabletest.junit.TypeConverter
import java.math.BigDecimal

class ShippingCostCalculatorTest {

    private val calculator = ShippingCostCalculator()

    @DisplayName("Prices a parcel from its zone and weight tier, whichever carrier ships it")
    @Description(
        """
        Dimensions are small enough that dimensional weight never exceeds the actual weight,
        and no package options are set. The weight tiers have the same limits in every zone,
        so the limits are pinned in EU standard and the other zones get one row per tier.
        Costs are compared by value, so 20.00 matches a result of 20.
        """
    )
    @TableTest(
        """
        Scenario                 | Zone        | Weight (kg)   | Dimensions (cm) | Carrier           | Shipping Cost?
        EU standard, first tier  | EU standard | {0.5, 1.0}    | [10, 10, 10]    | {DHL, UPS, FEDEX} | 5.00
        EU standard, second tier | EU standard | {1.01, 5.0}   | [10, 10, 10]    | {DHL, UPS, FEDEX} | 7.50
        EU standard, third tier  | EU standard | {5.01, 15.0}  | [10, 10, 10]    | {DHL, UPS, FEDEX} | 12.50
        EU standard, fourth tier | EU standard | {15.01, 25.0} | [10, 10, 10]    | {DHL, UPS, FEDEX} | 20.00
        EU express, first tier   | EU express  | 0.5           | [10, 10, 10]    | {DHL, UPS, FEDEX} | 8.00
        EU express, second tier  | EU express  | 3.0           | [10, 10, 10]    | {DHL, UPS, FEDEX} | 12.00
        EU express, third tier   | EU express  | 10.0          | [10, 10, 10]    | {DHL, UPS, FEDEX} | 20.00
        EU express, fourth tier  | EU express  | 25.0          | [10, 10, 10]    | {DHL, UPS, FEDEX} | 32.00
        US standard, first tier  | US standard | 0.5           | [10, 10, 10]    | {DHL, UPS, FEDEX} | 7.00
        US standard, second tier | US standard | 3.0           | [10, 10, 10]    | {DHL, UPS, FEDEX} | 10.50
        US standard, third tier  | US standard | 10.0          | [10, 10, 10]    | {DHL, UPS, FEDEX} | 17.50
        US standard, fourth tier | US standard | 25.0          | [10, 10, 10]    | {DHL, UPS, FEDEX} | 28.00
        US express, first tier   | US express  | 0.5           | [10, 10, 10]    | {DHL, UPS, FEDEX} | 11.00
        US express, second tier  | US express  | 3.0           | [10, 10, 10]    | {DHL, UPS, FEDEX} | 16.50
        US express, third tier   | US express  | 10.0          | [10, 10, 10]    | {DHL, UPS, FEDEX} | 30.00
        US express, fourth tier  | US express  | 25.0          | [10, 10, 10]    | {DHL, UPS, FEDEX} | 45.00
        """
    )
    fun pricesAParcelFromItsZoneAndWeightTier(
        zone: ShippingZone, weightKg: Double, dimensions: List<Int>, carrier: Carrier, shippingCost: BigDecimal
    ) {
        assertCost(shippingCost, calculator.calculateShippingCost(zone, weightKg, dimensions, PackageOptions(), carrier))
    }

    @DisplayName("Prices a parcel by its dimensional weight when that exceeds the actual weight")
    @Description(
        """
        No package options are set and the carrier is DHL throughout.
        The volume divisor is fixed inside the calculator; the column states it.
        Costs are compared by value, so 5.00 matches a result of 5.
        """
    )
    @TableTest(
        """
        Scenario                                       | Zone        | Weight (kg) | Dimensions (cm) | Volume Divisor (cm³ per kg) (Policy) | Shipping Cost?
        Dimensional weight under the actual weight     | EU standard | 3.0         | [20, 25, 10]    | 5000                                 | 7.50
        Dimensional weight at the first tier limit     | EU standard | 0.5         | [20, 25, 10]    | 5000                                 | 5.00
        Dimensional weight just past the tier limit    | EU standard | 0.5         | [11, 13, 35]    | 5000                                 | 7.50
        Dimensional weight well over the actual weight | EU standard | 1.0         | [70, 50, 10]    | 5000                                 | 12.50
        """
    )
    fun pricesAParcelByDimensionalWeightWhenItIsHeavier(
        zone: ShippingZone, weightKg: Double, dimensions: List<Int>, volumeDivisor: Int, shippingCost: BigDecimal
    ) {
        // The divisor is fixed inside the calculator, so the column states it without passing it on.
        assertCost(shippingCost, calculator.calculateShippingCost(zone, weightKg, dimensions, PackageOptions(), Carrier.DHL))
    }

    @DisplayName("Adds the oversize fee when any side is longer than the limit")
    @Description(
        """
        No package options are set and the carrier is DHL throughout.
        The side limit is fixed inside the calculator; the column states it.
        Costs are compared by value.
        """
    )
    @TableTest(
        """
        Scenario                  | Zone        | Weight (kg) | Dimensions (cm) | Side Limit (cm) (Policy) | Shipping Cost?
        Longest side at the limit | EU standard | 3.0         | [100, 5, 5]     | 100                      | 7.50
        Length past the limit     | EU standard | 3.0         | [101, 5, 5]     | 100                      | 17.50
        Width past the limit      | EU standard | 3.0         | [5, 101, 5]     | 100                      | 17.50
        Height past the limit     | EU standard | 3.0         | [5, 5, 101]     | 100                      | 17.50
        """
    )
    fun addsTheOversizeFeeWhenAnySideIsOverTheLimit(
        zone: ShippingZone, weightKg: Double, dimensions: List<Int>, sideLimitCm: Int, shippingCost: BigDecimal
    ) {
        // The limit is fixed inside the calculator, so the column states it without passing it on.
        assertCost(shippingCost, calculator.calculateShippingCost(zone, weightKg, dimensions, PackageOptions(), Carrier.DHL))
    }

    @DisplayName("Adjusts the base rate for fragile, insured and hazmat packages")
    @Description(
        """
        The carrier is DHL throughout. Options keys: fragile (true), insuredValue (amount),
        handling (name); [:] sets none. Costs are compared by value.
        The last two rows show the order of adjustments: insurance is added after the
        fragile surcharge is applied, while the hazmat fee is added before it.
        """
    )
    @TableTest(
        """
        Scenario                                | Zone        | Weight (kg) | Dimensions (cm) | Options                            | Shipping Cost?
        No options                              | EU standard | 3.0         | [30, 20, 15]    | [:]                                | 7.50
        Fragile package                         | EU standard | 3.0         | [30, 20, 15]    | [fragile: true]                    | 8.625
        Insured value where the minimum applies | EU standard | 3.0         | [30, 20, 15]    | [insuredValue: 500]                | 10.50
        Insured value just past the minimum     | EU standard | 3.0         | [30, 20, 15]    | [insuredValue: 501]                | 10.506
        Hazmat handling                         | EU standard | 3.0         | [30, 20, 15]    | [handling: hazmat]                 | 15.50
        Other handling                          | EU standard | 3.0         | [30, 20, 15]    | [handling: refrigerated]           | 7.50
        Fragile and insured                     | EU standard | 3.0         | [30, 20, 15]    | [fragile: true, insuredValue: 200] | 11.625
        Fragile and hazmat                      | EU standard | 3.0         | [30, 20, 15]    | [fragile: true, handling: hazmat]  | 17.825
        """
    )
    fun adjustsTheBaseRateForPackageOptions(
        zone: ShippingZone, weightKg: Double, dimensions: List<Int>, options: PackageOptions, shippingCost: BigDecimal
    ) {
        assertCost(shippingCost, calculator.calculateShippingCost(zone, weightKg, dimensions, options, Carrier.DHL))
    }

    private fun assertCost(expected: BigDecimal, actual: BigDecimal) {
        assertEquals(0, expected.compareTo(actual)) { "expected $expected but was $actual" }
    }
}

@TypeConverter
fun parseShippingZone(zone: String): ShippingZone {
    val (region, speed) = zone.split(" ")
    return ShippingZone(region, speed)
}

@TypeConverter
fun parsePackageOptions(options: Map<String, String>): PackageOptions =
    PackageOptions(
        isFragile = options["fragile"]?.toBoolean() ?: false,
        insuredValue = options["insuredValue"]?.let { BigDecimal(it) },
        handling = options["handling"]
    )
