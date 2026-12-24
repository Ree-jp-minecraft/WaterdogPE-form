package net.ree_jp.form

import dev.waterdog.waterdogpe.player.ProxiedPlayer
import org.cloudburstmc.protocol.bedrock.packet.ModalFormResponsePacket

class FormReceiveService(private val store: FormStore, private val p: ProxiedPlayer) {

    fun receive(pk: ModalFormResponsePacket): Boolean {
        // Keep a short trace of what the packet layer handed us: values here are already decoded,
        // and a blank body is the usual reason a button click looks like "nothing happened".
        p.proxy.logger.debug(
            "[form] player=${p.name} formId=${pk.formId} formData=${pk.formData?.let { "len=${it.length}" } ?: "<null>"} cancel=${pk.cancelReason.orElse(null)}"
        )

        val form = store.takeForm(p.name, pk.formId)

        return if (form != null) {
            form.handle(pk.formData)
            true
        } else {
            false
        }
    }
}
