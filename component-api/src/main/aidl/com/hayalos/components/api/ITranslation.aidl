package com.hayalos.components.api;

interface ITranslation {
    String[] languages();
    void prepare(String source, String target, boolean wifiOnly);
    String translate(String source, String target, String text);
}
