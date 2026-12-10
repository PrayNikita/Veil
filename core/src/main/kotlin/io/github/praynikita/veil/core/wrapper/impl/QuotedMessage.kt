package io.github.praynikita.veil.core.wrapper.impl

import io.github.praynikita.veil.common.data.QuotedMessageContentStatus
import io.github.praynikita.veil.core.wrapper.AbstractWrapper
import org.mozilla.javascript.annotations.JSGetter
import org.mozilla.javascript.annotations.JSSetter

class QuotedMessage(obj: Any?) : AbstractWrapper(obj) {
    @get:JSGetter @set:JSSetter
    var content by field("mContent") { QuotedMessageContent(it) }
    @get:JSGetter
    val status by enum("mStatus", QuotedMessageContentStatus.UNKNOWN)
}