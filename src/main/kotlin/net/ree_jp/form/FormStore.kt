package net.ree_jp.form

import net.ree_jp.form.type.Form

class FormStore {
    companion object {
        val instance: FormStore = FormStore()
    }

    private val allForms = mutableMapOf<String, MutableMap<Int, Form>>()
    private val formIDCounter = mutableMapOf<String, Int>()

    fun storeForm(user: String, form: Form, id: Int?): Int {
        val finalID = id ?: createFormID(user)

        val forms = allForms[user]
        if (forms == null) {
            allForms[user] = mutableMapOf(finalID to form)
        } else {
            forms[finalID] = form
            allForms[user] = forms
        }
        return finalID
    }

    private fun createFormID(user: String): Int {
        var id = formIDCounter[user]
        if (id == null) {
            id = 3000
        } else {
            id += 1
        }
        formIDCounter[user] = id
        return id
    }

    fun takeForm(user: String, id: Int): Form? {
        val forms = allForms[user] ?: return null

        forms[id]?.let {
            forms.remove(id)
            return it
        }

        // Fallback: the client echoed an id we do not know (client/proxy id decoding issue).
        // With exactly one form pending for this player it can only be the form being answered.
        if (forms.size == 1) {
            val entry = forms.entries.first()
            forms.remove(entry.key)
            return entry.value
        }

        return null
    }
}
