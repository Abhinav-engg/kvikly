package com.abhinav.kvickly.feature.worker.data.mapper

import com.abhinav.kvickly.feature.worker.WorkerConstants
import com.abhinav.kvickly.feature.worker.domain.models.WorkerField

internal fun parseWorkerField(raw: String): WorkerField? =
    when (raw.trim()) {
        WorkerConstants.FIELD_NAME -> WorkerField.NAME
        WorkerConstants.FIELD_GENDER -> WorkerField.GENDER
        WorkerConstants.FIELD_DATE_OF_BIRTH -> WorkerField.DATE_OF_BIRTH
        WorkerConstants.FIELD_ALTERNATE_MOBILE -> WorkerField.ALTERNATE_MOBILE
        WorkerConstants.FIELD_EMAIL -> WorkerField.EMAIL
        WorkerConstants.FIELD_BIO -> WorkerField.BIO
        WorkerConstants.FIELD_ADDRESS -> WorkerField.ADDRESS
        WorkerConstants.FIELD_PINCODE -> WorkerField.PINCODE
        WorkerConstants.FIELD_STATE -> WorkerField.STATE
        WorkerConstants.FIELD_CITY -> WorkerField.CITY
        WorkerConstants.FIELD_SERVICE_AREA -> WorkerField.SERVICE_AREA
        WorkerConstants.FIELD_PROFILE_PICTURE -> WorkerField.PROFILE_PICTURE
        else -> null
    }
