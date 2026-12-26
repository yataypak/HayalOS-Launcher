package com.hayalos.launcher

import java.util.Locale

/** Provider prefixes such as "Ulusal • Haber" are metadata, not extra navigation chips. */
internal object HayTvLiveCategoryPolicy {
    private val aliases = linkedMapOf(
        "Ulusal" to listOf("ulusal", "national", "genel", "ülke", "ulke", "turkey", "türkiye"),
        "Haber" to listOf("haber", "news", "breaking"),
        "Spor" to listOf("spor", "sport", "beinsport", "tivibu sport"),
        "Film" to listOf("film", "movie", "cinema"),
        "Dizi" to listOf("dizi", "series", "tv show"),
        "Belgesel" to listOf("belgesel", "documentary", "docu"),
        "Çocuk" to listOf("çocuk", "cocuk", "kids", "children"),
        "Müzik" to listOf("müzik", "muzik", "music"),
        "Yerel" to listOf("yerel", "local", "regional"),
        "Ekonomi" to listOf("ekonomi", "economy", "business", "finance"),
        "Dünya" to listOf("dünya", "dunya", "world", "international"),
        "Eğlence" to listOf("eğlence", "eglence", "entertainment", "variety"),
        "Radyo" to listOf("radyo", "radio"),
        "Eğitim" to listOf("eğitim", "egitim", "education")
    )
    val order:List<String> = aliases.keys.toList()
    fun canonical(raw:String):List<String> {
        val group=raw.lowercase(Locale.ROOT).replace('ı','i').replace("\u0307","")
        val matches=aliases.filterValues { names->names.any { group.contains(it) } }.keys.toList()
        // "Ulusal" is the general group only when no more specific genre is supplied.
        // News/economy/sports remain exactly one category even with a national prefix.
        return if(matches.size>1) matches.filterNot{it=="Ulusal"} else matches
    }
    fun catalogKeys(raw:String):List<String> {
        val canonical=canonical(raw)
        if(canonical.isNotEmpty()) return canonical
        return listOf("Diğer",raw.trim()).filter{it.isNotEmpty()&&it!="Tümü"}.distinct()
    }
    fun matches(raw:String,selected:String):Boolean = if(selected=="Tümü") true else
        catalogKeys(raw).any { it.equals(selected,true) }
}

/** Heights are actual overlay dp, not a percentage scaled independently of real controls. */
internal object HayTvPrismGeometry {
    const val CATEGORY_HEIGHT=32f
    const val FOOTER_HEIGHT=58f
    fun railHeight(viewHeight:Float):Float=(viewHeight*.112f).coerceIn(48f,84f)
    fun footerHeight(movieOrSeries:Boolean,viewHeight:Float):Float = if(movieOrSeries) (viewHeight*.29f).coerceIn(90f,145f) else FOOTER_HEIGHT
    fun bottomReserve(viewHeight:Float,movieOrSeries:Boolean=false):Float =
        railHeight(viewHeight)+CATEGORY_HEIGHT+footerHeight(movieOrSeries,viewHeight)+34f // row gaps, box padding, bottom inset, safety
    fun sideHeight(viewHeight:Float,top:Float,movieOrSeries:Boolean=false):Float =
        (viewHeight-top-bottomReserve(viewHeight,movieOrSeries)).coerceAtLeast(1f)
}
