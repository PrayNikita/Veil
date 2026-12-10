package io.github.praynikita.veil.common.config.impl

import io.github.praynikita.veil.common.config.ConfigContainer
import io.github.praynikita.veil.common.config.PropertyValue
import io.github.praynikita.veil.common.data.MessagingRuleType
import io.github.praynikita.veil.common.data.RuleState


class Rules : ConfigContainer() {
    private val rules = mutableMapOf<MessagingRuleType, PropertyValue<String>>()

    fun getRuleState(ruleType: MessagingRuleType): RuleState? {
        return rules[ruleType]?.getNullable()?.let { RuleState.getByName(it) }
    }

    init {
        MessagingRuleType.entries.filter { it.listMode }.forEach { ruleType ->
            rules[ruleType] = unique(ruleType.key,"whitelist", "blacklist") {
                customTranslationPath = "rules.properties.${ruleType.key}"
                customOptionTranslationPath = "rules.modes"
                addNotices(*ruleType.configNotices)
                requireRestart()
            }.apply {
                set(ruleType.defaultValue)
            }
        }
    }
}
