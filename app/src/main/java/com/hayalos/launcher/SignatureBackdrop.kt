package com.hayalos.launcher
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Independent full-screen artwork; media and interactive controls are never baked into it. */
@Composable
internal fun SignatureSceneBackdrop(theme: AppTheme, modifier: Modifier = Modifier) {
    val originalArt = when (theme.id) {
        "skin-aurora-tv", "skin-web-aurora-experience" -> R.drawable.hayal_ref_aurora
        "skin-gold-vista", "skin-web-signature-studio", "skin-gold-aurora" -> R.drawable.hayal_ref_gold
        "skin-sky-cloud" -> R.drawable.hayal_ref_cloud
        "skin-neon-circuit" -> R.drawable.hayal_ref_circuit
        else -> 0
    }
    if (originalArt != 0) {
        Box(modifier.fillMaxSize()) {
            Image(painterResource(originalArt), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            if (theme.id !in setOf("skin-sky-cloud","skin-neon-circuit")) Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(
                Color.Black.copy(alpha=.22f), Color.Black.copy(alpha=if (theme.id == "skin-gold-vista") .30f else .16f), Color.Black.copy(alpha=.60f)))))
        }
        return
    }
    Canvas(modifier.fillMaxSize()) {
        drawRect(homeBackgroundBrush(theme))
        val w=size.width; val h=size.height
        if(w<1f || h<1f) return@Canvas
        val r=Random(1709+theme.id.hashCode())
        fun pt(x:Float,y:Float)=Offset(x*w,y*h)
        fun glow(c:Color,x:Float,y:Float,rad:Float) { val q=pt(x,y);drawCircle(Brush.radialGradient(listOf(c,Color.Transparent),q,h*rad),h*rad,q) }
        fun wave(y:Float,c:Color,a:Float) { drawPath(Path().apply {moveTo(0f,h*y);cubicTo(w*.25f,h*(y-a),w*.72f,h*(y+a),w,h*(y-a*.5f));lineTo(w,h);lineTo(0f,h);close()},c) }
        fun ridge(y:Float,c:Color,a:Float) {drawPath(Path().apply{moveTo(0f,h*y);repeat(22){i->lineTo(w*i/21f,h*(y+(r.nextFloat()-.5f)*a))};lineTo(w,h);lineTo(0f,h);close()},c)}
        fun tree(x:Float,y:Float,t:Float,c:Color) {val q=pt(x,y);drawLine(c,q,Offset(q.x,q.y-h*t),h*t*.045f);repeat(4){i->val cy=q.y-h*t*(.24f+i*.18f);val s=h*t*(.28f-i*.045f);drawPath(Path().apply{moveTo(q.x,cy-h*t*.38f);lineTo(q.x-s,cy+h*t*.16f);lineTo(q.x+s,cy+h*t*.16f);close()},c)}}
        fun leaf(x:Float,y:Float,s:Float,c:Color) {val q=pt(x,y);val z=h*s;rotate(r.nextFloat()*360f,q){drawPath(Path().apply{moveTo(q.x,q.y);cubicTo(q.x-z,q.y-z*.65f,q.x-z,q.y+z*.5f,q.x,q.y+z*1.35f);cubicTo(q.x+z,q.y+z*.55f,q.x+z,q.y-z*.65f,q.x,q.y);close()},c)}}
        fun mosque(x:Float,y:Float,s:Float) {val q=pt(x,y);val z=h*s;val c=Color(0xFF062B32);drawRect(c,Offset(q.x-z*.64f,q.y-z*.35f),Size(z*1.28f,z*.35f));drawPath(Path().apply{moveTo(q.x-z*.64f,q.y-z*.35f);cubicTo(q.x-z*.65f,q.y-z*.7f,q.x-z*.2f,q.y-z*.78f,q.x,q.y-z);cubicTo(q.x+z*.2f,q.y-z*.78f,q.x+z*.65f,q.y-z*.7f,q.x+z*.64f,q.y-z*.35f);close()},c);for(sign in listOf(-1f,1f)){val mx=q.x+sign*z*.89f;drawRect(c,Offset(mx-z*.07f,q.y-z*1.12f),Size(z*.14f,z*1.12f));drawPath(Path().apply{moveTo(mx-z*.12f,q.y-z*1.12f);lineTo(mx,q.y-z*1.42f);lineTo(mx+z*.12f,q.y-z*1.12f);close()},c)}}
        when(theme.id) {
            "skin-aurora-glass" -> {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF070A20), Color(0xFF122B48), Color(0xFF090D25))))
                glow(Color(0xFF6425EA).copy(alpha=.76f),.07f,.40f,.78f)
                glow(Color(0xFF09DDD5).copy(alpha=.70f),.83f,.12f,.83f)
                repeat(13) { i ->
                    val y=.08f+i*.023f
                    val path=Path().apply { moveTo(-w*.1f,h*(y+.18f)); cubicTo(w*.24f,h*(y-.25f),w*.55f,h*(y+.29f),w*1.1f,h*(y-.09f)) }
                    drawPath(path, Brush.horizontalGradient(listOf(Color.Transparent,Color(0xFFAD74FF).copy(alpha=.16f),Color(0xFF40F2CD).copy(alpha=.22f),Color.Transparent)), style=Stroke(h*.024f))
                }
                repeat(130) { drawCircle(Color.White.copy(alpha=.15f+r.nextFloat()*.48f), .5f+r.nextFloat()*h*.001f,pt(r.nextFloat(),r.nextFloat()*.57f)) }
                ridge(.78f,Color(0xFF172440),.13f);ridge(.87f,Color(0xFF090F22),.09f)
            }
            "skin-obsidian-cinema" -> {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF121114),Color(0xFF08090D),Color(0xFF17100C))))
                glow(Color(0xFFE9A63F).copy(alpha=.57f),.02f,.89f,.55f)
                glow(Color(0xFFC27631).copy(alpha=.50f),.97f,.02f,.56f)
                repeat(6) { i ->
                    val n=i*.025f
                    for (flip in listOf(false,true)) {
                        val p=Path().apply { if(flip){moveTo(w*(.54f+n),0f);cubicTo(w*.9f,h*.09f,w*.74f,h*.29f,w,h*(.37f+n))}else{moveTo(0f,h*(.64f-n));cubicTo(w*.29f,h*.91f,w*.18f,h*.96f,w*(.5f-n),h)} }
                        drawPath(p,Color(0xFFF3B96B).copy(alpha=.26f-i*.023f),style=Stroke(h*.002f))
                    }
                }
            }
            "skin-solar-luxe" -> {
                drawRect(Brush.verticalGradient(listOf(Color(0xFFD1E7FB),Color(0xFFF6F9FD),Color(0xFFFFE3C8))))
                glow(Color(0xFFFFD195).copy(alpha=.75f),.84f,.12f,.55f)
                drawCircle(Color(0xFFFFF2D8).copy(alpha=.72f),h*.09f,pt(.84f,.15f))
                wave(.55f,Color(0xFFC6DEEF).copy(alpha=.8f),.16f)
                wave(.78f,Color(0xFF9FC9E3).copy(alpha=.72f),.12f)
                wave(.94f,Color(0xFFF1C6AE).copy(alpha=.76f),.12f)
            }
            "skin-nature" -> {glow(Color(0xFFD7D88A).copy(alpha=.32f),.56f,.04f,.7f);ridge(.45f,Color(0xFF385C43),.2f);ridge(.60f,Color(0xFF244C38),.17f);repeat(56){i->tree(i/55f,.82f+r.nextFloat()*.1f,.13f+r.nextFloat()*.24f,Color(0xFF173A29).copy(alpha=.72f))};wave(.91f,Color(0xFF648F8C),.15f);wave(.96f,Color(0xFF355B5A),.08f);repeat(18){i->drawLine(Color(0xFFC2E0D8).copy(alpha=.25f),pt(.72f+i*.013f,.83f),pt(.68f+i*.015f,.98f),h*.0018f)};repeat(45){i->leaf(if(i%2==0)r.nextFloat()*.10f else .9f+r.nextFloat()*.1f,if(i<25)r.nextFloat()*.18f else .85f+r.nextFloat()*.15f,.017f+r.nextFloat()*.035f,Color(0xFF81A547).copy(alpha=.65f))}}
            "skin-islamic" -> {glow(Color(0xFF69A6A0).copy(alpha=.42f),.5f,.1f,.86f);for(i in 0..5)mosque(i*.21f,.98f,.12f+if(i%2==0).055f else 0f);mosque(.52f,.15f,.10f);val q=pt(.65f,.035f);drawCircle(Color(0xFFF0D69A),h*.026f,q);drawCircle(Color(0xFF12474C),h*.024f,Offset(q.x+h*.012f,q.y-h*.007f));val step=h*.082f;for(ix in 0..(w/step).toInt())for(iy in 0..(h/step).toInt()){if(ix<2||ix>w/step-2||iy<1||iy>h/step-2){val star=Path().apply{repeat(16){i->val a=i*PI/8;val rad=step*(if(i%2==0).50f else .25f);val x=ix*step+cos(a).toFloat()*rad;val y=iy*step+sin(a).toFloat()*rad;if(i==0)moveTo(x,y)else lineTo(x,y)};close()};drawPath(star,Color(0xFFE0BE73).copy(alpha=.48f),style=Stroke(h*.0012f))}};for(x in listOf(.025f,.975f)){drawLine(theme.hues.c,pt(x,0f),pt(x,.13f),1f);glow(theme.hues.c.copy(alpha=.35f),x,.16f,.15f);drawRect(theme.hues.c.copy(alpha=.6f),pt(x-.009f,.135f),Size(w*.018f,h*.06f))}}
            "skin-space" -> {glow(Color(0xFF7740C1).copy(alpha=.55f),.87f,.19f,.85f);glow(Color(0xFF2257A7).copy(alpha=.6f),.15f,.75f,.9f);repeat(460){drawCircle(Color(0xFFE1E6FF).copy(alpha=.15f+r.nextFloat()*.64f),.35f+r.nextFloat()*h*.0018f,pt(r.nextFloat(),r.nextFloat()))};repeat(16){i->glow(Color(0xFF805AC5).copy(alpha=.1f),i/15f,.82f-i*.045f,.22f)};val q=pt(.53f,1.45f);drawCircle(Color(0xFF243F77),h*.57f,q);drawCircle(Color(0xFF89B9F4).copy(alpha=.65f),h*.57f,q,style=Stroke(h*.003f));val sat=pt(.032f,.13f);drawCircle(Color(0xFF3B477B),h*.037f,sat);rotate(-24f,sat){drawOval(Color(0xFFAD9BD7).copy(alpha=.65f),Offset(sat.x-h*.067f,sat.y-h*.013f),Size(h*.134f,h*.026f),style=Stroke(1.5f))}}
            "skin-nova-command" -> {
                glow(Color(0xFF233C60).copy(alpha=.40f),.78f,.23f,.58f)
                glow(Color(0xFFA78959).copy(alpha=.22f),.16f,.78f,.42f)
                repeat(5) { i ->
                    val gap=i*.025f
                    drawPath(Path().apply {moveTo(0f,h*(.88f+gap));lineTo(w*(.57f+gap),0f)},
                        theme.hues.a.copy(alpha=.12f-i*.015f),style=Stroke(h*.0015f))
                }
            }
            "skin-mosaic-pro" -> {
                glow(Color(0xFF229763).copy(alpha=.55f),.82f,.12f,.66f)
                drawPath(Path().apply{moveTo(0f,h*.53f);lineTo(w*.27f,h);lineTo(w*.12f,h);lineTo(0f,h*.76f);close()},Color(0xFF16894D).copy(alpha=.74f))
                drawPath(Path().apply{moveTo(w*.58f,0f);lineTo(w*.80f,h*.42f);lineTo(w,h*.05f);lineTo(w,0f);close()},Color(0xFF16884F).copy(alpha=.46f))
                repeat(4) { i->
                    val shift=i*.08f
                    drawPath(Path().apply {moveTo(w*(.70f+shift),0f);lineTo(w,h*(.28f+shift));lineTo(w,h*(.46f+shift));lineTo(w*(.59f+shift),0f);close()},
                        theme.hues.c.copy(alpha=.035f+i*.018f))
                }
            }
            "skin-aurora-tv" -> {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF031822), Color(0xFF0B3A50), Color(0xFF061D25))))
                glow(Color(0xFF02D3D3).copy(alpha=.37f),.72f,.13f,.80f)
                repeat(8) { i ->
                    val y=.045f+i*.025f
                    val path=Path().apply { moveTo(-w*.1f,h*(y+.2f));cubicTo(w*.32f,h*(y-.13f),w*.61f,h*(y+.21f),w*1.1f,h*(y-.03f)) }
                    drawPath(path,Brush.horizontalGradient(listOf(Color.Transparent,Color(0xFF06CDBB).copy(alpha=.22f),Color(0xFF50EAF4).copy(alpha=.12f),Color.Transparent)),style=Stroke(h*.022f))
                }
                repeat(95){ drawCircle(Color(0xFFC8F9FF).copy(alpha=.38f),.6f+r.nextFloat()*h*.001f,pt(r.nextFloat(),r.nextFloat()*.35f)) }
                ridge(.43f,Color(0xFF416A79),.19f);ridge(.49f,Color(0xFF234956),.17f);ridge(.65f,Color(0xFF0F3442),.14f)
                repeat(26){i->tree(i/25f,.78f,.12f+r.nextFloat()*.16f,Color(0xFF08242C))}
                wave(.82f,Color(0xFF0D4050),.085f);wave(.94f,Color(0xFF061D2B),.06f)
            }
            "skin-gold-vista" -> {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF332B25),Color(0xFFB87D44),Color(0xFF231F17))))
                glow(Color(0xFFFFB759).copy(alpha=.72f),.76f,.28f,.68f)
                drawCircle(Color(0xFFFFD18A).copy(alpha=.85f),h*.042f,pt(.76f,.26f))
                ridge(.40f,Color(0xFF74594B),.19f);ridge(.52f,Color(0xFF51463E),.17f);ridge(.64f,Color(0xFF293A31),.12f)
                repeat(35){i->tree(i/34f,.78f+r.nextFloat()*.08f,.13f+r.nextFloat()*.13f,Color(0xFF1A2A22))}
                wave(.81f,Color(0xFF5C5B43),.07f);wave(.95f,Color(0xFF1F241C),.06f)
                repeat(18){i->drawLine(Color(0xFFE8AA63).copy(alpha=.18f),pt(.74f+i*.013f,.82f),pt(.70f+i*.015f,.98f),h*.0018f)}
            }
            "skin-ivory-lounge" -> {
                drawRect(Brush.verticalGradient(listOf(Color(0xFFFFFAF3),Color(0xFFF3E7D8),Color(0xFFF9F2E9))))
                glow(Color(0xFFD0A582).copy(alpha=.18f),.9f,.12f,.55f)
                wave(.91f,Color(0xFFCBAE96).copy(alpha=.16f),.08f)
                wave(.98f,Color(0xFF986541).copy(alpha=.10f),.04f)
            }

        }
        if(!theme.light)drawRect(Brush.verticalGradient(listOf(Color.Black.copy(alpha=.12f),Color.Black.copy(alpha=.23f),Color.Black.copy(alpha=.10f))))
    }
}
