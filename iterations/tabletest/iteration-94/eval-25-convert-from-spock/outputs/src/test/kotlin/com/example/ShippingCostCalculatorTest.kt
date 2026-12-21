package com.example

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.tabletest.junit.Description
import org.tabletest.junit.TableTest
import org.tabletest.junit.TypeConverter
import java.math.BigDecimal

class ShippingCostCalculatorTest {

    private val calculator = ShippingCostCalculator()

    @DisplayName("Prices a parcel from its zone and weight band, whichever carrier ships it")
    @Description(
        """
        Parcels carry no options. Dimensions are small enough that actual weight decides the band.
        Every row runs once per carrier, since the carrier never changes the price.
        """
    )
    @TableTest(
        """
        Scenario                 | Zone        | Weight (kg) | Dimensions (cm) | Carrier           | Shipping Cost?
        EU standard, first band  | EU standard | 0.5         | [20, 15, 10]    | {DHL, UPS, FEDEX} | 5.00
        EU standard, second band | EU standard | 3.0         | [30, 20, 15]    | {DHL, UPS, FEDEX} | 7.50
        EU standard, third band  | EU standard | 10.0        | [40, 30, 20]    | {DHL, UPS, FEDEX} | 12.50
        EU standard, top band    | EU standard | 25.0        | [50, 40, 30]    | {DHL, UPS, FEDEX} | 20.00
        EU express, first band   | EU express  | 0.5         | [20, 15, 10]    | {DHL, UPS, FEDEX} | 8.00
        EU express, second band  | EU express  | 3.0         | [30, 20, 15]    | {DHL, UPS, FEDEX} | 12.00
        US standard, first band  | US standard | 0.5         | [20, 15, 10]    | {DHL, UPS, FEDEX} | 7.00
        US express, third band   | US express  | 10.0        | [40, 30, 20]    | {DHL, UPS, FEDEX} | 30.00
        """
    )
    fun pricesParcelFromZoneAndWeightBand(
        zone: ShippingZone, weightKg: Double, dimensions: List<Int>, carrier: Carrier, shippingCost: BigDecimal
    ) {
        assertCost(shippingCost, calculator.calculateShippingCost(zone, weightKg, dimensions, PackageOptions(), carrier))
    }

    @DisplayName("Bills the larger of actual weight and volume-based weight")
    @Description(
        """
        EU standard zone, shipped by DHL, no options. The volume-based weight is not observable,
        so it is verified through the price it selects.
        """
    )
    @TableTest(
        """
        Scenario                | Weight (kg) | Dimensions (cm) | Shipping Cost?
        Actual weight is larger | 3.0         | [30, 20, 15]    | 7.50
        Volume is larger        | 1.0         | [70, 50, 10]    | 12.50
        """
    )
    fun billsLargerOfActualAndVolumeBasedWeight(weightKg: Double, dimensions: List<Int>, shippingCost: BigDecimal) {
        val cost = calculator.calculateShippingCost(EU_STANDARD, weightKg, dimensions, PackageOptions(), Carrier.DHL)
        assertCost(shippingCost, cost)
    }

    @DisplayName("Adds surcharges for fragile, insured, hazmat and oversize parcels")
    @Description(
        """
        EU standard zone, 3.0 kg, shipped by DHL. Without options this parcel costs 7.50.
        Oversize is judged on the longest side alone, so that row's weight stays the same.
        """
    )
    @TableTest(
        """
        Scenario                   | Dimensions (cm) | Options                            | Shipping Cost?
        Fragile parcel             | [30, 20, 15]    | [fragile: true]                    | 8.625
        Insured parcel             | [30, 20, 15]    | [insuredValue: 500]                | 10.50
        Fragile and insured parcel | [30, 20, 15]    | [fragile: true, insuredValue: 200] | 11.625
        Hazardous goods            | [30, 20, 15]    | [handling: hazmat]                 | 15.50
        One side beyond 100 cm     | [120, 5, 5]     | [:]                                | 17.50
        """
    )
    fun addsSurchargesForParcelOptions(dimensions: List<Int>, options: PackageOptions, shippingCost: BigDecimal) {
        assertCost(shippingCost, calculator.calculateShippingCost(EU_STANDARD, 3.0, dimensions, options, Carrier.DHL))
    }

    private fun assertCost(expected: BigDecimal, actual: BigDecimal) {
        // Compared by value: the calculator strips trailing zeros, so 5.00 and 5 are the same price.
        assertEquals(0, expected.compareTo(actual), "expected $expected but was $actual")
    }

    private companion object {
        val EU_STANDARD = ShippingZone("EU", "standard")
    }
}

@TypeConverter
fun parseShippingZone(input: String): ShippingZone {
    val (region, speed) = input.split(" ")
    return ShippingZone(region, speed)
}

@TypeConverter
fun parsePackageOptions(options: Map<String, String>): PackageOptions =
    PackageOptions(
        isFragile = options["fragile"].toBoolean(),
        insuredValue = options["insuredValue"]?.let { BigDecimal(it) },
        handling = options["handling"]
    )
