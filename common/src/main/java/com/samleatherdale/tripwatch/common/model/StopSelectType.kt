package com.samleatherdale.tripwatch.common.model

enum class StopSelectType(val label: String) {
    ORIGIN("Origin"),
    DESTINATION("Destination"),
    NEW_STOP("New"),
    EDIT_STOP("Edit");

    fun getLabel(id: Int): String {
        return if (isFixed()) {
            this.label
        } else {
            "Stop ${id + 1}"
        }
    }

    private fun isFixed(): Boolean {
        return listOf(ORIGIN, DESTINATION).contains(this)
    }
}