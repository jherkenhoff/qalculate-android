package com.jherkenhoff.qalculate.ui.calculator

import androidx.annotation.StringRes
import com.jherkenhoff.qalculate.R

enum class CatalogCategory(@StringRes val label: Int) {
    FUNCTION(R.string.navigation_functions),
    UNIT(R.string.navigation_units),
    CONSTANT(R.string.catalog_constants),
    VARIABLE(R.string.navigation_variables),
    DATASET(R.string.navigation_datasets),
}

data class CatalogItem(
    val category: CatalogCategory,
    /** Unique name of the item within the calculator. */
    val name: String,
    val title: String,
    /** Short form shown in the badge in front of the title. */
    val symbol: String,
    val description: String,
)

/** Placeholder content for the mockup, until the catalog is filled by libqalculate. */
val SampleCatalogItems = listOf(
    CatalogItem(CatalogCategory.FUNCTION, "sqrt", "Square root", "√", "sqrt(x)"),
    CatalogItem(CatalogCategory.FUNCTION, "ln", "Natural logarithm", "ln", "ln(x)"),
    CatalogItem(CatalogCategory.FUNCTION, "integrate", "Integrate", "∫", "integrate(f, a, b)"),
    CatalogItem(CatalogCategory.FUNCTION, "solve", "Solve equation", "x=", "solve(equation, variable)"),
    CatalogItem(CatalogCategory.UNIT, "meter", "Meter", "m", "Length"),
    CatalogItem(CatalogCategory.UNIT, "kilogram", "Kilogram", "kg", "Mass"),
    CatalogItem(CatalogCategory.UNIT, "joule", "Joule", "J", "Energy"),
    CatalogItem(CatalogCategory.UNIT, "euro", "Euro", "€", "Currency"),
    CatalogItem(CatalogCategory.CONSTANT, "pi", "Pi", "π", "3.14159265…"),
    CatalogItem(CatalogCategory.CONSTANT, "c", "Speed of light", "c", "299 792 458 m/s"),
    CatalogItem(CatalogCategory.CONSTANT, "planck", "Planck constant", "h", "6.62607015e-34 J·s"),
    CatalogItem(CatalogCategory.VARIABLE, "x", "x", "x", "Unknown"),
    CatalogItem(CatalogCategory.VARIABLE, "ans", "Last answer", "Ans", "Result of the last calculation"),
    CatalogItem(CatalogCategory.DATASET, "atom", "Elements", "Fe", "Properties of chemical elements"),
    CatalogItem(CatalogCategory.DATASET, "planet", "Planets", "♃", "Properties of planets"),
)
