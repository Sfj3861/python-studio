package com.pythonstudio

enum class PackageSupport {
    STANDARD_LIBRARY, ANDROID_WHEEL_REQUIRED, NATIVE_BUILD_REQUIRED,
    NOT_SUPPORTED_BY_ANDROID_UI, UNKNOWN
}

data class PythonPackageInfo(
    val name: String,
    val description: String,
    val support: PackageSupport,
    val category: String
)

/** Informational catalogue: compatibility must be verified before installation. */
object PythonPackageCatalog {
    val packages = listOf(
        PythonPackageInfo("requests", "Cliente HTTP", PackageSupport.ANDROID_WHEEL_REQUIRED, "Red"),
        PythonPackageInfo("httpx", "Cliente HTTP moderno", PackageSupport.ANDROID_WHEEL_REQUIRED, "Red"),
        PythonPackageInfo("beautifulsoup4", "Analizar HTML", PackageSupport.ANDROID_WHEEL_REQUIRED, "Web"),
        PythonPackageInfo("lxml", "Procesamiento XML y HTML", PackageSupport.NATIVE_BUILD_REQUIRED, "Web"),
        PythonPackageInfo("numpy", "Cálculo numérico", PackageSupport.ANDROID_WHEEL_REQUIRED, "Ciencia"),
        PythonPackageInfo("scipy", "Computación científica", PackageSupport.NATIVE_BUILD_REQUIRED, "Ciencia"),
        PythonPackageInfo("pandas", "Análisis de datos", PackageSupport.ANDROID_WHEEL_REQUIRED, "Datos"),
        PythonPackageInfo("matplotlib", "Gráficas", PackageSupport.ANDROID_WHEEL_REQUIRED, "Gráficos"),
        PythonPackageInfo("pillow", "Procesamiento de imágenes", PackageSupport.ANDROID_WHEEL_REQUIRED, "Imágenes"),
        PythonPackageInfo("sympy", "Matemáticas simbólicas", PackageSupport.ANDROID_WHEEL_REQUIRED, "Ciencia"),
        PythonPackageInfo("pytest", "Pruebas automatizadas", PackageSupport.ANDROID_WHEEL_REQUIRED, "Desarrollo"),
        PythonPackageInfo("ruff", "Lint y formato", PackageSupport.UNKNOWN, "Desarrollo"),
        PythonPackageInfo("mypy", "Comprobación de tipos", PackageSupport.UNKNOWN, "Desarrollo"),
        PythonPackageInfo("pyright", "Análisis estático y tipos", PackageSupport.UNKNOWN, "Desarrollo"),
        PythonPackageInfo("sqlite3", "Bases de datos SQLite", PackageSupport.STANDARD_LIBRARY, "Base de datos"),
        PythonPackageInfo("json", "Procesamiento JSON", PackageSupport.STANDARD_LIBRARY, "Estándar"),
        PythonPackageInfo("re", "Expresiones regulares", PackageSupport.STANDARD_LIBRARY, "Estándar"),
        PythonPackageInfo("asyncio", "Programación asíncrona", PackageSupport.STANDARD_LIBRARY, "Estándar"),
        PythonPackageInfo("tkinter", "Interfaces Tk", PackageSupport.NOT_SUPPORTED_BY_ANDROID_UI, "Interfaces")
    )

    fun search(query: String): List<PythonPackageInfo> {
        val term = query.trim()
        if (term.isEmpty()) return packages
        return packages.filter {
            it.name.contains(term, ignoreCase = true) ||
                it.description.contains(term, ignoreCase = true) ||
                it.category.contains(term, ignoreCase = true)
        }
    }
}
