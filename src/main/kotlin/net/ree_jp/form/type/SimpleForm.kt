package net.ree_jp.form.type

import com.google.gson.Gson
import dev.waterdog.waterdogpe.player.ProxiedPlayer
import net.ree_jp.form.FormStore
import net.ree_jp.form.elements.SimpleFormElement
import org.cloudburstmc.protocol.bedrock.packet.ModalFormRequestPacket

class SimpleForm(private val title: String, private val content: String, private val closeFunc: Runnable? = null) :
    Form() {

    private val elements = mutableListOf<SimpleFormElement>()

    override fun sendForm(p: ProxiedPlayer) {
        val pk = ModalFormRequestPacket()
        val buttonsData = mutableListOf<Map<String, String>>()

        elements.forEach { button ->
            buttonsData.add(button.toMap())
        }
        pk.formData = Gson().toJson(
            mapOf(
                "type" to "form",
                "title" to title,
                "content" to content,
                "buttons" to buttonsData
            )
        )
        pk.formId = FormStore.instance.storeForm(p.name, this, formID)
        p.sendPacket(pk)
    }

    override fun handle(response: String?) {
        // Missing / empty / blank body means the form was closed - never a button click.
        if (response.isNullOrBlank()) {
            closeFunc?.run()
            return
        }

        val buttonsID = try {
            Gson().fromJson(response, Int::class.java)
        } catch (e: Exception) {
            null
        }

        if (buttonsID == null) {
            closeFunc?.run()
            return
        }

        // Never let an out-of-range index take the proxy down: treat it as a close.
        if (buttonsID < 0 || buttonsID >= elements.size) {
            closeFunc?.run()
            return
        }

        elements[buttonsID].call()
    }

    fun addElement(vararg button: SimpleFormElement) {
        button.forEach { elements.add(it) }
    }
}
