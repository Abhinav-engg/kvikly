package com.abhinav.kvickly.feature.worker.domain

import com.abhinav.kvickly.feature.worker.WorkerConstants

fun maskAadhaarNumber(aadhaar: String): String {
    val digits = aadhaar.filter(Char::isDigit)
    return if (digits.length == WorkerConstants.AADHAAR_LENGTH) {
        digits.takeLast(WorkerConstants.AADHAAR_VISIBLE_SUFFIX_LENGTH)
    } else {
        ""
    }
}
