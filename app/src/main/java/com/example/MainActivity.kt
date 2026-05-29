package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MyApplicationTheme
import java.util.Locale
import kotlin.math.*

// MARK: - Data Models
data class FormulaVariable(
    val key: String,
    val symbol: String,
    val label: String,
    val unit: String
)

data class Formula(
    val id: String,
    val name: String,
    val relationStr: String,
    val variables: List<FormulaVariable>,
    val solver: (vars: Map<String, Double>, solveFor: String) -> Double
)

data class PhysicsSection(
    val id: String,
    val name: String,
    val description: String,
    val abbreviation: String,
    val formulas: List<Formula>
)

// MARK: - Safe Math Solver Helpers
object MathHelpers {
    fun safeDiv(num: Double, den: Double): Double = if (den == 0.0) throw ArithmeticException("Division by zero") else num / den
    fun safeSqrt(v: Double): Double = if (v < 0.0) throw ArithmeticException("Negative square root") else sqrt(v)
    fun safeAsin(v: Double): Double {
        if (abs(v) > 1.0) throw ArithmeticException("Asin domain error")
        return Math.toDegrees(asin(v))
    }
    fun safeAcos(v: Double): Double {
        if (abs(v) > 1.0) throw ArithmeticException("Acos domain error")
        return Math.toDegrees(acos(v))
    }
}

enum class AppLanguage {
    UKRAINIAN,
    ENGLISH
}

object Translator {
    fun translateSection(id: String, fallback: String, isAbbr: Boolean = false, isDesc: Boolean = false, lang: AppLanguage): String {
        if (lang == AppLanguage.UKRAINIAN) return fallback
        return when (id) {
            "kinematics" -> if (isAbbr) "KIN" else if (isDesc) "Determining position and velocity of point masses without forces" else "Kinematics"
            "dynamics" -> if (isAbbr) "DYN" else if (isDesc) "Causes of mechanical motion and static equilibrium conditions" else "Dynamics & Statics"
            "conservation" -> if (isAbbr) "CON" else if (isDesc) "Conservation of momentum and cumulative mechanical energy" else "Conservation Laws"
            "mkt" -> if (isAbbr) "MKT" else if (isDesc) "Thermodynamic state variables parsed from microparticle motion" else "Kinetic Theory"
            "thermodynamics" -> if (isAbbr) "THM" else if (isDesc) "Thermal processes, thermodynamic work, and efficiency of heat engines" else "Thermodynamics"
            "electrostatics" -> if (isAbbr) "ELS" else if (isDesc) "Interaction of stationary electric charges and electrostatic field" else "Electrostatics"
            "direct_current" -> if (isAbbr) "DIR" else if (isDesc) "Laws of electric current flow in conductors and electrical work" else "Direct Current"
            "magnetism" -> if (isAbbr) "MAG" else if (isDesc) "Interaction of conductors with current in magnetic fields and EM induction" else "Magnetism"
            "oscillations" -> if (isAbbr) "OSC" else if (isDesc) "Periodic oscillatory processes in elastic and electromagnetic media" else "Oscillations & Waves"
            "optics" -> if (isAbbr) "OPT" else if (isDesc) "Laws of refraction, reflection, and converging/diverging lens optics" else "Optics"
            "quantum" -> if (isAbbr) "QNT" else if (isDesc) "Energy properties of microworld, photoelectric effect, and radioactive decay" else "Quantum & Nuclear"
            "relativity" -> if (isAbbr) "REL" else if (isDesc) "Relativistic time dilation effects and mass-energy equivalence" else "Relativity"
            else -> fallback
        }
    }

    fun translateFormula(id: String, fallback: String, lang: AppLanguage): String {
        if (lang == AppLanguage.UKRAINIAN) return fallback
        return when (id) {
            "uni_motion" -> "Uniform Motion"
            "acc_motion" -> "Accelerated Motion"
            "angle_vel" -> "Angular Velocity"
            "newton_2" -> "Newton's Second Law"
            "gravity_law" -> "Law of Universal Gravitation"
            "friction" -> "Sliding Friction Force"
            "moment" -> "Torque / Force Moment"
            "impulse" -> "Momentum"
            "kinetic_en" -> "Kinetic Energy"
            "potential_en" -> "Potential Energy"
            "hydrostatic" -> "Hydrostatic Pressure"
            "gas_state" -> "Ideal Gas Law"
            "mean_energy" -> "Mean Kinetic Energy of Molecules"
            "mkt_base" -> "Basic Equation of Kinetic Theory"
            "thermo_1" -> "First Law of Thermodynamics"
            "heating" -> "Heating / Cooling Equation"
            "efficiency" -> "Heat Engine Efficiency"
            "coulomb" -> "Coulomb's Law"
            "field_int" -> "Electric Field Intensity"
            "capacitance" -> "Capacitor Capacitance"
            "ohm" -> "Ohm's Law"
            "resistance" -> "Conductor Resistance"
            "joule_lenz" -> "Joule-Lenz Law"
            "power" -> "Electric Power"
            "ampere" -> "Ampere Force"
            "lorentz" -> "Lorentz Force"
            "flux" -> "Magnetic Flux"
            "faraday" -> "Faraday's Law of Induction"
            "thread_pend" -> "Simple/Thread Pendulum"
            "spring_pend" -> "Spring Pendulum"
            "thomson" -> "Thomson Formula (LC Circuit)"
            "wave_speed" -> "Wave Velocity"
            "snell" -> "Snell's Law of Refraction"
            "lens" -> "Thin Lens Equation"
            "lens_power" -> "Optical Power of Lens"
            "photon" -> "Photon Energy"
            "photoeffect" -> "Einstein Photoelectric Equation"
            "de_broglie" -> "De Broglie Wavelength"
            "decay" -> "Law of Radioactive Decay"
            "einstein_energy" -> "Einstein Mass-Energy Relation"
            "time_dilation" -> "Relativistic Time Dilation"
            else -> fallback
        }
    }

    fun translateLabel(label: String, lang: AppLanguage): String {
        if (lang == AppLanguage.UKRAINIAN) return label
        return when (label.trim()) {
            "Шлях" -> "Distance"
            "Швидкість" -> "Velocity"
            "Час" -> "Time"
            "Початкова швидкість" -> "Initial speed"
            "Прискорення" -> "Acceleration"
            "Час руху" -> "Travel time"
            "Кутова швидкість" -> "Angular velocity"
            "Кут повороту" -> "Rotation angle"
            "Рівнодійна сила" -> "Net force"
            "Маса тіла" -> "Body mass"
            "Сила притягання" -> "Gravitational force"
            "Маса першого тіла" -> "Mass of body 1"
            "Маса другого тіла" -> "Mass of body 2"
            "Відстань між центрами" -> "Distance between centers"
            "Сила тертя" -> "Friction force"
            "Коефіцієнт тертя" -> "Friction coefficient"
            "Сила реакції опори" -> "Normal force"
            "Момент сили" -> "Torque moment"
            "Сила" -> "Force"
            "Плече сили" -> "Lever arm"
            "Імпульс тіла" -> "Momentum"
            "Кінетична енергія" -> "Kinetic energy"
            "Потенційна енергія" -> "Potential energy"
            "Висота" -> "Height"
            "Гідростатичний тиск" -> "Hydrostatic pressure"
            "Густина рідини" -> "Liquid density"
            "Площа" -> "Area"
            "Об'єм" -> "Volume"
            "Температура" -> "Temperature"
            "Кількість речовини" -> "Amount of substance"
            "Тиск газу" -> "Gas pressure"
            "Середня кінетична енергія" -> "Mean kinetic energy"
            "Концентрація молекул" -> "Molecules concentration"
            "Внутрішня енергія" -> "Internal energy"
            "Кількість теплоти" -> "Heat quantity"
            "Питома теплоємність" -> "Specific heat"
            "Різниця температур" -> "Temperature difference"
            "Корисна робота" -> "Useful work"
            "Затрачена теплота" -> "Input heat"
            "ККД" -> "Efficiency"
            "Заряд" -> "Charge"
            "Напруженість поля" -> "Field intensity"
            "Ємність конденсатора" -> "Capacitor capacitance"
            "Різниця потенціалів" -> "Potential difference"
            "Сила струму" -> "Current"
            "Напруга" -> "Voltage"
            "Опір" -> "Resistance"
            "Питомий опір" -> "Resistivity"
            "Довжина провідника" -> "Conductor length"
            "Робота струму" -> "Electric work"
            "Потужність струму" -> "Electric power"
            "Магнітна індукція" -> "Magnetic induction"
            "Довжина провідника в полі" -> "Conductor length in field"
            "Кут" -> "Angle"
            "Магнітний потік" -> "Magnetic flux"
            "ЕРС індукції" -> "Induced EMF"
            "Період коливань" -> "Oscillation period"
            "Жорсткість пружини" -> "Spring stiffness"
            "Індуктивність" -> "Inductance"
            "Довжина хвилі" -> "Wavelength"
            "Потужність лінзи" -> "Lens optical power"
            "Фокусна відстань" -> "Focal length"
            "Кут падіння" -> "Angle of incidence"
            "Кут заломлення" -> "Angle of refraction"
            "Енергія фотона" -> "Photon energy"
            "Робота виходу" -> "Work function"
            "Затримуюча напруга" -> "Stopping voltage"
            "Довжина хвилі де Бройля" -> "De Broglie wavelength"
            "Період напіврозпаду" -> "Half-life period"
            "Енергія спокою" -> "Rest energy"
            "Час спокою" -> "Proper lifetime"
            "Релятивістський час" -> "Relativistic time"
            else -> label
        }
    }

