package io.github.movieboxhook.hooks

import io.github.libxposed.api.XposedModule
import io.github.movieboxhook.Logger
import io.github.movieboxhook.HookUtils

object UserInfoHook {
    fun apply(module: XposedModule, cl: ClassLoader): Boolean {
        return try {
            val c = HookUtils.findClassIfExists("com.transsnet.loginapi.bean.UserInfo", cl)
            if (c == null) {
                Logger.warn("UserInfo class not found")
                return false
            }

            // Intercept the getter — no need to also reflect into the constructor
            module.hook(c.getDeclaredMethod("getNickname")).intercept { "Hooked with ❤️ by JyotiDwi" }

            Logger.success("✓ UserInfo hooks applied")
            true
        } catch (t: Throwable) {
            Logger.error("UserInfo hook failed: ${t.message}")
            false
        }
    }
}
