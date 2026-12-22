package com.hayalos.components.api;

import android.os.ParcelFileDescriptor;

interface IPdfText {
    String openDocument(in ParcelFileDescriptor pdf);
    int pageCount(String sessionId);
    String extractPage(String sessionId, int pageIndex);
    void closeDocument(String sessionId);
}