    fun translateUnit(unit: String, lang: AppLanguage): String {
        if (lang == AppLanguage.UKRAINIAN) return unit
        return when (unit.trim()) {
            "м" -> "m"
            "м/с" -> "m/s"
            "с" -> "s"
            "м/с²" -> "m/s²"
            "рад/с" -> "rad/s"
            "рад" -> "rad"
            "Н" -> "N"
            "кг" -> "kg"
            "Н·м" -> "N·m"
            "кг·м/с" -> "kg·m/s"
            "Дж" -> "J"
            "Па" -> "Pa"
            "кг/м³" -> "kg/m³"
            "м²" -> "m²"
            "м³" -> "m³"
            "моль" -> "mol"
            "Дж/К" -> "J/K"
            "Дж/(моль·К)" -> "J/(mol·K)"
            "1/м³" -> "1/m³"
            "Дж/(кг·К)" -> "J/(kg·K)"
            "К" -> "K"
            "В" -> "V"
            "Ф" -> "F"
            "А" -> "A"
            "Ом" -> "Ohm"
            "Ом·м" -> "Ohm·m"
            "Вт" -> "W"
            "Тл" -> "T"
            "Вб" -> "Wb"
            "кг·м²/с" -> "kg·m²/s"
            "Н/м" -> "N/m"
            "Гн" -> "H"
            "Гц" -> "Hz"
            "дптр" -> "dpt"
            "еВ" -> "eV"
            "Дж·с" -> "J·s"
            else -> unit
        }
    }

    fun translateUI(key: String, lang: AppLanguage): String {
        return when (key) {
            "SUBTITLE" -> if (lang == AppLanguage.UKRAINIAN) "Суворий інженерний калькулятор з фізики • 12 розділів" else "Rigorous engineering physics calculator • 12 sections"
            "SECTIONS_TITLE" -> if (lang == AppLanguage.UKRAINIAN) "РОЗДІЛИ ФІЗИКИ (12)" else "PHYSICS SECTIONS (12)"
            "FORMULAS_TITLE" -> if (lang == AppLanguage.UKRAINIAN) "ФОРМУЛИ" else "FORMULAS"
            "FORMULA_SINGULAR" -> if (lang == AppLanguage.UKRAINIAN) "формули" else "formulas"
            "FORMULAS_PLURAL" -> if (lang == AppLanguage.UKRAINIAN) "формул" else "formulas"
            "CALCULATION" -> if (lang == AppLanguage.UKRAINIAN) "Обчислення" else "Calculation"
            "ACTIVE_FORMULA" -> if (lang == AppLanguage.UKRAINIAN) "АКТИВНА ФОРМУЛА" else "ACTIVE FORMULA"
            "SOLVE_FOR" -> if (lang == AppLanguage.UKRAINIAN) "ШУКАНА ВЕЛИЧИНА (ШУКАЄМО):" else "TARGET VARIABLE (SOLVING FOR):"
            "SOLVE_FOR_BTN" -> if (lang == AppLanguage.UKRAINIAN) "ШУКАТИ" else "SOLVE FOR"
            "INPUT_DATA" -> if (lang == AppLanguage.UKRAINIAN) "ВХІДНІ ДАНІ:" else "INPUT DATA:"
            "RESULT_LABEL" -> if (lang == AppLanguage.UKRAINIAN) "РОЗРАХОВАНИЙ РЕЗУЛЬТАТ" else "CALCULATED RESULT"
            "ERROR_LABEL" -> if (lang == AppLanguage.UKRAINIAN) "ПОМИЛКА ОБЧИСЛЕННЯ" else "CALCULATION ERROR"
            "ENTER_ALL_DATA" -> if (lang == AppLanguage.UKRAINIAN) "Введіть усі відомі дані" else "Enter all known data"
            "PARSE_ERROR" -> if (lang == AppLanguage.UKRAINIAN) "Помилка вхідних даних" else "Input data error"
            "AWAITING_NUMERIC" -> if (lang == AppLanguage.UKRAINIAN) "Очікування числових значень..." else "Awaiting numeric values..."
            "SI_UNIT" -> if (lang == AppLanguage.UKRAINIAN) "Одиниця в СІ" else "SI unit"
            "DIMENSIONLESS" -> if (lang == AppLanguage.UKRAINIAN) "Безрозмірна величина" else "Dimensionless quantity"
            "CONSTANTS_TITLE" -> if (lang == AppLanguage.UKRAINIAN) "Константи та зауваження:" else "Constants and notes:"
            "CONSTANTS_DESC" -> if (lang == AppLanguage.UKRAINIAN) "Константи g = 9.81 м/с², G = 6.674·10⁻¹¹ Н·м²/кг², R = 8.314 Дж/(моль·К), k_B = 1.38·10⁻²³ Дж/К, h = 6.626·10⁻³⁴ Дж·с, c = 2.998·10⁸ м/с інтегровані в додаток та обчислюються автоматично." else "Constants g = 9.81 m/s², G = 6.674·10⁻¹¹ N·m²/kg², R = 8.314 J/(mol·K), k_B = 1.38·10⁻²³ J/K, h = 6.626·10⁻³⁴ J·s, c = 2.998·10⁸ m/s are integrated into application and calculated automatically."
            "BACK" -> if (lang == AppLanguage.UKRAINIAN) "Назад" else "Back"
            "SELECT" -> if (lang == AppLanguage.UKRAINIAN) "Вибрати" else "Select"
            "SECTIONS_HEADER" -> if (lang == AppLanguage.UKRAINIAN) "Розділи Фізики" else "Physics Sections"
            "CHOOSE_FORMULA" -> if (lang == AppLanguage.UKRAINIAN) "Оберіть Формулу" else "Choose Formula"
            "THEME_DARK" -> if (lang == AppLanguage.UKRAINIAN) "Темна ТЕМА" else "Dark THEME"
            "THEME_LIGHT" -> if (lang == AppLanguage.UKRAINIAN) "Світла ТЕМА" else "Light THEME"
            "LANG_LABEL" -> if (lang == AppLanguage.UKRAINIAN) "МОВА" else "LANGUAGE"
            else -> key
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PhysicsCalculatorApp()
        }
    }
}

