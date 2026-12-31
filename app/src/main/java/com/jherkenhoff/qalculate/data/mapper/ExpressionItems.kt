package com.jherkenhoff.qalculate.data.mapper

import android.util.Log
import com.jherkenhoff.libqalculate.AliasUnit_Composite
import com.jherkenhoff.libqalculate.ExpressionItem
import com.jherkenhoff.libqalculate.ExpressionName
import com.jherkenhoff.libqalculate.Unit
import com.jherkenhoff.libqalculate.UnitSubtype
import com.jherkenhoff.qalculate.model.AbstractMathFunction
import com.jherkenhoff.qalculate.model.AliasUnit
import com.jherkenhoff.qalculate.model.Assumptions
import com.jherkenhoff.qalculate.model.BaseUnit
import com.jherkenhoff.qalculate.model.CompositeUnit
import com.jherkenhoff.qalculate.model.DataSet
import com.jherkenhoff.qalculate.model.ExpressionItemName
import com.jherkenhoff.qalculate.model.KnownVariable
import com.jherkenhoff.qalculate.model.MathFunction
import com.jherkenhoff.qalculate.model.MathUnit
import com.jherkenhoff.qalculate.model.UnknownVariable
import com.jherkenhoff.qalculate.model.AbstractMathVariable
import com.jherkenhoff.qalculate.model.BinaryPrefix
import com.jherkenhoff.qalculate.model.ChildUnit
import com.jherkenhoff.qalculate.model.DecimalPrefix
import com.jherkenhoff.qalculate.model.NumberPrefix
import com.jherkenhoff.qalculate.model.Prefix
import com.jherkenhoff.qalculate.model.Variable

fun ExpressionName.toModel() = ExpressionItemName(
    name = name,
    abbreviation = abbreviation,
    suffix = suffix,
    unicode = unicode,
    plural = plural,
    reference = reference,
    avoidInput = avoid_input,
    caseSensitive = case_sensitive,
    completionOnly = completion_only,
)

fun com.jherkenhoff.libqalculate.Prefix.toModel() : Prefix {
    return when (this) {
        is com.jherkenhoff.libqalculate.BinaryPrefix -> BinaryPrefix(
            names = names(),
            exponent = exponent()
        )
        is com.jherkenhoff.libqalculate.DecimalPrefix -> DecimalPrefix(
            names = names(),
            exponent = exponent()
        )
        is com.jherkenhoff.libqalculate.NumberPrefix -> NumberPrefix(
            names = names()
        )
        else -> error("Unexpected Prefix child class: ${this::class.qualifiedName}")
    }
}

fun com.jherkenhoff.libqalculate.Prefix.names() =
    (1L..countNames()).map { i -> getName(i).toModel() }

fun ExpressionItem.names() =
    (1L..countNames()).map { i -> getName(i).toModel() }

fun com.jherkenhoff.libqalculate.Unit.toModel(): MathUnit {

    return when (this) {

        is com.jherkenhoff.libqalculate.AliasUnit -> {
            AliasUnit(
                title = title(),
                names = names(),
                description = description(),
                category = category(),
                system = system(),
                exponent = baseExponent(),
                isCurrency = isCurrency,
                parentUnit = firstBaseUnit().toModel()
            )
        }

        is com.jherkenhoff.libqalculate.CompositeUnit -> {
            CompositeUnit(
                title = title(),
                names = names(),
                description = description(),
                category = category(),
                system = system(),
                isCurrency = isCurrency,
                childUnits = (1..countUnits()).map { i ->
                    val nativeChildUnit = getUnit(i)
                    val prefix : com.jherkenhoff.libqalculate.Prefix? = getPrefix(i)
                    val exponent = getExponent(i)
                    ChildUnit(
                        prefix = prefix?.toModel(),
                        unit = nativeChildUnit.toModel(),
                        exponent = exponent
                    )
                }
            )
        }

        else -> {
            BaseUnit(
                title = title(),
                names = names(),
                description = description(),
                category = category(),
                system = system(),
                isCurrency = isCurrency
            )
        }
    }
}

fun com.jherkenhoff.libqalculate.MathFunction.toModel(): AbstractMathFunction {
    if (this is com.jherkenhoff.libqalculate.DataSet) {
        return DataSet(
            title = title(),
            names = names(),
            description = description(),
            category = category(),
            example = example(),
            copyright = copyright(),
        )
    }

    return MathFunction(
        title = title(),
        names = names(),
        description = description(),
        category = category(),
        example = example(),
    )
}

fun com.jherkenhoff.libqalculate.Assumptions.toModel() = Assumptions(
    positive = isPositive,
    negative = isNegative,
    nonNegative = isNonNegative,
    nonPositive = isNonPositive,
    integer = isInteger,
    boolean = isBoolean,
    number = isNumber,
    rational = isRational,
    real = isReal,
    complex = isComplex,
    nonZero = isNonZero,
    nonMatrix = isNonMatrix,
    scalar = isScalar
)

fun com.jherkenhoff.libqalculate.Variable.toModel(): AbstractMathVariable {
    return when (this) {

        is com.jherkenhoff.libqalculate.KnownVariable -> KnownVariable(
            title = title(),
            names = names(),
            description = description(),
            category = category(),
            expression = expression(),
        )

        is com.jherkenhoff.libqalculate.UnknownVariable -> {
            UnknownVariable(
                title = title(),
                names = names(),
                description = description(),
                category = category(),
                assumptions = assumptions()?.toModel(),
            )
        }

        else -> Variable(
            title = title(),
            names = names(),
            description = description(),
            category = category(),
        )
    }
}