package co.edu.iub.vetclinic.util

private val correoRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

/** Valida el formato básico de un correo electrónico. */
fun esCorreoValido(correo: String): Boolean = correo.matches(correoRegex)
