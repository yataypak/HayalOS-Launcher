package com.hayalos.launcher

/** The public station directory is optional; local/custom station playback is independent. */
internal object HayTvRadioDirectoryPolicy {
    fun shouldLoad(selectedSource: String?, directoryId: String, existingRadio: Boolean, explicitlyRequested: Boolean): Boolean =
        when {
            selectedSource != null && selectedSource != directoryId -> false
            explicitlyRequested -> true
            selectedSource == directoryId -> true
            else -> !existingRadio
        }
}
