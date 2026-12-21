package com.hayalos.components.api;

import android.os.ParcelFileDescriptor;

interface IOcr {
    String recognize(in ParcelFileDescriptor image);
}
