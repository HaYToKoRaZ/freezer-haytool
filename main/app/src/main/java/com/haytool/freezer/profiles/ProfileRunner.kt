package com.haytool.freezer.profiles

import android.content.Context
import com.haytool.freezer.core.FreezerEngine
import com.haytool.freezer.data.AppRepository
import com.haytool.freezer.ui.widget.AppToggleWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

object ProfileRunner {

    /**
     * Cihazın o anki tam dondurulmuş / aktif uygulama düzenini profil olarak yakalar.
     * Tüm donuk uygulamalar FREEZE, aktif kullanıcı uygulamaları UNFREEZE olarak kaydedilir.
     */
    suspend fun captureCurrentSnapshot(
        context: Context,
        name: String,
        iconKey: String
    ): FreezeProfile = withContext(Dispatchers.IO) {
        val apps = AppRepository.loadInstalledApps(context)
        val rules = mutableListOf<ProfileRule>()
        for (app in apps) {
            if (app.isFrozen) {
                rules.add(ProfileRule(app.packageName, app.label, ProfileAction.FREEZE))
            } else if (!app.isSystemApp) {
                rules.add(ProfileRule(app.packageName, app.label, ProfileAction.UNFREEZE))
            }
        }
        FreezeProfile(
            id = UUID.randomUUID().toString(),
            name = name,
            iconKey = iconKey,
            rules = rules
        )
    }

    /**
     * Profili kesin (idempotent) şekilde uygular — ASLA toggle yapmaz.
     * Zaten hedef durumdaki uygulamalara dokunmadan sadece değişmesi gerekenleri günceller.
     */
    suspend fun applyProfile(context: Context, profile: FreezeProfile): ProfileRunResult =
        withContext(Dispatchers.IO) {
            var frozen = 0
            var unfrozen = 0
            var alreadyMatched = 0
            var failed = 0

            for (rule in profile.rules) {
                val targetFreeze = rule.action == ProfileAction.FREEZE
                val currentlyFrozen = AppRepository.isAppFrozen(context, rule.packageName)
                if (currentlyFrozen == targetFreeze) {
                    alreadyMatched++
                    continue
                }
                val res = FreezerEngine.setFrozen(context, rule.packageName, targetFreeze)
                if (res.success) {
                    if (targetFreeze) frozen++ else unfrozen++
                    AppToggleWidgetProvider.refreshWidgetsForPackage(context, rule.packageName)
                } else {
                    failed++
                }
            }
            ProfileRunResult(frozen, unfrozen, alreadyMatched, failed)
        }
}