// MARK: - Physics Sections Database
val physicsSectionsList = listOf(
    PhysicsSection(
        id = "kinematics",
        name = "Кінематика",
        description = "Визначення положення та швидкості матеріальних точок поза силами",
        abbreviation = "КІН",
        formulas = listOf(
            Formula(
                id = "uni_motion",
                name = "Рівномірний рух",
                relationStr = "s = v · t",
                variables = listOf(
                    FormulaVariable("s", "s", "Шлях", "м"),
                    FormulaVariable("v", "v", "Швидкість", "м/с"),
                    FormulaVariable("t", "t", "Час", "с")
                ),
                solver = { m, target ->
                    val s = m["s"] ?: 0.0; val v = m["v"] ?: 0.0; val t = m["t"] ?: 0.0
                    when (target) {
                        "s" -> v * t
                        "v" -> MathHelpers.safeDiv(s, t)
                        "t" -> MathHelpers.safeDiv(s, v)
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "acc_motion",
                name = "Рівноприскорений рух",
                relationStr = "s = v₀·t + (a·t²)/2",
                variables = listOf(
                    FormulaVariable("s", "s", "Шлях", "м"),
                    FormulaVariable("v0", "v₀", "Початкова швидкість", "м/с"),
                    FormulaVariable("a", "a", "Прискорення", "м/с²"),
                    FormulaVariable("t", "t", "Час руху", "с")
                ),
                solver = { m, target ->
                    val s = m["s"] ?: 0.0; val v0 = m["v0"] ?: 0.0; val a = m["a"] ?: 0.0; val t = m["t"] ?: 0.0
                    when (target) {
                        "s" -> v0 * t + 0.5 * a * t * t
                        "v0" -> MathHelpers.safeDiv(s - 0.5 * a * t * t, t)
                        "a" -> MathHelpers.safeDiv(2.0 * (s - v0 * t), t * t)
                        "t" -> {
                            if (a == 0.0) {
                                MathHelpers.safeDiv(s, v0)
                            } else {
                                val d = v0 * v0 + 2.0 * a * s
                                if (d < 0.0) throw ArithmeticException("Discriminant < 0")
                                val t1 = (-v0 + sqrt(d)) / a
                                val t2 = (-v0 - sqrt(d)) / a
                                val roots = listOf(t1, t2).filter { it >= 0.0 }
                                if (roots.isEmpty()) throw ArithmeticException("No positive time") else roots.maxOrNull() ?: 0.0
                            }
                        }
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "angle_vel",
                name = "Кутова швидкість",
                relationStr = "ω = φ / t",
                variables = listOf(
                    FormulaVariable("omega", "ω", "Кутова швидкість", "рад/с"),
                    FormulaVariable("phi", "φ", "Кут повороту", "рад"),
                    FormulaVariable("t", "t", "Час", "с")
                ),
                solver = { m, target ->
                    val omega = m["omega"] ?: 0.0; val phi = m["phi"] ?: 0.0; val t = m["t"] ?: 0.0
                    when (target) {
                        "omega" -> MathHelpers.safeDiv(phi, t)
                        "phi" -> omega * t
                        "t" -> MathHelpers.safeDiv(phi, omega)
                        else -> 0.0
                    }
                }
            )
        )
    ),
    PhysicsSection(
        id = "dynamics",
        name = "Динаміка та Статика",
        description = "Причини виникнення механічного руху та умови рівноваги сил",
        abbreviation = "ДИН",
        formulas = listOf(
            Formula(
                id = "newton_2",
                name = "Другий закон Ньютона",
                relationStr = "F = m · a",
                variables = listOf(
                    FormulaVariable("F", "F", "Рівнодійна сила", "Н"),
                    FormulaVariable("m", "m", "Маса тіла", "кг"),
                    FormulaVariable("a", "a", "Прискорення", "м/с²")
                ),
                solver = { m, target ->
                    val f = m["F"] ?: 0.0; val mass = m["m"] ?: 0.0; val accel = m["a"] ?: 0.0
                    when (target) {
                        "F" -> mass * accel
                        "m" -> MathHelpers.safeDiv(f, accel)
                        "a" -> MathHelpers.safeDiv(f, mass)
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "gravity_law",
                name = "Закон Всесвітнього тяжіння",
                relationStr = "F = G · (m₁ · m₂) / r²",
                variables = listOf(
                    FormulaVariable("F", "F", "Сила притягання", "Н"),
                    FormulaVariable("m1", "m₁", "Маса першого тіла", "кг"),
                    FormulaVariable("m2", "m₂", "Маса другого тіла", "кг"),
                    FormulaVariable("r", "r", "Відстань між центрами", "м")
                ),
                solver = { m, target ->
                    val g = 6.6743e-11
                    val f = m["F"] ?: 0.0; val m1 = m["m1"] ?: 0.0; val m2 = m["m2"] ?: 0.0; val r = m["r"] ?: 0.0
                    when (target) {
                        "F" -> MathHelpers.safeDiv(g * m1 * m2, r * r)
                        "m1" -> MathHelpers.safeDiv(f * r * r, g * m2)
                        "m2" -> MathHelpers.safeDiv(f * r * r, g * m1)
                        "r" -> MathHelpers.safeSqrt(MathHelpers.safeDiv(g * m1 * m2, f))
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "friction",
                name = "Сила тертя ковзання",
                relationStr = "F_тертя = μ · N",
                variables = listOf(
                    FormulaVariable("F", "F_тертя", "Сила тертя", "Н"),
                    FormulaVariable("mu", "μ", "Коефіцієнт тертя", ""),
                    FormulaVariable("N", "N", "Сила реакції опори", "Н")
                ),
                solver = { m, target ->
                    val f = m["F"] ?: 0.0; val mu = m["mu"] ?: 0.0; val n = m["N"] ?: 0.0
                    when (target) {
                        "F" -> mu * n
                        "mu" -> MathHelpers.safeDiv(f, n)
                        "N" -> MathHelpers.safeDiv(f, mu)
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "moment",
                name = "Момент сили",
                relationStr = "M = F · d",
                variables = listOf(
                    FormulaVariable("M", "M", "Момент сили", "Н·м"),
                    FormulaVariable("F", "F", "Сила", "Н"),
                    FormulaVariable("d", "d", "Плече сили", "м")
                ),
                solver = { m, target ->
                    val mom = m["M"] ?: 0.0; val f = m["F"] ?: 0.0; val d = m["d"] ?: 0.0
                    when (target) {
                        "M" -> f * d
                        "F" -> MathHelpers.safeDiv(mom, d)
                        "d" -> MathHelpers.safeDiv(mom, f)
                        else -> 0.0
                    }
                }
            )
        )
    ),
    PhysicsSection(
        id = "conservation",
        name = "Збереження та Гідро",
        description = "Закони зміни імпульсу та енергії, основи тиску рідин",
        abbreviation = "ЗБЕ",
        formulas = listOf(
            Formula(
                id = "impulse",
                name = "Імпульс тіла",
                relationStr = "p = m · v",
                variables = listOf(
                    FormulaVariable("p", "p", "Імпульс тіла", "кг·м/с"),
                    FormulaVariable("m", "m", "Маса", "кг"),
                    FormulaVariable("v", "v", "Швидкість", "м/с")
                ),
                solver = { m, target ->
                    val p = m["p"] ?: 0.0; val mass = m["m"] ?: 0.0; val v = m["v"] ?: 0.0
                    when (target) {
                        "p" -> mass * v
                        "m" -> MathHelpers.safeDiv(p, v)
                        "v" -> MathHelpers.safeDiv(p, mass)
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "kinetic_en",
                name = "Кінетична енергія",
                relationStr = "E_k = (m · v²) / 2",
                variables = listOf(
                    FormulaVariable("Ek", "E_k", "Кінетична енергія", "Дж"),
                    FormulaVariable("m", "m", "Маса", "кг"),
                    FormulaVariable("v", "v", "Швидкість", "м/с")
                ),
                solver = { m, target ->
                    val ek = m["Ek"] ?: 0.0; val mass = m["m"] ?: 0.0; val v = m["v"] ?: 0.0
                    when (target) {
                        "Ek" -> 0.5 * mass * v * v
                        "m" -> MathHelpers.safeDiv(2.0 * ek, v * v)
                        "v" -> MathHelpers.safeSqrt(MathHelpers.safeDiv(2.0 * ek, mass))
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "potential_en",
                name = "Потенційна енергія",
                relationStr = "E_p = m · g · h",
                variables = listOf(
                    FormulaVariable("Ep", "E_p", "Потенційна енергія", "Дж"),
                    FormulaVariable("m", "m", "Маса", "кг"),
                    FormulaVariable("h", "h", "Висота підйому", "м")
                ),
                solver = { m, target ->
                    val g = 9.81
                    val ep = m["Ep"] ?: 0.0; val mass = m["m"] ?: 0.0; val h = m["h"] ?: 0.0
                    when (target) {
                        "Ep" -> mass * g * h
                        "m" -> MathHelpers.safeDiv(ep, g * h)
                        "h" -> MathHelpers.safeDiv(ep, g * mass)
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "hydrostatic",
                name = "Тиск гідростатичний",
                relationStr = "P = ρ · g · h",
                variables = listOf(
                    FormulaVariable("P", "P", "Гідростатичний тиск", "Па"),
                    FormulaVariable("rho", "ρ", "Густина рідини", "кг/м³"),
                    FormulaVariable("h", "h", "Глибина стовпа", "м")
                ),
                solver = { m, target ->
                    val g = 9.81
                    val p = m["P"] ?: 0.0; val rho = m["rho"] ?: 0.0; val h = m["h"] ?: 0.0
                    when (target) {
                        "P" -> rho * g * h
                        "rho" -> MathHelpers.safeDiv(p, g * h)
                        "h" -> MathHelpers.safeDiv(p, g * rho)
                        else -> 0.0
                    }
                }
            )
        )
    ),
    PhysicsSection(
        id = "mkt",
        name = "МКТ Реальних Газів",
        description = "Рівняння станів молекул, температури та зв'язків тиску",
        abbreviation = "МКТ",
        formulas = listOf(
            Formula(
                id = "gas_state",
                name = "Рівняння Менделєєва-Клапейрона",
                relationStr = "P · V = ν · R · T",
                variables = listOf(
                    FormulaVariable("P", "P", "Тиск газу", "Па"),
                    FormulaVariable("V", "V", "Об'єм газу", "м³"),
                    FormulaVariable("nu", "ν", "Кількість речовини", "моль"),
                    FormulaVariable("T", "T", "Температура", "К")
                ),
                solver = { m, target ->
                    val r = 8.314
                    val p = m["P"] ?: 0.0; val v = m["V"] ?: 0.0; val nu = m["nu"] ?: 0.0; val t = m["T"] ?: 0.0
                    when (target) {
                        "P" -> MathHelpers.safeDiv(nu * r * t, v)
                        "V" -> MathHelpers.safeDiv(nu * r * t, p)
                        "nu" -> MathHelpers.safeDiv(p * v, r * t)
                        "T" -> MathHelpers.safeDiv(p * v, nu * r)
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "mean_energy",
                name = "Середня кінетична енергія",
                relationStr = "E = (3/2) · k_B · T",
                variables = listOf(
                    FormulaVariable("E", "E", "Енергія теплового руху", "Дж"),
                    FormulaVariable("T", "T", "Абсолютна температура", "К")
                ),
                solver = { m, target ->
                    val kb = 1.38e-23
                    val e = m["E"] ?: 0.0; val t = m["T"] ?: 0.0
                    when (target) {
                        "E" -> 1.5 * kb * t
                        "T" -> MathHelpers.safeDiv(e, 1.5 * kb)
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "mkt_base",
                name = "Основне рівняння МКТ",
                relationStr = "P = (1/3) · ρ · v²",
                variables = listOf(
                    FormulaVariable("P", "P", "Тиск газу", "Па"),
                    FormulaVariable("rho", "ρ", "Густина газу", "кг/м³"),
                    FormulaVariable("v", "v", "Швидкість молекул", "м/с")
                ),
                solver = { m, target ->
                    val p = m["P"] ?: 0.0; val rho = m["rho"] ?: 0.0; val v = m["v"] ?: 0.0
                    when (target) {
                        "P" -> (1.0 / 3.0) * rho * v * v
                        "rho" -> MathHelpers.safeDiv(3.0 * p, v * v)
                        "v" -> MathHelpers.safeSqrt(MathHelpers.safeDiv(3.0 * p, rho))
                        else -> 0.0
                    }
                }
            )
        )
    ),
    PhysicsSection(
        id = "thermodynamics",
        name = "Термодинаміка",
        description = "Перерозподіли внутрішньої енергії та енергетична ефективність",
        abbreviation = "ТЕР",
        formulas = listOf(
            Formula(
                id = "thermo_1",
                name = "Перший закон термодинаміки",
                relationStr = "Q = ΔU + A",
                variables = listOf(
                    FormulaVariable("Q", "Q", "Кількість теплоти", "Дж"),
                    FormulaVariable("dU", "ΔU", "Зміна внутр. енергії", "Дж"),
                    FormulaVariable("A", "A", "Робота розширення газу", "Дж")
                ),
                solver = { m, target ->
                    val q = m["Q"] ?: 0.0; val du = m["dU"] ?: 0.0; val a = m["A"] ?: 0.0
                    when (target) {
                        "Q" -> du + a
                        "dU" -> q - a
                        "A" -> q - du
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "heating",
                name = "Нагрівання або охолодження",
                relationStr = "Q = c · m · ΔT",
                variables = listOf(
                    FormulaVariable("Q", "Q", "Кількість теплоти", "Дж"),
                    FormulaVariable("c", "c", "Питома теплоємність", "Дж/(кг·К)"),
                    FormulaVariable("m", "m", "Маса речовини", "кг"),
                    FormulaVariable("dT", "ΔT", "Різниця температур", "К")
                ),
                solver = { m, target ->
                    val q = m["Q"] ?: 0.0; val c = m["c"] ?: 0.0; val mass = m["m"] ?: 0.0; val dt = m["dT"] ?: 0.0
                    when (target) {
                        "Q" -> c * mass * dt
                        "c" -> MathHelpers.safeDiv(q, mass * dt)
                        "m" -> MathHelpers.safeDiv(q, c * dt)
                        "dT" -> MathHelpers.safeDiv(q, c * mass)
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "efficiency",
                name = "Коефіцієнт корисної дії Карно",
                relationStr = "η = (T_нагр - T_хол) / T_нагр",
                variables = listOf(
                    FormulaVariable("eta", "η", "ККД (частка)", ""),
                    FormulaVariable("Th", "T_нагр", "Температура нагрівника", "К"),
                    FormulaVariable("Tc", "T_хол", "Температура холодильника", "К")
                ),
                solver = { m, target ->
                    val eta = m["eta"] ?: 0.0; val th = m["Th"] ?: 0.0; val tc = m["Tc"] ?: 0.0
                    when (target) {
                        "eta" -> MathHelpers.safeDiv(th - tc, th)
                        "Th" -> MathHelpers.safeDiv(tc, 1.0 - eta)
                        "Tc" -> th * (1.0 - eta)
                        else -> 0.0
                    }
                }
            )
        )
    ),
    PhysicsSection(
        id = "electrostatics",
        name = "Електростатика",
        description = "Взаємодії нерухомих точкових електричних зарядів",
        abbreviation = "ЕЛС",
        formulas = listOf(
            Formula(
                id = "coulomb",
                name = "Закон Кулона",
                relationStr = "F = k · (q₁ · q₂) / r²",
                variables = listOf(
                    FormulaVariable("F", "F", "Кулонівська сила", "Н"),
                    FormulaVariable("q1", "q₁", "Заряд q₁", "Кл"),
                    FormulaVariable("q2", "q₂", "Заряд q₂", "Кл"),
                    FormulaVariable("r", "r", "Відстань між зарядами", "м")
                ),
                solver = { m, target ->
                    val k = 8.988e9
                    val f = m["F"] ?: 0.0; val q1 = m["q1"] ?: 0.0; val q2 = m["q2"] ?: 0.0; val r = m["r"] ?: 0.0
                    when (target) {
                        "F" -> MathHelpers.safeDiv(k * q1 * q2, r * r)
                        "q1" -> MathHelpers.safeDiv(f * r * r, k * q2)
                        "q2" -> MathHelpers.safeDiv(f * r * r, k * q1)
                        "r" -> MathHelpers.safeSqrt(MathHelpers.safeDiv(k * q1 * q2, f))
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "field_int",
                name = "Напруженість електрополя",
                relationStr = "E = F / q",
                variables = listOf(
                    FormulaVariable("E", "E", "Напруженість поля", "Н/Кл"),
                    FormulaVariable("F", "F", "Електросила", "Н"),
                    FormulaVariable("q", "q", "Випробувальний заряд", "Кл")
                ),
                solver = { m, target ->
                    val e = m["E"] ?: 0.0; val f = m["F"] ?: 0.0; val q = m["q"] ?: 0.0
                    when (target) {
                        "E" -> MathHelpers.safeDiv(f, q)
                        "F" -> e * q
                        "q" -> MathHelpers.safeDiv(f, e)
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "capacitance",
                name = "Електроємність провідника",
                relationStr = "C = q / U",
                variables = listOf(
                    FormulaVariable("C", "C", "Електроємність", "Ф"),
                    FormulaVariable("q", "q", "Акумульований заряд", "Кл"),
                    FormulaVariable("U", "U", "Напруга", "В")
                ),
                solver = { m, target ->
                    val c = m["C"] ?: 0.0; val q = m["q"] ?: 0.0; val u = m["U"] ?: 0.0
                    when (target) {
                        "C" -> MathHelpers.safeDiv(q, u)
                        "q" -> c * u
                        "U" -> MathHelpers.safeDiv(q, c)
                        else -> 0.0
                    }
                }
            )
        )
    ),
    PhysicsSection(
        id = "direct_current",
        name = "Постійний Струм",
        description = "Кількісні закони протікання заряджених частинок у колах",
        abbreviation = "СТР",
        formulas = listOf(
            Formula(
                id = "ohm",
                name = "Закон Ома для ділянки кола",
                relationStr = "I = U / R",
                variables = listOf(
                    FormulaVariable("I", "I", "Сила струму", "А"),
                    FormulaVariable("U", "U", "Різниця потенціалів", "В"),
                    FormulaVariable("R", "R", "Активний опір", "Ом")
                ),
                solver = { m, target ->
                    val i = m["I"] ?: 0.0; val u = m["U"] ?: 0.0; val r = m["R"] ?: 0.0
                    when (target) {
                        "I" -> MathHelpers.safeDiv(u, r)
                        "U" -> i * r
                        "R" -> MathHelpers.safeDiv(u, i)
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "resistance",
                name = "Опір лінійного провідника",
                relationStr = "R = ρ · l / S",
                variables = listOf(
                    FormulaVariable("R", "R", "Електричний опір", "Ом"),
                    FormulaVariable("rho", "ρ", "Питомий опір металу", "Ом·м"),
                    FormulaVariable("l", "l", "Довжина матеріалу", "м"),
                    FormulaVariable("S", "S", "Площа перерізу провідника", "м²")
                ),
                solver = { m, target ->
                    val r = m["R"] ?: 0.0; val rho = m["rho"] ?: 0.0; val l = m["l"] ?: 0.0; val s = m["S"] ?: 0.0
                    when (target) {
                        "R" -> MathHelpers.safeDiv(rho * l, s)
                        "rho" -> MathHelpers.safeDiv(r * s, l)
                        "l" -> MathHelpers.safeDiv(r * s, rho)
                        "S" -> MathHelpers.safeDiv(rho * l, r)
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "joule_lenz",
                name = "Закон Джоуля-Ленца",
                relationStr = "Q = I² · R · t",
                variables = listOf(
                    FormulaVariable("Q", "Q", "Кількість виділеного тепла", "Дж"),
                    FormulaVariable("I", "I", "Сила струму", "А"),
                    FormulaVariable("R", "R", "Опір нагрівача", "Ом"),
                    FormulaVariable("t", "t", "Час протікання", "с")
                ),
                solver = { m, target ->
                    val q = m["Q"] ?: 0.0; val i = m["I"] ?: 0.0; val r = m["R"] ?: 0.0; val t = m["t"] ?: 0.0
                    when (target) {
                        "Q" -> i * i * r * t
                        "I" -> MathHelpers.safeSqrt(MathHelpers.safeDiv(q, r * t))
                        "R" -> MathHelpers.safeDiv(q, i * i * t)
                        "t" -> MathHelpers.safeDiv(q, i * i * r)
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "power",
                name = "Електрична потужність струму",
                relationStr = "P = I · U",
                variables = listOf(
                    FormulaVariable("P", "P", "Потужність струму", "Вт"),
                    FormulaVariable("I", "I", "Сила струму", "А"),
                    FormulaVariable("U", "U", "Робоча напруга", "В")
                ),
                solver = { m, target ->
                    val p = m["P"] ?: 0.0; val i = m["I"] ?: 0.0; val u = m["U"] ?: 0.0
                    when (target) {
                        "P" -> i * u
                        "I" -> MathHelpers.safeDiv(p, u)
                        "U" -> MathHelpers.safeDiv(p, i)
                        else -> 0.0
                    }
                }
            )
        )
    ),
    PhysicsSection(
        id = "magnetism",
        name = "Магнетизм та ЕМ Індукція",
        description = "Вплив індукційних полів на рухомі струми та ЕРС Фарадея",
        abbreviation = "МАГ",
        formulas = listOf(
            Formula(
                id = "ampere",
                name = "Сила Ампера",
                relationStr = "F_A = B · I · L · sin(α)",
                variables = listOf(
                    FormulaVariable("Fa", "F_A", "Сила Ампера", "Н"),
                    FormulaVariable("B", "B", "Вектор магнітної індукції", "Тл"),
                    FormulaVariable("I", "I", "Сила провідникового струму", "А"),
                    FormulaVariable("L", "L", "Активна довжина", "м"),
                    FormulaVariable("alpha", "α", "Кут контуру до поля", "°")
                ),
                solver = { m, target ->
                    val fa = m["Fa"] ?: 0.0; val b = m["B"] ?: 0.0; val i = m["I"] ?: 0.0; val l = m["L"] ?: 0.0; val alpha = m["alpha"] ?: 0.0
                    val sinA = sin(Math.toRadians(alpha))
                    when (target) {
                        "Fa" -> b * i * l * sinA
                        "B" -> MathHelpers.safeDiv(fa, i * l * sinA)
                        "I" -> MathHelpers.safeDiv(fa, b * l * sinA)
                        "L" -> MathHelpers.safeDiv(fa, b * i * sinA)
                        "alpha" -> MathHelpers.safeAsin(MathHelpers.safeDiv(fa, b * i * l))
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "lorentz",
                name = "Сила Лоренца",
                relationStr = "F_L = q · v · B · sin(α)",
                variables = listOf(
                    FormulaVariable("Fl", "F_L", "Сила Лоренца", "Н"),
                    FormulaVariable("q", "q", "Заряд мікрочастинки", "Кл"),
                    FormulaVariable("v", "v", "Дійсна швидкість", "м/с"),
                    FormulaVariable("B", "B", "Магнітна індукція", "Тл"),
                    FormulaVariable("alpha", "α", "Кут до вектора індукції", "°")
                ),
                solver = { m, target ->
                    val fl = m["Fl"] ?: 0.0; val q = m["q"] ?: 0.0; val v = m["v"] ?: 0.0; val b = m["B"] ?: 0.0; val alpha = m["alpha"] ?: 0.0
                    val sinA = sin(Math.toRadians(alpha))
                    when (target) {
                        "Fl" -> q * v * b * sinA
                        "q" -> MathHelpers.safeDiv(fl, v * b * sinA)
                        "v" -> MathHelpers.safeDiv(fl, q * b * sinA)
                        "B" -> MathHelpers.safeDiv(fl, q * v * sinA)
                        "alpha" -> MathHelpers.safeAsin(MathHelpers.safeDiv(fl, q * v * b))
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "flux",
                name = "Магнітний потік",
                relationStr = "Φ = B · S · cos(α)",
                variables = listOf(
                    FormulaVariable("Phi", "Φ", "Магнітний потік з рамки", "Вб"),
                    FormulaVariable("B", "B", "Магнітна індукція", "Тл"),
                    FormulaVariable("S", "S", "Обмежена площа", "м²"),
                    FormulaVariable("alpha", "α", "Кут відносно нормалі поля", "°")
                ),
                solver = { m, target ->
                    val phi = m["Phi"] ?: 0.0; val b = m["B"] ?: 0.0; val s = m["S"] ?: 0.0; val alpha = m["alpha"] ?: 0.0
                    val cosA = cos(Math.toRadians(alpha))
                    when (target) {
                        "Phi" -> b * s * cosA
                        "B" -> MathHelpers.safeDiv(phi, s * cosA)
                        "S" -> MathHelpers.safeDiv(phi, b * cosA)
                        "alpha" -> MathHelpers.safeAcos(MathHelpers.safeDiv(phi, b * s))
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "faraday",
                name = "ЕРС електромагнітної індукції",
                relationStr = "ℰ = ΔΦ / Δt",
                variables = listOf(
                    FormulaVariable("E", "ℰ", "ЕРС самоіндукції", "В"),
                    FormulaVariable("dPhi", "ΔΦ", "Різниця магнітного потоку", "Вб"),
                    FormulaVariable("dt", "Δt", "Різниця часу", "с")
                ),
                solver = { m, target ->
                    val e = m["E"] ?: 0.0; val dphi = m["dPhi"] ?: 0.0; val dt = m["dt"] ?: 0.0
                    when (target) {
                        "E" -> MathHelpers.safeDiv(dphi, dt)
                        "dPhi" -> e * dt
                        "dt" -> MathHelpers.safeDiv(dphi, e)
                        else -> 0.0
                    }
                }
            )
        )
    ),
    PhysicsSection(
        id = "oscillations",
        name = "Коливання та Хвилі",
        description = "Характеристики вільних маятників та поширення коливань в середовищах",
        abbreviation = "КОЛ",
        formulas = listOf(
            Formula(
                id = "thread_pend",
                name = "Період нитяного маятника",
                relationStr = "T = 2 · π · √(l / g)",
                variables = listOf(
                    FormulaVariable("T", "T", "Період вагань", "с"),
                    FormulaVariable("l", "l", "Довжина нитки підвісу", "м")
                ),
                solver = { m, target ->
                    val g = 9.81
                    val t = m["T"] ?: 0.0; val l = m["l"] ?: 0.0
                    when (target) {
                        "T" -> 2.0 * PI * MathHelpers.safeSqrt(MathHelpers.safeDiv(l, g))
                        "l" -> MathHelpers.safeDiv(t * t * g, 4.0 * PI * PI)
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "spring_pend",
                name = "Період пружинного маятника",
                relationStr = "T = 2 · π · √(m / k)",
                variables = listOf(
                    FormulaVariable("T", "T", "Період коливань", "с"),
                    FormulaVariable("m", "m", "Маса вантажу", "кг"),
                    FormulaVariable("k", "k", "Коефіцієнт жорсткості", "Н/м")
                ),
                solver = { m, target ->
                    val t = m["T"] ?: 0.0; val mass = m["m"] ?: 0.0; val k = m["k"] ?: 0.0
                    when (target) {
                        "T" -> 2.0 * PI * MathHelpers.safeSqrt(MathHelpers.safeDiv(mass, k))
                        "m" -> MathHelpers.safeDiv(t * t * k, 4.0 * PI * PI)
                        "k" -> MathHelpers.safeDiv(4.0 * PI * PI * mass, t * t)
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "thomson",
                name = "Формула Томсона (Контур LC)",
                relationStr = "T = 2 · π · √(L · C)",
                variables = listOf(
                    FormulaVariable("T", "T", "Резонансний період", "с"),
                    FormulaVariable("L", "L", "Індуктивність котушки", "Гн"),
                    FormulaVariable("C", "C", "Ємність конденсатора", "Ф")
                ),
                solver = { m, target ->
                    val t = m["T"] ?: 0.0; val l = m["L"] ?: 0.0; val c = m["C"] ?: 0.0
                    when (target) {
                        "T" -> 2.0 * PI * MathHelpers.safeSqrt(l * c)
                        "L" -> MathHelpers.safeDiv(t * t, 4.0 * PI * PI * c)
                        "C" -> MathHelpers.safeDiv(t * t, 4.0 * PI * PI * l)
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "wave_speed",
                name = "Швидкість поширення хвилі",
                relationStr = "v = λ · f",
                variables = listOf(
                    FormulaVariable("v", "v", "Дійсна швидкість хвилі", "м/с"),
                    FormulaVariable("lambda", "λ", "Довжина хвилі у фазі", "м"),
                    FormulaVariable("f", "f", "Частота хвиль", "Гц")
                ),
                solver = { m, target ->
                    val v = m["v"] ?: 0.0; val lambda = m["lambda"] ?: 0.0; val f = m["f"] ?: 0.0
                    when (target) {
                        "v" -> lambda * f
                        "lambda" -> MathHelpers.safeDiv(v, f)
                        "f" -> MathHelpers.safeDiv(v, lambda)
                        else -> 0.0
                    }
                }
            )
        )
    ),
    PhysicsSection(
        id = "optics",
        name = "Геометрична Оптика",
        description = "Закономірності фокусування лінз та кути заломлення світлової фази",
        abbreviation = "ОПТ",
        formulas = listOf(
            Formula(
                id = "snell",
                name = "Закон Снеліуса",
                relationStr = "n₁ · sin(α) = n₂ · sin(β)",
                variables = listOf(
                    FormulaVariable("n1", "n₁", "Заломлення середовища 1", ""),
                    FormulaVariable("n2", "n₂", "Заломлення середовища 2", ""),
                    FormulaVariable("alpha", "α", "Кут падіння світла", "°"),
                    FormulaVariable("beta", "β", "Кут заломлення променя", "°")
                ),
                solver = { m, target ->
                    val n1 = m["n1"] ?: 0.0; val n2 = m["n2"] ?: 0.0; val alpha = m["alpha"] ?: 0.0; val beta = m["beta"] ?: 0.0
                    val sinA = sin(Math.toRadians(alpha)); val sinB = sin(Math.toRadians(beta))
                    when (target) {
                        "n1" -> MathHelpers.safeDiv(n2 * sinB, sinA)
                        "n2" -> MathHelpers.safeDiv(n1 * sinA, sinB)
                        "alpha" -> MathHelpers.safeAsin(MathHelpers.safeDiv(n2 * sinB, n1))
                        "beta" -> MathHelpers.safeAsin(MathHelpers.safeDiv(n1 * sinA, n2))
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "lens",
                name = "Формула тонкої лінзи",
                relationStr = "1 / d + 1 / f = 1 / F",
                variables = listOf(
                    FormulaVariable("F", "F", "Фокусна відстань лінзи", "м"),
                    FormulaVariable("d", "d", "Відстань до предмета", "м"),
                    FormulaVariable("f", "f", "Відстань від зображення до лінзи", "м")
                ),
                solver = { m, target ->
                    val fLen = m["F"] ?: 0.0; val d = m["d"] ?: 0.0; val fDist = m["f"] ?: 0.0
                    when (target) {
                        "F" -> MathHelpers.safeDiv(1.0, MathHelpers.safeDiv(1.0, d) + MathHelpers.safeDiv(1.0, fDist))
                        "d" -> MathHelpers.safeDiv(1.0, MathHelpers.safeDiv(1.0, fLen) - MathHelpers.safeDiv(1.0, fDist))
                        "f" -> MathHelpers.safeDiv(1.0, MathHelpers.safeDiv(1.0, fLen) - MathHelpers.safeDiv(1.0, d))
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "lens_power",
                name = "Оптична сила лінзи",
                relationStr = "D = 1 / F",
                variables = listOf(
                    FormulaVariable("D", "D", "Оптична сила", "дптр"),
                    FormulaVariable("F", "F", "Фокусна відстань лінзи", "м")
                ),
                solver = { m, target ->
                    val d = m["D"] ?: 0.0; val f = m["F"] ?: 0.0
                    when (target) {
                        "D" -> MathHelpers.safeDiv(1.0, f)
                        "F" -> MathHelpers.safeDiv(1.0, d)
                        else -> 0.0
                    }
                }
            )
        )
    ),
    PhysicsSection(
        id = "quantum",
        name = "Квантова та Ядерна",
        description = "Природа дискретних частот фотонів та закон напіврозпадів",
        abbreviation = "КВА",
        formulas = listOf(
            Formula(
                id = "photon",
                name = "Енергія кванта світла (фотона)",
                relationStr = "E = h · f",
                variables = listOf(
                    FormulaVariable("E", "E", "Енергія випромінювання", "Дж"),
                    FormulaVariable("f", "f", "Електромагнітна частота", "Гц")
                ),
                solver = { m, target ->
                    val h = 6.62607e-34
                    val e = m["E"] ?: 0.0; val f = m["f"] ?: 0.0
                    when (target) {
                        "E" -> h * f
                        "f" -> MathHelpers.safeDiv(e, h)
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "photoeffect",
                name = "Рівняння фотоефекту",
                relationStr = "E = A_вих + E_k",
                variables = listOf(
                    FormulaVariable("E", "E", "Величина енергії за виходу", "Дж"),
                    FormulaVariable("A_out", "A_вих", "Робота виходу електронів", "Дж"),
                    FormulaVariable("Ek", "E_k", "Кінетична енергія виходу", "Дж")
                ),
                solver = { m, target ->
                    val e = m["E"] ?: 0.0; val a = m["A_out"] ?: 0.0; val ek = m["Ek"] ?: 0.0
                    when (target) {
                        "E" -> a + ek
                        "A_out" -> e - ek
                        "Ek" -> e - a
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "de_broglie",
                name = "Довжина хвилі Де Бройля",
                relationStr = "λ = h / p",
                variables = listOf(
                    FormulaVariable("lambda", "λ", "Довжина хвилі Де Бройля", "м"),
                    FormulaVariable("p", "p", "Імпульс мікрочастинки", "кг·м/с")
                ),
                solver = { m, target ->
                    val h = 6.62607e-34
                    val l = m["lambda"] ?: 0.0; val p = m["p"] ?: 0.0
                    when (target) {
                        "lambda" -> MathHelpers.safeDiv(h, p)
                        "p" -> MathHelpers.safeDiv(h, l)
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "decay",
                name = "Закон радіоактивного розпаду",
                relationStr = "N = N₀ · 2^(-t / T_½)",
                variables = listOf(
                    FormulaVariable("N", "N", "Кількість ядер після розпаду", "ядер"),
                    FormulaVariable("N0", "N₀", "Початкова кількість ядер", "ядер"),
                    FormulaVariable("t", "t", "Абсолютний час розпаду", "с"),
                    FormulaVariable("T", "T_½", "Період напіврозпаду ядра", "с")
                ),
                solver = { m, target ->
                    val n = m["N"] ?: 0.0; val n0 = m["N0"] ?: 0.0; val t = m["t"] ?: 0.0; val thl = m["T"] ?: 0.0
                    when (target) {
                        "N" -> n0 * 2.0.pow(-t / thl)
                        "N0" -> MathHelpers.safeDiv(n, 2.0.pow(-t / thl))
                        "t" -> {
                            val ratio = MathHelpers.safeDiv(n, n0)
                            if (ratio <= 0.0) throw ArithmeticException("Negative ratio logs")
                            -thl * (log10(ratio) / log10(2.0))
                        }
                        "T" -> {
                            val ratio = MathHelpers.safeDiv(n, n0)
                            if (ratio <= 0.0) throw ArithmeticException("Negative ratio logs")
                            -t / (log10(ratio) / log10(2.0))
                        }
                        else -> 0.0
                    }
                }
            )
        )
    ),
    PhysicsSection(
        id = "relativity",
        name = "Теорія Відносності",
        description = "Принципи СТО щодо зміни енергії спокою та затримки імпульсного часу",
        abbreviation = "СТО",
        formulas = listOf(
            Formula(
                id = "einstein_energy",
                name = "Енергія спокою Ейнштейна",
                relationStr = "E = m · c²",
                variables = listOf(
                    FormulaVariable("E", "E", "Термальна енергія спокою", "Дж"),
                    FormulaVariable("m", "m", "Маса речовини", "кг")
                ),
                solver = { m, target ->
                    val c = 2.99792458e8
                    val e = m["E"] ?: 0.0; val mass = m["m"] ?: 0.0
                    when (target) {
                        "E" -> mass * c * c
                        "m" -> MathHelpers.safeDiv(e, c * c)
                        else -> 0.0
                    }
                }
            ),
            Formula(
                id = "time_dilation",
                name = "Уповільнення часу",
                relationStr = "τ = τ₀ / √(1 - v² / c²)",
                variables = listOf(
                    FormulaVariable("tau", "τ", "Власний час спостерігача", "с"),
                    FormulaVariable("tau0", "τ₀", "Власний час об'єкта", "с"),
                    FormulaVariable("v", "v", "Швидкість руху тіла", "м/с")
                ),
                solver = { m, target ->
                    val c = 2.99792458e8
                    val tau = m["tau"] ?: 0.0; val tau0 = m["tau0"] ?: 0.0; val v = m["v"] ?: 0.0
                    when (target) {
                        "tau" -> {
                            val fact = 1.0 - (v * v) / (c * c)
                            if (fact <= 0.0) throw ArithmeticException("Velocity >= Speed of light")
                            MathHelpers.safeDiv(tau0, sqrt(fact))
                        }
                        "tau0" -> {
                            val fact = 1.0 - (v * v) / (c * c)
                            if (fact <= 0.0) throw ArithmeticException("Velocity >= Speed of light")
                            tau * sqrt(fact)
                        }
                        "v" -> {
                            if (tau <= 0.0 || tau0 > tau) throw ArithmeticException("Observer time must exceed proper time")
                            val r = tau0 / tau
                            c * MathHelpers.safeSqrt(1.0 - r * r)
                        }
                        else -> 0.0
                    }
                }
            )
        )
    )
)

// MARK: - App State Screen Types
sealed interface Screen {
    object Dashboard : Screen
    data class FormulaList(val sectionId: String) : Screen
    data class Solver(val sectionId: String, val formulaId: String) : Screen
}

// MARK: - Reactive Formatting
fun formatValue(value: Double): String {
    if (value.isNaN()) return "Помилка"
    if (value.isInfinite()) return "∞"
    val absValue = abs(value)
    if (absValue == 0.0) return "0"
    return if (absValue >= 10000.0 || absValue < 0.001) {
        String.format(Locale.US, "%.5e", value)
    } else {
        val raw = String.format(Locale.US, "%.5f", value)
        raw.replace(Regex("\\.?0+$"), "")
    }
}

// MARK: - Custom SectionBadge Component
@Composable
fun SectionBadge(abbr: String, isSelected: Boolean) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) Color(0xFF00E676).copy(alpha = 0.15f) else Color(0xFF161B2E))
            .border(
                width = 1.dp,
                color = if (isSelected) Color(0xFF00E676) else Color(0xFF2A334E),
                shape = RoundedCornerShape(8.dp)
            )
    ) {
        Text(
            text = abbr,
            color = if (isSelected) Color(0xFF00E676) else Color(0xFF90A4AE),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

// MARK: - Main Physics App Layout
@Composable
fun PhysicsCalculatorApp() {
    var isDarkTheme by remember { mutableStateOf(true) }
    var appLanguage by remember { mutableStateOf(AppLanguage.UKRAINIAN) }

    var screenState by remember { mutableStateOf<Screen>(Screen.Dashboard) }
    var selectedSectionId by remember { mutableStateOf("kinematics") }
    var selectedFormulaId by remember { mutableStateOf("uni_motion") }

    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 720

    val currentBg = if (isDarkTheme) Color(0xFF0A0F1D) else Color(0xFFF4F6FA)
    val currentContainer = if (isDarkTheme) Color(0xFF161B2E) else Color(0xFFFFFFFF)
    val currentBorder = if (isDarkTheme) Color(0xFF2A334E) else Color(0xFFE2E8F0)
    val currentTextColor = if (isDarkTheme) Color.White else Color(0xFF0F172A)
    val currentMutedText = if (isDarkTheme) Color(0xFF90A4AE) else Color(0xFF64748B)
    val currentHighlight = Color(0xFF00E676)
    val currentSidebarBg = if (isDarkTheme) Color(0xFF0F1424) else Color(0xFFEAEEF5)
    val currentMiddleBg = if (isDarkTheme) Color(0xFF0A0F1D) else Color(0xFFF1F5F9)
    val currentRightBg = if (isDarkTheme) Color(0xFF070B14) else Color(0xFFF8FAFC)

    MyApplicationTheme(darkTheme = isDarkTheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = currentBg
        ) {
            if (isTablet) {
                // Table/Tablet Adaptive Layout
                Row(modifier = Modifier.fillMaxSize()) {
                    // Sidebar: Left List of 12 Sections
                    Column(
                        modifier = Modifier
                            .width(260.dp)
                            .fillMaxHeight()
                            .background(currentSidebarBg)
                            .border(width = (0.5).dp, color = currentBorder)
                            .padding(vertical = 16.dp)
                    ) {
                        Text(
                            text = Translator.translateUI("SECTIONS_HEADER", appLanguage),
                            color = currentHighlight,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp)
                        )
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(physicsSectionsList) { section ->
                                val isSel = section.id == selectedSectionId
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedSectionId = section.id }
                                        .background(if (isSel) currentContainer else Color.Transparent)
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SectionBadge(abbr = section.abbreviation, isSelected = isSel)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = Translator.translateSection(section.id, section.name, lang = appLanguage),
                                        color = if (isSel) currentTextColor else currentMutedText,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Language & Theme switcher in Sidebar bottom
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            // Language Switcher Toggle Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(currentContainer)
                                    .border(width = 1.dp, color = currentBorder, shape = RoundedCornerShape(10.dp))
                                    .padding(2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (appLanguage == AppLanguage.UKRAINIAN) currentBorder else Color.Transparent)
                                        .clickable { appLanguage = AppLanguage.UKRAINIAN }
                                        .padding(vertical = 6.dp)
                                ) {
                                    Text(
                                        "UA",
                                        color = if (appLanguage == AppLanguage.UKRAINIAN) currentHighlight else currentMutedText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (appLanguage == AppLanguage.ENGLISH) currentBorder else Color.Transparent)
                                        .clickable { appLanguage = AppLanguage.ENGLISH }
                                        .padding(vertical = 6.dp)
                                ) {
                                    Text(
                                        "EN",
                                        color = if (appLanguage == AppLanguage.ENGLISH) currentHighlight else currentMutedText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Theme Switcher Toggle Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(currentContainer)
                                    .border(width = 1.dp, color = currentBorder, shape = RoundedCornerShape(10.dp))
                                    .padding(2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isDarkTheme) currentBorder else Color.Transparent)
                                        .clickable { isDarkTheme = true }
                                        .padding(vertical = 6.dp)
                                ) {
                                    Text(
                                        if (appLanguage == AppLanguage.UKRAINIAN) "ТЕМНА" else "DARK",
                                        color = if (isDarkTheme) currentHighlight else currentMutedText,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (!isDarkTheme) currentBorder else Color.Transparent)
                                        .clickable { isDarkTheme = false }
                                        .padding(vertical = 6.dp)
                                ) {
                                    Text(
                                        if (appLanguage == AppLanguage.UKRAINIAN) "СВІТЛА" else "LIGHT",
                                        color = if (!isDarkTheme) currentHighlight else currentMutedText,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Middle Column: Formulas List of the Selected Section
                    val matchedSection = physicsSectionsList.firstOrNull { it.id == selectedSectionId } ?: physicsSectionsList[0]
                    Column(
                        modifier = Modifier
                            .width(280.dp)
                            .fillMaxHeight()
                            .background(currentMiddleBg)
                            .border(width = (0.5).dp, color = currentBorder)
                            .padding(vertical = 16.dp)
                    ) {
                        Text(
                            text = Translator.translateUI("CHOOSE_FORMULA", appLanguage),
                            color = Color(0xFF00B0FF),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp)
                        )
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(matchedSection.formulas) { formula ->
                                val isSel = formula.id == selectedFormulaId && matchedSection.id == selectedSectionId
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp)
                                        .clickable {
                                            selectedSectionId = matchedSection.id
                                            selectedFormulaId = formula.id
                                        },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSel) currentContainer else (if (isDarkTheme) Color(0xFF0C1123) else Color(0xFFFFFBFE).copy(alpha = 0.5f))
                                    ),
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (isSel) currentHighlight else currentBorder.copy(alpha = 0.5f)
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = Translator.translateFormula(formula.id, formula.name, lang = appLanguage),
                                            color = currentTextColor,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = formula.relationStr,
                                            color = currentHighlight,
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Right Area: Solver UI Interface for wide screen
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(currentRightBg)
                            .padding(24.dp)
                    ) {
                        val currentFormula = matchedSection.formulas.firstOrNull { it.id == selectedFormulaId } ?: matchedSection.formulas[0]
                        FormulaSolverPane(formula = currentFormula, lang = appLanguage, isDark = isDarkTheme)
                    }
                }
            } else {
                // Mobile Layout (Standard Flow)
                Box(modifier = Modifier.fillMaxSize()) {
                    when (val st = screenState) {
                        is Screen.Dashboard -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Spacer(modifier = Modifier.height(56.dp))
                                // Sophisticated Top AppBar Vibe Header
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "ENGINEERING PHYSICS",
                                            color = currentHighlight,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.5.sp
                                        )
                                        Text(
                                            text = "PhyCalc Pro",
                                            color = currentTextColor,
                                            fontSize = 28.sp,
                                            fontWeight = FontWeight.Light,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                    // Sleek decorative logo device from Design HTML
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(currentContainer)
                                            .border(width = 1.dp, color = currentBorder, shape = RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .border(width = 2.dp, color = currentHighlight, shape = RoundedCornerShape(4.dp))
                                        )
                                    }
                                }

                                Text(
                                    text = Translator.translateUI("SUBTITLE", appLanguage),
                                    color = currentMutedText,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )

                                // Language & Theme Selector Row for mobile screen
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 24.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(currentContainer)
                                        .border(width = 1.dp, color = currentBorder, shape = RoundedCornerShape(12.dp))
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Theme Toggler
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isDarkTheme) currentBorder else Color.Transparent)
                                                .clickable { isDarkTheme = true }
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = if (appLanguage == AppLanguage.UKRAINIAN) "ТЕМНА" else "DARK",
                                                color = if (isDarkTheme) currentHighlight else currentMutedText,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (!isDarkTheme) currentBorder else Color.Transparent)
                                                .clickable { isDarkTheme = false }
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = if (appLanguage == AppLanguage.UKRAINIAN) "СВІТЛА" else "LIGHT",
                                                color = if (!isDarkTheme) currentHighlight else currentMutedText,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    // Language Toggler
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (appLanguage == AppLanguage.UKRAINIAN) currentBorder else Color.Transparent)
                                                .clickable { appLanguage = AppLanguage.UKRAINIAN }
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = "UA",
                                                color = if (appLanguage == AppLanguage.UKRAINIAN) currentHighlight else currentMutedText,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (appLanguage == AppLanguage.ENGLISH) currentBorder else Color.Transparent)
                                                .clickable { appLanguage = AppLanguage.ENGLISH }
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = "EN",
                                                color = if (appLanguage == AppLanguage.ENGLISH) currentHighlight else currentMutedText,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = if (appLanguage == AppLanguage.UKRAINIAN) "РОЗДІЛИ ФІЗИКИ (12)" else "PHYSICS SECTIONS (12)",
                                    color = currentMutedText,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )

                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(2),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier
                                        .height(620.dp)
                                        .testTag("sections_grid")
                                ) {
                                    items(physicsSectionsList) { section ->
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    selectedSectionId = section.id
                                                    screenState = Screen.FormulaList(section.id)
                                                }
                                                .testTag("section_card_${section.id}"),
                                            colors = CardDefaults.cardColors(containerColor = currentContainer),
                                            border = BorderStroke(width = 1.dp, color = currentBorder),
                                            shape = RoundedCornerShape(16.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .padding(14.dp)
                                                    .fillMaxSize(),
                                                verticalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                SectionBadge(abbr = section.abbreviation, isSelected = false)
                                                Spacer(modifier = Modifier.height(16.dp))
                                                Text(
                                                    text = Translator.translateSection(section.id, section.name, lang = appLanguage),
                                                    color = currentTextColor,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "${section.formulas.size} ${if (appLanguage == AppLanguage.UKRAINIAN) "формул" else "formulas"}",
                                                    color = currentMutedText,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        is Screen.FormulaList -> {
                            val activeSection = physicsSectionsList.firstOrNull { it.id == st.sectionId } ?: physicsSectionsList[0]
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp)
                            ) {
                                Spacer(modifier = Modifier.height(48.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(currentContainer)
                                            .border(width = 1.dp, color = currentBorder, shape = RoundedCornerShape(12.dp))
                                            .clickable { screenState = Screen.Dashboard }
                                            .testTag("back_to_dashboard")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ArrowBack,
                                            contentDescription = if (appLanguage == AppLanguage.UKRAINIAN) "Назад" else "Back",
                                            tint = currentHighlight,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = Translator.translateSection(activeSection.id, activeSection.name, lang = appLanguage),
                                        color = currentTextColor,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Text(
                                    text = Translator.translateSection(activeSection.id, activeSection.description, isDesc = true, lang = appLanguage),
                                    color = currentMutedText,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )

                                Text(
                                    text = Translator.translateUI("FORMULAS_SUBTITLE", appLanguage),
                                    color = currentHighlight,
                                    style = MaterialTheme.typography.labelMedium,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )

                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(activeSection.formulas) { formula ->
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    selectedSectionId = activeSection.id
                                                    selectedFormulaId = formula.id
                                                    screenState = Screen.Solver(activeSection.id, formula.id)
                                                }
                                                .testTag("formula_card_${formula.id}"),
                                            colors = CardDefaults.cardColors(containerColor = currentContainer),
                                            border = BorderStroke(width = 1.dp, color = currentBorder),
                                            shape = RoundedCornerShape(16.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(16.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = Translator.translateFormula(formula.id, formula.name, appLanguage),
                                                        color = currentTextColor,
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(
                                                        text = formula.relationStr,
                                                        color = currentHighlight,
                                                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
                                                    )
                                                }
                                                Icon(
                                                    imageVector = Icons.Default.ArrowForward,
                                                    contentDescription = if (appLanguage == AppLanguage.UKRAINIAN) "Вибрати" else "Select",
                                                    tint = currentHighlight,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        is Screen.Solver -> {
                            val activeSection = physicsSectionsList.firstOrNull { it.id == st.sectionId } ?: physicsSectionsList[0]
                            val activeFormula = activeSection.formulas.firstOrNull { it.id == st.formulaId } ?: activeSection.formulas[0]

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp)
                            ) {
                                Spacer(modifier = Modifier.height(48.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(currentContainer)
                                            .border(width = 1.dp, color = currentBorder, shape = RoundedCornerShape(12.dp))
                                            .clickable { screenState = Screen.FormulaList(activeSection.id) }
                                            .testTag("back_to_formulas")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ArrowBack,
                                            contentDescription = if (appLanguage == AppLanguage.UKRAINIAN) "Назад" else "Back",
                                            tint = currentHighlight,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = Translator.translateUI("CALCULATION_HEADER", appLanguage),
                                        color = currentTextColor,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // Formula Solver UI
                                FormulaSolverPane(formula = activeFormula, lang = appLanguage, isDark = isDarkTheme)
                            }
                        }
                    }
                }
            }
        }
    }
}

// MARK: - Generic Solver Core Panel Component
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormulaSolverPane(formula: Formula, lang: AppLanguage, isDark: Boolean) {
    var targetVarKey by remember(formula.id) { mutableStateOf(formula.variables.firstOrNull()?.key ?: "") }
    var inputsMap by remember(formula.id) { mutableStateOf(mapOf<String, String>()) }

    val currentBg = if (isDark) Color(0xFF0A0F1D) else Color(0xFFF4F6FA)
    val currentContainer = if (isDark) Color(0xFF161B2E) else Color(0xFFFFFFFF)
    val currentBorder = if (isDark) Color(0xFF2A334E) else Color(0xFFE2E8F0)
    val currentTextColor = if (isDark) Color.White else Color(0xFF0F172A)
    val currentMutedText = if (isDark) Color(0xFF90A4AE) else Color(0xFF64748B)
    val currentHighlight = Color(0xFF00E676)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        // Active Formula Board Header Card (High Contrast Formula Visual Element)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            colors = CardDefaults.cardColors(containerColor = currentContainer),
            border = BorderStroke(width = 1.dp, color = currentBorder),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = Translator.translateUI("ACTIVE_FORMULA", lang),
                    color = currentMutedText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = formula.relationStr,
                    color = currentTextColor,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = Translator.translateFormula(formula.id, formula.name, lang),
                    color = currentHighlight,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Segmented Control solver tabs selector representing 'Solve For' selector menu
        Text(
            text = Translator.translateUI("SOLVE_FOR", lang),
            color = currentMutedText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(currentContainer)
                .border(width = 1.dp, color = currentBorder, shape = RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            formula.variables.forEach { variable ->
                val isSelected = targetVarKey == variable.key
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) currentBorder else Color.Transparent)
                        .clickable { targetVarKey = variable.key }
                        .padding(vertical = 12.dp)
                        .testTag("tab_${variable.key}")
                ) {
                    Text(
                        text = "${Translator.translateUI("SOLVE_FOR_BTN", lang)} ${variable.symbol.uppercase()}",
                        color = if (isSelected) currentHighlight else currentMutedText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Display Inputs variables text edits
        Text(
            text = Translator.translateUI("INPUT_DATA", lang),
            color = currentMutedText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        val inputVariables = formula.variables.filter { it.key != targetVarKey }

        inputVariables.forEach { variable ->
            val curText = inputsMap[variable.key] ?: ""
            OutlinedTextField(
                value = curText,
                onValueChange = { newValue ->
                    inputsMap = inputsMap.toMutableMap().apply { put(variable.key, newValue) }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .testTag("field_${variable.key}"),
                label = { Text("${Translator.translateLabel(variable.label, lang)} (${variable.symbol})") },
                trailingIcon = {
                    if (variable.unit.isNotEmpty()) {
                        Text(
                            text = Translator.translateUnit(variable.unit, lang),
                            color = currentHighlight,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 16.sp, color = currentTextColor),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = currentHighlight,
                    unfocusedBorderColor = currentBorder,
                    focusedLabelColor = currentHighlight,
                    unfocusedLabelColor = currentMutedText,
                    cursorColor = currentHighlight,
                    focusedContainerColor = currentContainer,
                    unfocusedContainerColor = currentContainer,
                    focusedTextColor = currentTextColor,
                    unfocusedTextColor = currentTextColor
                )
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Reactive Computation Math solver block
        val (calcResultString, isError) = remember(targetVarKey, inputsMap) {
            try {
                val parsedParams = mutableMapOf<String, Double>()
                var hasEmpty = false
                for (variable in formula.variables) {
                    if (variable.key == targetVarKey) continue
                    val textVal = inputsMap[variable.key] ?: ""
                    if (textVal.trim().isEmpty()) {
                        hasEmpty = true
                        break
                    }
                    val num = textVal.toDoubleOrNull() ?: throw NumberFormatException("Parse float failure")
                    parsedParams[variable.key] = num
                }

                if (hasEmpty) {
                    Translator.translateUI("ENTER_ALL_DATA", lang) to false
                } else {
                    val result = formula.solver(parsedParams, targetVarKey)
                    formatValue(result) to false
                }
            } catch (e: ArithmeticException) {
                Translator.translateUI("PARSE_ERROR", lang) to true
            } catch (e: NumberFormatException) {
                Translator.translateUI("AWAITING_NUMERIC", lang) to false
            } catch (e: Exception) {
                Translator.translateUI("PARSE_ERROR", lang) to true
            }
        }

        // Result Card UI Visual Frame (Custom High Contrast Green Glow Panel)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .testTag("result_card"),
            colors = CardDefaults.cardColors(
                containerColor = if (isError) Color(0xFFEF5350).copy(alpha = if (isDark) 0.05f else 0.15f) else currentHighlight.copy(alpha = if (isDark) 0.05f else 0.12f)
            ),
            border = BorderStroke(
                width = 1.dp,
                color = if (isError) Color(0xFFEF5350).copy(alpha = 0.3f) else currentHighlight.copy(alpha = 0.4f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                val targetVarObj = formula.variables.firstOrNull { it.key == targetVarKey }

                Text(
                    text = if (isError) Translator.translateUI("ERROR_LABEL", lang) else Translator.translateUI("RESULT_LABEL", lang),
                    color = if (isError) Color(0xFFEF5350) else currentHighlight,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                // Large Monospace numeric display
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (targetVarObj != null && !isError) {
                        Text(
                            text = "${targetVarObj.symbol} = ",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraLight,
                            color = currentTextColor,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                    }
                    Text(
                        text = calcResultString,
                        fontSize = if (calcResultString.length > 15) 20.sp else 36.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isError) Color(0xFFEF5350) else currentHighlight,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .testTag("result_text")
                            .horizontalScroll(rememberScrollState())
                    )
                }

                if (targetVarObj != null && !isError && calcResultString != Translator.translateUI("ENTER_ALL_DATA", lang) && calcResultString != Translator.translateUI("AWAITING_NUMERIC", lang)) {
                    Text(
                        text = if (targetVarObj.unit.isNotEmpty()) "${Translator.translateUI("SI_UNIT", lang)}: ${Translator.translateUnit(targetVarObj.unit, lang)}" else Translator.translateUI("DIMENSIONLESS", lang),
                        color = currentMutedText,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Help note layout card using identical theme colors
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = currentContainer),
            border = BorderStroke(width = 1.dp, color = currentBorder),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = Translator.translateUI("CONSTANTS_TITLE", lang),
                    color = currentHighlight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = Translator.translateUI("CONSTANTS_DESC", lang),
                    color = currentMutedText,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(40.dp))
    }
}

