package dev.odinportal.lumen.privileged

/** The packages that are a Lumen: every build of this one, and of the original it is a fork of (both can be installed). */
object LumenPackages {
    private val families = listOf("io.github.chiricog.lumen", "dev.odinportal.lumen")

    fun isLumen(packageName: String): Boolean = families.any { packageName == it || packageName.startsWith("$it.") }
}
