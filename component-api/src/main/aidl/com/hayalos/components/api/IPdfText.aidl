package com.hayalos.components.api;

import android.os.ParcelFileDescriptor;

interface IPdfText {
    int pageCount(in ParcelFileDescriptor pdf);
    String extractPage(in ParcelFileDescriptor pdf, int pageIndex);
    String openDocument(in ParcelFileDescriptor pdf);
    int documentPageCount(String sessionId);
    String extractDocumentPage(String sessionId, int pageIndex);
    void closeDocument(String sessionId);
}
