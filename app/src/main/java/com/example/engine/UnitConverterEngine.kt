package com.example.engine

data class UnitDef(
    val id: String,
    val name: String,
    val symbol: String,
    val toBaseFactor: Double // valueInBase = input * toBaseFactor (except Temperature)
)

data class UnitCategory(
    val id: String,
    val name: String,
    val units: List<UnitDef>,
    val isTemperature: Boolean = false
)

object UnitConverterEngine {

    val categories: List<UnitCategory> = listOf(
        UnitCategory(
            "length", "Length & Distance",
            listOf(
                UnitDef("mm", "Millimeter", "mm", 0.001),
                UnitDef("cm", "Centimeter", "cm", 0.01),
                UnitDef("m", "Meter", "m", 1.0),
                UnitDef("km", "Kilometer", "km", 1000.0),
                UnitDef("in", "Inch", "in", 0.0254),
                UnitDef("ft", "Foot", "ft", 0.3048),
                UnitDef("yd", "Yard", "yd", 0.9144),
                UnitDef("mi", "Mile", "mi", 1609.344),
                UnitDef("nm", "Nautical Mile", "nmi", 1852.0)
            )
        ),
        UnitCategory(
            "mass", "Mass & Weight",
            listOf(
                UnitDef("mg", "Milligram", "mg", 1e-6),
                UnitDef("g", "Gram", "g", 0.001),
                UnitDef("kg", "Kilogram", "kg", 1.0),
                UnitDef("t", "Metric Ton", "t", 1000.0),
                UnitDef("oz", "Ounce", "oz", 0.028349523125),
                UnitDef("lb", "Pound", "lb", 0.45359237)
            )
        ),
        UnitCategory(
            "temperature", "Temperature",
            listOf(
                UnitDef("C", "Celsius", "°C", 1.0),
                UnitDef("F", "Fahrenheit", "°F", 1.0),
                UnitDef("K", "Kelvin", "K", 1.0),
                UnitDef("R", "Rankine", "°R", 1.0)
            ),
            isTemperature = true
        ),
        UnitCategory(
            "area", "Area",
            listOf(
                UnitDef("mm2", "Sq Millimeter", "mm²", 1e-6),
                UnitDef("cm2", "Sq Centimeter", "cm²", 1e-4),
                UnitDef("m2", "Sq Meter", "m²", 1.0),
                UnitDef("km2", "Sq Kilometer", "km²", 1e6),
                UnitDef("ha", "Hectare", "ha", 10_000.0),
                UnitDef("acre", "Acre", "ac", 4046.8564224),
                UnitDef("ft2", "Sq Foot", "ft²", 0.09290304)
            )
        ),
        UnitCategory(
            "volume", "Volume",
            listOf(
                UnitDef("ml", "Milliliter", "mL", 0.001),
                UnitDef("l", "Liter", "L", 1.0),
                UnitDef("m3", "Cubic Meter", "m³", 1000.0),
                UnitDef("cm3", "Cubic Cm", "cm³", 0.001),
                UnitDef("gal", "US Gallon", "gal", 3.785411784),
                UnitDef("ft3", "Cubic Foot", "ft³", 28.316846592)
            )
        ),
        UnitCategory(
            "time", "Time",
            listOf(
                UnitDef("ms", "Millisecond", "ms", 0.001),
                UnitDef("s", "Second", "s", 1.0),
                UnitDef("min", "Minute", "min", 60.0),
                UnitDef("hr", "Hour", "hr", 3600.0),
                UnitDef("day", "Day", "d", 86400.0),
                UnitDef("wk", "Week", "wk", 604800.0)
            )
        ),
        UnitCategory(
            "speed", "Speed",
            listOf(
                UnitDef("ms", "Meters/sec", "m/s", 1.0),
                UnitDef("kmh", "Km/hour", "km/h", 1.0 / 3.6),
                UnitDef("mph", "Miles/hour", "mph", 0.44704),
                UnitDef("kn", "Knot", "kn", 0.514444444),
                UnitDef("fts", "Feet/sec", "ft/s", 0.3048)
            )
        ),
        UnitCategory(
            "acceleration", "Acceleration",
            listOf(
                UnitDef("ms2", "m/s²", "m/s²", 1.0),
                UnitDef("g0", "Standard Gravity", "g", 9.80665),
                UnitDef("fts2", "ft/s²", "ft/s²", 0.3048),
                UnitDef("gal", "Gal (cm/s²)", "Gal", 0.01)
            )
        ),
        UnitCategory(
            "force", "Force",
            listOf(
                UnitDef("N", "Newton", "N", 1.0),
                UnitDef("kN", "Kilonewton", "kN", 1000.0),
                UnitDef("dyne", "Dyne", "dyn", 1e-5),
                UnitDef("lbf", "Pound-force", "lbf", 4.448221615),
                UnitDef("kgf", "Kilogram-force", "kgf", 9.80665)
            )
        ),
        UnitCategory(
            "energy", "Energy",
            listOf(
                UnitDef("J", "Joule", "J", 1.0),
                UnitDef("kJ", "Kilojoule", "kJ", 1000.0),
                UnitDef("cal", "Calorie", "cal", 4.184),
                UnitDef("kcal", "Kilocalorie", "kcal", 4184.0),
                UnitDef("Wh", "Watt-hour", "Wh", 3600.0),
                UnitDef("kWh", "Kilowatt-hour", "kWh", 3_600_000.0),
                UnitDef("eV", "Electron-volt", "eV", 1.602176634e-19),
                UnitDef("BTU", "BTU", "BTU", 1055.05585)
            )
        ),
        UnitCategory(
            "power", "Power",
            listOf(
                UnitDef("mW", "Milliwatt", "mW", 0.001),
                UnitDef("W", "Watt", "W", 1.0),
                UnitDef("kW", "Kilowatt", "kW", 1000.0),
                UnitDef("MW", "Megawatt", "MW", 1_000_000.0),
                UnitDef("HP", "Horsepower (mech)", "hp", 745.699872)
            )
        ),
        UnitCategory(
            "pressure", "Pressure",
            listOf(
                UnitDef("Pa", "Pascal", "Pa", 1.0),
                UnitDef("kPa", "Kilopascal", "kPa", 1000.0),
                UnitDef("bar", "Bar", "bar", 100_000.0),
                UnitDef("atm", "Atmosphere", "atm", 101_325.0),
                UnitDef("psi", "PSI", "psi", 6894.75729),
                UnitDef("mmHg", "mmHg (Torr)", "mmHg", 133.322368)
            )
        ),
        UnitCategory(
            "density", "Density",
            listOf(
                UnitDef("kgm3", "kg/m³", "kg/m³", 1.0),
                UnitDef("gcm3", "g/cm³", "g/cm³", 1000.0),
                UnitDef("gl", "g/L", "g/L", 1.0),
                UnitDef("lbft3", "lb/ft³", "lb/ft³", 16.0184634)
            )
        ),
        UnitCategory(
            "frequency", "Frequency",
            listOf(
                UnitDef("Hz", "Hertz", "Hz", 1.0),
                UnitDef("kHz", "Kilohertz", "kHz", 1e3),
                UnitDef("MHz", "Megahertz", "MHz", 1e6),
                UnitDef("GHz", "Gigahertz", "GHz", 1e9),
                UnitDef("rpm", "RPM", "RPM", 1.0 / 60.0)
            )
        ),
        UnitCategory(
            "voltage", "Voltage",
            listOf(
                UnitDef("uV", "Microvolt", "µV", 1e-6),
                UnitDef("mV", "Millivolt", "mV", 1e-3),
                UnitDef("V", "Volt", "V", 1.0),
                UnitDef("kV", "Kilovolt", "kV", 1e3),
                UnitDef("MV", "Megavolt", "MV", 1e6)
            )
        ),
        UnitCategory(
            "current", "Electric Current",
            listOf(
                UnitDef("uA", "Microampere", "µA", 1e-6),
                UnitDef("mA", "Milliampere", "mA", 1e-3),
                UnitDef("A", "Ampere", "A", 1.0),
                UnitDef("kA", "Kiloampere", "kA", 1e3)
            )
        ),
        UnitCategory(
            "resistance", "Resistance",
            listOf(
                UnitDef("mOhm", "Milliohm", "mΩ", 1e-3),
                UnitDef("Ohm", "Ohm", "Ω", 1.0),
                UnitDef("kOhm", "Kilohm", "kΩ", 1e3),
                UnitDef("MOhm", "Megohm", "MΩ", 1e6)
            )
        ),
        UnitCategory(
            "capacitance", "Capacitance",
            listOf(
                UnitDef("pF", "Picofarad", "pF", 1e-12),
                UnitDef("nF", "Nanofarad", "nF", 1e-9),
                UnitDef("uF", "Microfarad", "µF", 1e-6),
                UnitDef("mF", "Millifarad", "mF", 1e-3),
                UnitDef("F", "Farad", "F", 1.0)
            )
        ),
        UnitCategory(
            "inductance", "Inductance",
            listOf(
                UnitDef("nH", "Nanohenry", "nH", 1e-9),
                UnitDef("uH", "Microhenry", "µH", 1e-6),
                UnitDef("mH", "Millihenry", "mH", 1e-3),
                UnitDef("H", "Henry", "H", 1.0)
            )
        ),
        UnitCategory(
            "data", "Data Storage",
            listOf(
                UnitDef("bit", "Bit", "b", 1.0 / 8.0),
                UnitDef("B", "Byte", "B", 1.0),
                UnitDef("KB", "Kilobyte (1024 B)", "KB", 1024.0),
                UnitDef("MB", "Megabyte", "MB", 1024.0 * 1024.0),
                UnitDef("GB", "Gigabyte", "GB", 1024.0 * 1024.0 * 1024.0),
                UnitDef("TB", "Terabyte", "TB", 1024.0 * 1024.0 * 1024.0 * 1024.0)
            )
        ),
        UnitCategory(
            "angle", "Angle",
            listOf(
                UnitDef("deg", "Degree", "°", 1.0),
                UnitDef("rad", "Radian", "rad", 180.0 / Math.PI),
                UnitDef("grad", "Gradian", "grad", 0.9),
                UnitDef("rev", "Revolution", "rev", 360.0)
            )
        ),
        UnitCategory(
            "si", "SI Prefixes",
            listOf(
                UnitDef("p", "pico (10⁻¹²)", "p", 1e-12),
                UnitDef("n", "nano (10⁻⁹)", "n", 1e-9),
                UnitDef("u", "micro (10⁻⁶)", "µ", 1e-6),
                UnitDef("m", "milli (10⁻³)", "m", 1e-3),
                UnitDef("c", "centi (10⁻²)", "c", 1e-2),
                UnitDef("base", "Base (10⁰)", "1", 1.0),
                UnitDef("k", "kilo (10³)", "k", 1e3),
                UnitDef("M", "mega (10⁶)", "M", 1e6),
                UnitDef("G", "giga (10⁹)", "G", 1e9),
                UnitDef("T", "tera (10¹²)", "T", 1e12)
            )
        )
    )

    fun convert(category: UnitCategory, value: Double, from: UnitDef, to: UnitDef): Double {
        if (!category.isTemperature) {
            val base = value * from.toBaseFactor
            return base / to.toBaseFactor
        }
        val celsius = when (from.id) {
            "C" -> value
            "F" -> (value - 32.0) * 5.0 / 9.0
            "K" -> value - 273.15
            "R" -> (value - 491.67) * 5.0 / 9.0
            else -> value
        }
        return when (to.id) {
            "C" -> celsius
            "F" -> celsius * 9.0 / 5.0 + 32.0
            "K" -> celsius + 273.15
            "R" -> (celsius + 273.15) * 9.0 / 5.0
            else -> celsius
        }
    }
}
