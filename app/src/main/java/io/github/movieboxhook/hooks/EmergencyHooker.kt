package io.github.movieboxhook.hooks

import io.github.libxposed.api.XposedModule
import io.github.movieboxhook.Logger
import io.github.movieboxhook.HookUtils
import java.lang.reflect.Modifier

object EmergencyHooker {

    /**
     * Method names that must NOT be forced to true — doing so would break app logic.
     * e.g. isExpired() → true would act as if a session IS expired/invalid.
     */
    private val BLACKLISTED_METHOD_NAMES = setOf(
        "isexpired", "iserror", "isfailed", "istimeout", "iscancelled", "iscanceled",
        "isnetworkerror", "isloading", "isempty", "isnull", "isinvalid", "isdeleted",
        "isblocked", "isbanned", "isrevoked", "isrestricted", "isdisabled", "isfinished",
        "isdone", "isclosed", "isinterrupted", "isbroken", "iscrashed", "isdead"
    )

    fun apply(module: XposedModule, cl: ClassLoader, limitPerClass: Int) {
        Logger.warn("🚨 Emergency hook mode enabled — attempting generic fallback hooks")

        val classes = arrayOf(
            "com.transsion.memberapi.MemberInfo",
            "com.transsion.member.bean.MemberBriefInfo",
            "com.transsion.memberapi.MemberCheckResult"
        )

        for (className in classes) {
            try {
                val c = HookUtils.findClassIfExists(className, cl)
                if (c != null) {
                    hookSafeBooleanMethods(module, c, limitPerClass)
                    Logger.debug("Emergency hooks applied to: $className")
                }
            } catch (ignored: Throwable) {}
        }
    }

    private fun hookSafeBooleanMethods(module: XposedModule, targetClass: Class<*>, limit: Int) {
        try {
            val methods = targetClass.declaredMethods
            var hookedCount = 0

            for (m in methods) {
                if (hookedCount >= limit) break

                if (!Modifier.isPublic(m.modifiers)) continue
                if (m.returnType != Boolean::class.javaPrimitiveType) continue
                if (m.parameterCount > 2) continue

                // Skip methods whose names indicate failure/error/expiry states
                if (BLACKLISTED_METHOD_NAMES.contains(m.name.lowercase())) continue

                try {
                    module.hook(m).intercept { true }
                    hookedCount++
                } catch (ignored: Throwable) {}
            }
        } catch (ignored: Throwable) {}
    }
}
