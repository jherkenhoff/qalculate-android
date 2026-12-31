package com.jherkenhoff.qalculate.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.jherkenhoff.qalculate.model.Settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private companion object {
        val ACTIVE_KEYPAD_INDEX = intPreferencesKey("active_keypad_index")
        val DECIMAL_SEPARATOR_KEY = stringPreferencesKey("decimal_separator")
        val ANGLE_UNIT_KEY = stringPreferencesKey("angle_unit")
        val MULTIPLICATION_SIGN_KEY = stringPreferencesKey("multiplication_sign")
        val DIVISION_SIGN_KEY = stringPreferencesKey("division_sign")
        val ABBREVIATE_NAMES_KEY = booleanPreferencesKey("abbreviate_names")
        val NEGATIVE_EXPONENTS_KEY = booleanPreferencesKey("negative_exponents")
        val SPACIEOUS_OUTPUT_KEY = booleanPreferencesKey("spacious_output")
        val APPROXIMATION_MODE_KEY = stringPreferencesKey("approximation_mode")
        val NUMERICAL_DISPLAY_MODE_KEY = stringPreferencesKey("numerical_display_mode")
        val NUMBER_FRACTION_FORMAT_KEY = stringPreferencesKey("number_fraction_format")
        val USE_DENOMINATOR_PREFIX_KEY = booleanPreferencesKey("use_denominator_prefix")
        val PLACE_UNITS_SEPARATELY = booleanPreferencesKey("place_units_separately")
        val PRESERVE_FORMAT_KEY = booleanPreferencesKey("preserve_format")
        val EXP_DISPLAY_KEY = stringPreferencesKey("exp_display")
        val INTERVAL_DISPLAY_KEY = stringPreferencesKey("interval_display")
        val DIGIT_GROUPING_KEY = booleanPreferencesKey("digit_grouping")
        val KEY_VIBRATION_KEY = booleanPreferencesKey("key_vibration")
    }

    inline fun <reified T : Enum<T>> String?.toEnum() : T? {
        return enumValues<T>().firstOrNull { it.name == this }
    }

    val settingsFlow: Flow<Settings> = dataStore.data.map { preferences ->

        return@map Settings(
            activeKeypadIndex = preferences[ACTIVE_KEYPAD_INDEX] ?: 0,
            decimalSeparator = preferences[DECIMAL_SEPARATOR_KEY].toEnum<Settings.DecimalSeparator>() ?: Settings.Default.decimalSeparator,
            angleUnit = preferences[ANGLE_UNIT_KEY].toEnum<Settings.AngleUnit>() ?: Settings.Default.angleUnit,
            multiplicationSign = preferences[MULTIPLICATION_SIGN_KEY].toEnum<Settings.MultiplicationSign>() ?: Settings.Default.multiplicationSign,
            divisionSign = preferences[DIVISION_SIGN_KEY].toEnum<Settings.DivisionSign>() ?: Settings.Default.divisionSign,
            abbreviateNames = preferences[ABBREVIATE_NAMES_KEY] ?: Settings.Default.abbreviateNames,
            negativeExponents = preferences[NEGATIVE_EXPONENTS_KEY] ?: Settings.Default.negativeExponents,
            spaciousOutput = preferences[SPACIEOUS_OUTPUT_KEY] ?: Settings.Default.spaciousOutput,
            approximationMode = preferences[APPROXIMATION_MODE_KEY].toEnum<Settings.ApproximationMode>() ?: Settings.Default.approximationMode,
            numericalDisplayMode = preferences[NUMERICAL_DISPLAY_MODE_KEY].toEnum<Settings.NumericalDisplayMode>() ?: Settings.Default.numericalDisplayMode,
            numberFractionFormat = preferences[NUMBER_FRACTION_FORMAT_KEY].toEnum<Settings.NumberFractionFormat>() ?: Settings.Default.numberFractionFormat,
            useDenominatorPrefix = preferences[USE_DENOMINATOR_PREFIX_KEY] ?: Settings.Default.useDenominatorPrefix,
            placeUnitsSeparately = preferences[PLACE_UNITS_SEPARATELY] ?: Settings.Default.placeUnitsSeparately,
            preserveFormat = preferences[PRESERVE_FORMAT_KEY] ?: Settings.Default.preserveFormat,
            expDisplay = preferences[EXP_DISPLAY_KEY].toEnum<Settings.ExpDisplay>() ?: Settings.Default.expDisplay,
            intervalDisplay = preferences[INTERVAL_DISPLAY_KEY].toEnum<Settings.IntervalDisplay>() ?: Settings.Default.intervalDisplay,
            digitGrouping = preferences[DIGIT_GROUPING_KEY] ?: Settings.Default.digitGrouping,
            keyVibration = preferences[KEY_VIBRATION_KEY] ?: Settings.Default.keyVibration,
        )
    }

    suspend fun updateSettings(settings: Settings) {
        dataStore.edit {
            it[ACTIVE_KEYPAD_INDEX] = settings.activeKeypadIndex
            it[DECIMAL_SEPARATOR_KEY] = settings.decimalSeparator.name
            it[ANGLE_UNIT_KEY] = settings.angleUnit.name
            it[MULTIPLICATION_SIGN_KEY] = settings.multiplicationSign.name
            it[DIVISION_SIGN_KEY] = settings.divisionSign.name
            it[ABBREVIATE_NAMES_KEY] = settings.abbreviateNames
            it[NEGATIVE_EXPONENTS_KEY] = settings.negativeExponents
            it[SPACIEOUS_OUTPUT_KEY] = settings.spaciousOutput
            it[APPROXIMATION_MODE_KEY] = settings.approximationMode.name
            it[NUMERICAL_DISPLAY_MODE_KEY] = settings.numericalDisplayMode.name
            it[NUMBER_FRACTION_FORMAT_KEY] = settings.numberFractionFormat.name
            it[USE_DENOMINATOR_PREFIX_KEY] = settings.useDenominatorPrefix
            it[PLACE_UNITS_SEPARATELY] = settings.placeUnitsSeparately
            it[PRESERVE_FORMAT_KEY] = settings.preserveFormat
            it[EXP_DISPLAY_KEY] = settings.expDisplay.name
            it[INTERVAL_DISPLAY_KEY] = settings.intervalDisplay.name
            it[DIGIT_GROUPING_KEY] = settings.digitGrouping
            it[KEY_VIBRATION_KEY] = settings.keyVibration
        }
    }
}