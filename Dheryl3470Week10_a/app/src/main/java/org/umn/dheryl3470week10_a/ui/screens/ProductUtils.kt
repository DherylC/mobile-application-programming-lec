package org.umn.dheryl3470week10_a.ui.screens

import java.text.NumberFormat
import java.util.Locale

fun formatPrice(value: Double): String {
    return NumberFormat.getNumberInstance(
        Locale("id", "ID")
    ).format(value)
}

