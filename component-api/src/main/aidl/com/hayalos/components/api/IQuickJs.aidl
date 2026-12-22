package com.hayalos.components.api;

interface IQuickJs {
    String engineVersion();
    String executePlugin(in String pluginCode, in String tmdbId, in String mediaType, int season, int episode, in String tmdbApiKey);
}
