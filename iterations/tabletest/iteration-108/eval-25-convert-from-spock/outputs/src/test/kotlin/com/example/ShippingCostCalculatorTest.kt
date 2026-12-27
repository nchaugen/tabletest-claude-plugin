package com.example

import org.junit.jupiter.api.Assertions.assertEquals
import org.tabletest.junit.Description
import org.tabletest.junit.TableTest
import org.tabletest.junit.TypeConverter
import java.math.BigDecimal

class ShippingCostCalculatorTest {

    private val calculator = ShippingCostCalculator()

    @Description(
        """
        Carrier is DHL and no package options are set in every row; the carrier table shows that
        the carrier does not change the cost, and the surcharge table covers the options.
        Costs are compared numerically, so 20.00 equals 20.
        """
    )
    @TableTest(
        """
        Scenario                         | Zone        | Weight (kg) | Dimensions (cm) | Cost?
        Light parcel                     | EU standard | 0.5         | [20, 15, 10]    | 5.00
        Medium parcel                    | EU standard | 3.0         | [30, 20, 15]    | 7.50
        Heavy parcel                     | EU standard | 10.0        | [40, 30, 20]    | 12.50
        Very heavy parcel                | EU standard | 25.0        | [50, 40, 30]    | 20.00
        Light express parcel             | EU express  | 0.5         | [20, 15, 10]    | 8.00
        Medium express parcel            | EU express  | 3.0         | [30, 20, 15]    | 12.00
        Light parcel to the US           | US standard | 0.5         | [20, 15, 10]    | 7.00
        Heavy express parcel to the US   | US express  | 10.0        | [40, 30, 20]    | 30.00
        Dimensions outweigh the contents | EU standard | 1.0         | [70, 50, 10]    | 12.50
        """
    )
    fun ratesAShipmentByZoneAndBillableWeight(
        zone: ShippingZone, weightKg: Double, dimensions: List<Int>, cost: BigDecimal
    ) {
        assertCost(cost, calculator.calculateShippingCost(zone, weightKg, dimensions, PackageOptions(), Carrier.DHL))
    }

    @Description(
        """
        Every row is an EU standard parcel of 3.0 kg, which costs 7.50 before surcharges.
        Carrier is DHL in every row. Costs are compared numerically.
        """
    )
    @TableTest(
        """
        Scenario                    | Dimensions (cm) | Options                            | Cost?
        Fragile package             | [30, 20, 15]    | [fragile: true]                    | 8.625
        Insured package             | [30, 20, 15]    | [insuredValue: 500]                | 10.50
        Fragile and insured package | [30, 20, 15]    | [fragile: true, insuredValue: 200] | 11.625
        Hazardous goods             | [30, 20, 15]    | [handling: hazmat]                 | 15.50
        Longest side beyond the cap | [120, 5, 5]     | [:]                                | 17.50
        """
    )
    fun addsPackageSurchargesToTheBaseRate(dimensions: List<Int>, options: PackageOptions, cost: BigDecimal) {
        val zone = ShippingZone("EU", "standard")
        assertCost(cost, calculator.calculateShippingCost(zone, 3.0, dimensions, options, Carrier.DHL))
    }

    @Description(
        """
        Every row is an EU express parcel of 3.0 kg with dimensions [30, 20, 15] and no options.
        """
    )
    @TableTest(
        """
        Scenario                   | Carrier           | Cost?
        Any carrier ships the same | {DHL, UPS, FEDEX} | 12.00
        """
    )
    fun chargesTheSameCostForEveryCarrier(carrier: Carrier, cost: BigDecimal) {
        val zone = ShippingZone("EU", "express")
        assertCost(cost, calculator.calculateShippingCost(zone, 3.0, listOf(30, 20, 15), PackageOptions(), carrier))
    }

    private fun assertCost(expected: BigDecimal, actual: BigDecimal) =
        assertEquals(0, expected.compareTo(actual), "expected cost $expected but was $actual")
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
