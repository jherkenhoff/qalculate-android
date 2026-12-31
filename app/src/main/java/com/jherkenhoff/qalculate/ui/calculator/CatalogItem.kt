package com.jherkenhoff.qalculate.ui.calculator

import androidx.annotation.StringRes
import com.jherkenhoff.qalculate.R
import com.jherkenhoff.qalculate.model.AbstractMathFunction
import com.jherkenhoff.qalculate.model.AbstractMathVariable
import com.jherkenhoff.qalculate.model.DataSet
import com.jherkenhoff.qalculate.model.ExpressionItem
import com.jherkenhoff.qalculate.model.MathUnit

enum class CatalogCategory(@StringRes val label: Int) {
    ALL(R.string.catalog_all),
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
    /** All names of the item, used for searching. */
    val names: List<String> = listOf(name),
)

/** Top-level libqalculate categories whose variables are listed as constants. */
private val ConstantCategories = setOf(
    "Basic Constants",
    "Physical Constants",
    "Small Numbers",
    "Large Numbers",
    "Special Numbers",
    "Traditional Numbers",
)

fun ExpressionItem.toCatalogItem(): CatalogItem {
    val usableNames = names.filterNot { it.plural || it.completionOnly }
    // The name which is inserted into the input, preferably one that can be typed, like "m" or "pi"
    val typableNames = usableNames.filterNot { it.avoidInput || it.unicode }
    val inputName = (typableNames.firstOrNull { it.abbreviation }
        ?: typableNames.firstOrNull()
        ?: names.first()).name

    val catalogCategory = when (this) {
        is DataSet -> CatalogCategory.DATASET
        is AbstractMathFunction -> CatalogCategory.FUNCTION
        is MathUnit -> CatalogCategory.UNIT
        is AbstractMathVariable ->
            if (category.substringBefore('/') in ConstantCategories) CatalogCategory.CONSTANT
            else CatalogCategory.VARIABLE
    }

    return CatalogItem(
        category = catalogCategory,
        name = inputName,
        title = title,
        symbol = (usableNames.minByOrNull { it.name.length }?.name ?: inputName).take(3),
        // The category of a unit is its quantity, e.g. "Length"
        description = if (this is MathUnit) category else description.ifBlank { category },
        names = names.map { it.name },
    )
}

/** Example content for previews. */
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
