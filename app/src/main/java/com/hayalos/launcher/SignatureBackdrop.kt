package com.hayalos.launcher
import androidx.compose.foundation.Canvas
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
                glow(Color(0xFF4C20C9).copy(alpha=.48f),.12f,.35f,.65f)
                glow(Color(0xFF04BFC3).copy(alpha=.38f),.83f,.12f,.72f)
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
                glow(Color(0xFFD38830).copy(alpha=.28f),.04f,.89f,.55f)
                glow(Color(0xFFA35A2F).copy(alpha=.24f),.97f,.08f,.58f)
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
            "skin-mystic" -> {
                val center = pt(.79f, .24f)
                val radius = minOf(w,h) * .104f
                glow(Color(0x995F54BC), .79f, .24f, .67f)
                glow(Color(0x774444AE), .17f, .69f, .49f)
                repeat(64) {
                    drawCircle(theme.hues.c.copy(alpha = .48f), h * .0013f, pt(r.nextFloat(), r.nextFloat() * .74f))
                }
                repeat(12) { i ->
                    rotate(i * 30f, center) {
                        drawCircle(theme.hues.a.copy(alpha = .32f), radius, center - Offset(0f, radius), style = Stroke(h * .0013f))
                        drawCircle(theme.hues.a, radius * .028f, center - Offset(0f, radius * 2.1f))
                    }
                }
                drawCircle(Brush.radialGradient(listOf(Color.White, theme.hues.a), center, radius), radius * .64f, center)
                drawCircle(Color(0xFF332859), radius * .59f, center - Offset(radius * .23f, radius * .18f))
                wave(.81f, Color(0x882B244B), .14f)
                wave(.92f, Color(0xCC15132E), .06f)
            }
            "skin-polar" -> {
                glow(Color(0x953577B7), .90f, .04f, .67f)
                glow(Color(0x85359994), .15f, .43f, .42f)
                repeat(78) {
                    drawCircle(Color.White.copy(alpha = .18f + r.nextFloat() * .5f),
                        h * (.0006f + r.nextFloat() * .0011f), pt(r.nextFloat(), r.nextFloat() * .64f))
                }
                // Transparent curtains, each with a sharply lit lower edge.
                repeat(3) { i ->
                    val offset = i * .088f
                    val curtain = Path().apply {
                        moveTo(0f, h*(.47f-offset))
                        cubicTo(.36f*w, h*(.05f+offset), .64f*w, .67f*h, w, h*(.14f+offset))
                    }
                    val light = listOf(Color(0xFF4CFFC9),Color(0xFF4FCEFC),Color(0xFFA787FF))[i]
                    drawPath(curtain,light.copy(alpha=.58f),style=Stroke(h*.0018f))
                    curtain.lineTo(w,0f); curtain.lineTo(0f,0f); curtain.close()
                    drawPath(curtain, Brush.verticalGradient(listOf(Color.Transparent, light.copy(alpha=.28f)), 0f, .43f*h))
                }
                ridge(.72f,Color(0xFF103858),.23f)
                ridge(.80f,Color(0xFF092738),.17f)
                wave(.89f,Color(0xFF061626),.09f)
            }
            "skin-copper" -> {
                glow(Color(0x88652F20),.87f,.21f,.72f)
                val metal = Brush.linearGradient(listOf(Color(0xFF734332),Color(0xFFFFDCAC),Color(0xFFA45A35),Color(0xFFFFB572)),pt(.45f,0f),pt(1f,.8f))
                val origin = pt(.86f,.31f)
                val unit = minOf(w,h)
                for (i in 1..9) {
                    val radius = unit * (.065f + i*i*.006f)
                    drawCircle(metal,radius,origin,alpha=if(i==3 || i==6) .88f else .34f,
                        style=Stroke(unit * if(i==6) .006f else .0018f))
                }
                repeat(12) { i ->
                    val y = h*(.28f+i*.043f)
                    val contour = Path().apply {
                        moveTo(0f,y)
                        cubicTo(.32f*w,y-.19f*h,.47f*w,y+.54f*h,w,y+.25f*h)
                    }
                    drawPath(contour,metal,alpha=if(i%4==0) .65f else .18f,style=Stroke(unit*.002f))
                }
                drawCircle(metal,unit*.031f,origin)
            }
            "skin-pearl" -> {
                glow(Color(0xAA643489),.05f,.78f,.77f)
                glow(Color(0xAA883960),.95f,.32f,.73f)
                val pearl=pt(.81f,.28f)
                val radius=minOf(w,h)*.105f
                val silk=Brush.linearGradient(listOf(Color(0xFFD8AEFF),Color(0xFF7841AA),Color(0xFFFFACDB)),pt(0f,.8f),pt(1f,.15f))
                repeat(9) { i ->
                    val y=.70f+i*.028f
                    val fold=Path().apply {
                        moveTo(0f,h*y)
                        cubicTo(w*.44f,h*(y+.32f), w*.60f,h*(y-.61f+i*.03f), w,h*(y-.20f))
                        lineTo(w,h);lineTo(0f,h);close()
                    }
                    drawPath(fold,silk,alpha=.10f)
                    drawPath(fold,silk,alpha=.40f,style=Stroke(h*.0014f))
                }
                drawCircle(Brush.radialGradient(listOf(Color.White,Color(0xFFF2BCD9),Color(0xFF693A8A),Color(0xFFDEBAFF)),
                    pearl-Offset(radius*.33f,radius*.42f),radius*1.54f),radius,pearl)
                rotate(-22f,pearl) {
                    drawOval(silk,pearl-Offset(radius*1.88f,radius*.37f),Size(radius*3.76f,radius*.74f),style=Stroke(radius*.018f))
                }
            }
            "skin-nature" -> {glow(Color(0xFFD7D88A).copy(alpha=.32f),.56f,.04f,.7f);ridge(.45f,Color(0xFF385C43),.2f);ridge(.60f,Color(0xFF244C38),.17f);repeat(56){i->tree(i/55f,.82f+r.nextFloat()*.1f,.13f+r.nextFloat()*.24f,Color(0xFF173A29).copy(alpha=.72f))};wave(.91f,Color(0xFF648F8C),.15f);wave(.96f,Color(0xFF355B5A),.08f);repeat(18){i->drawLine(Color(0xFFC2E0D8).copy(alpha=.25f),pt(.72f+i*.013f,.83f),pt(.68f+i*.015f,.98f),h*.0018f)};repeat(45){i->leaf(if(i%2==0)r.nextFloat()*.10f else .9f+r.nextFloat()*.1f,if(i<25)r.nextFloat()*.18f else .85f+r.nextFloat()*.15f,.017f+r.nextFloat()*.035f,Color(0xFF81A547).copy(alpha=.65f))}}
            "skin-love" -> {glow(Color(0xFFD35E76).copy(alpha=.45f),.38f,.22f,1f);repeat(8){i->wave(.74f+i*.045f,Color(0xFFD78D9A).copy(alpha=.09f+i*.015f),.19f)};for(center in listOf(pt(.035f,.19f),pt(.96f,.96f),pt(.07f,.99f))){val s=h*.078f;repeat(26){i->val a=i*2.39996f;val d=s*(.2f+i*.022f);val q=Offset(center.x+cos(a)*d,center.y+sin(a)*d);rotate(a*180f/PI.toFloat(),q){drawOval(Brush.radialGradient(listOf(Color(0xFFE35D78),Color(0xFF7F203D)),q,s),Offset(q.x-s*.44f,q.y-s*.32f),Size(s*.88f,s*.64f))}}};repeat(20){leaf(r.nextFloat(),.83f+r.nextFloat()*.17f,.014f,Color(0xFFD57588).copy(alpha=.48f))}}
            "skin-islamic" -> {glow(Color(0xFF69A6A0).copy(alpha=.42f),.5f,.1f,.86f);for(i in 0..5)mosque(i*.21f,.98f,.12f+if(i%2==0).055f else 0f);mosque(.52f,.15f,.10f);val q=pt(.65f,.035f);drawCircle(Color(0xFFF0D69A),h*.026f,q);drawCircle(Color(0xFF12474C),h*.024f,Offset(q.x+h*.012f,q.y-h*.007f));val step=h*.082f;for(ix in 0..(w/step).toInt())for(iy in 0..(h/step).toInt()){if(ix<2||ix>w/step-2||iy<1||iy>h/step-2){val star=Path().apply{repeat(16){i->val a=i*PI/8;val rad=step*(if(i%2==0).50f else .25f);val x=ix*step+cos(a).toFloat()*rad;val y=iy*step+sin(a).toFloat()*rad;if(i==0)moveTo(x,y)else lineTo(x,y)};close()};drawPath(star,Color(0xFFE0BE73).copy(alpha=.48f),style=Stroke(h*.0012f))}};for(x in listOf(.025f,.975f)){drawLine(theme.hues.c,pt(x,0f),pt(x,.13f),1f);glow(theme.hues.c.copy(alpha=.35f),x,.16f,.15f);drawRect(theme.hues.c.copy(alpha=.6f),pt(x-.009f,.135f),Size(w*.018f,h*.06f))}}
            "skin-space" -> {glow(Color(0xFF7740C1).copy(alpha=.55f),.87f,.19f,.85f);glow(Color(0xFF2257A7).copy(alpha=.6f),.15f,.75f,.9f);repeat(460){drawCircle(Color(0xFFE1E6FF).copy(alpha=.15f+r.nextFloat()*.64f),.35f+r.nextFloat()*h*.0018f,pt(r.nextFloat(),r.nextFloat()))};repeat(16){i->glow(Color(0xFF805AC5).copy(alpha=.1f),i/15f,.82f-i*.045f,.22f)};val q=pt(.53f,1.45f);drawCircle(Color(0xFF243F77),h*.57f,q);drawCircle(Color(0xFF89B9F4).copy(alpha=.65f),h*.57f,q,style=Stroke(h*.003f));val sat=pt(.032f,.13f);drawCircle(Color(0xFF3B477B),h*.037f,sat);rotate(-24f,sat){drawOval(Color(0xFFAD9BD7).copy(alpha=.65f),Offset(sat.x-h*.067f,sat.y-h*.013f),Size(h*.134f,h*.026f),style=Stroke(1.5f))}}
            "skin-light" -> {drawRect(Brush.verticalGradient(listOf(Color(0xFFE6F0F7),Color(0xFFF9F8F4),Color(0xFFF3E7DA))));wave(.43f,Color(0xFFD1E5F2).copy(alpha=.6f),.26f);wave(.80f,Color(0xFFBBDDEA).copy(alpha=.68f),.21f);wave(.94f,Color(0xFFF4E0CB).copy(alpha=.82f),.17f)}
            "skin-tech" -> {glow(Color(0xFF138F99).copy(alpha=.25f),.5f,.1f,.85f);repeat(27){i->val y=i/26f;val x=.05f+r.nextFloat()*.17f;for(sign in listOf(-1f,1f)){val edge=if(sign==1f)0f else 1f;val q=pt(edge+sign*x,y);val end=pt(edge+sign*(x+.05f),y-.055f);drawPath(Path().apply{moveTo(edge*w,y*h);lineTo(q.x,q.y);lineTo(end.x,end.y);lineTo(end.x+sign*w*.05f,end.y)},theme.hues.a.copy(alpha=.24f),style=Stroke(1.2f));drawCircle(theme.hues.a.copy(alpha=.5f),h*.0026f,end)}}}
            "skin-art" -> {val paint=listOf(Color(0xFF2C7580),Color(0xFFB38447),Color(0xFFAB675B),Color(0xFF243F58),Color(0xFFD1AA78));repeat(90){i->val x=r.nextFloat();val y=r.nextFloat();val l=.08f+r.nextFloat()*.30f;drawPath(Path().apply{moveTo(x*w,y*h);cubicTo((x+l*.4f)*w,(y-.17f)*h,(x+l*.8f)*w,(y-.12f)*h,(x+l)*w,(y-.25f)*h)},paint[i%5].copy(alpha=.16f+r.nextFloat()*.25f),style=Stroke(h*(.014f+r.nextFloat()*.055f)))}}
            "skin-animals","skin-sunset","skin-sea" -> {val sea=theme.id=="skin-sea";drawRect(Brush.verticalGradient(if(sea)listOf(Color(0xFF244F66),Color(0xFF79A8AF),Color(0xFFD7BC82))else listOf(Color(0xFF704D45),Color(0xFFCE9255),Color(0xFFEBBC76))));glow(Color(0xFFFFD895).copy(alpha=.6f),.81f,.27f,.63f);drawCircle(Color(0xFFF7D895).copy(alpha=.72f),h*.12f,pt(.81f,.27f));ridge(.70f,if(sea)Color(0xFF3C7884)else Color(0xFF6B6541),.11f);wave(.85f,if(sea)Color(0xFF4B8E9A)else Color(0xFF555D36),.05f);wave(.95f,if(sea)Color(0xFFD7BC82)else Color(0xFF333D24),.09f);if(theme.id=="skin-animals"){for(x in listOf(.04f,.97f)){val q=pt(x,.97f);val s=h*.19f;val c=Color(0xFF2A321E);drawLine(c,q,Offset(q.x,q.y-s),s*.07f);repeat(5){i->drawOval(c,Offset(q.x-s*.70f+i*s*.20f,q.y-s*(.95f+(i%2)*.10f)),Size(s*.65f,s*.18f))}};for(x in listOf(.91f,.95f)){val q=pt(x,.96f);val s=h*.1f;val c=Color(0xFF3D3423);drawOval(c,Offset(q.x-s*.4f,q.y-s*.6f),Size(s*.72f,s*.3f));drawLine(c,Offset(q.x+s*.18f,q.y-s*.48f),Offset(q.x+s*.4f,q.y-s*1.1f),s*.12f);drawOval(c,Offset(q.x+s*.33f,q.y-s*1.17f),Size(s*.27f,s*.12f));for(i in 0..3)drawLine(c,Offset(q.x+(i-1.5f)*s*.14f,q.y-s*.42f),Offset(q.x+(i-1.5f)*s*.14f,q.y),s*.045f)}}}
            "skin-history" -> {drawRect(Brush.verticalGradient(listOf(Color(0xFF9B7751),Color(0xFFC3A06F),Color(0xFF806042))));repeat(2500){drawCircle(Color(0xFF4D3528).copy(alpha=.05f+r.nextFloat()*.10f),.5f+r.nextFloat()*1.8f,pt(r.nextFloat(),r.nextFloat()))};repeat(26){i->val y=i/25f;drawPath(Path().apply{moveTo(0f,y*h);repeat(18){j->lineTo(j*w/17f,(y+(r.nextFloat()-.5f)*.08f)*h)}},Color(0xFF66482E).copy(alpha=.2f),style=Stroke(.8f))};for(q in listOf(pt(.04f,.96f),pt(.96f,.88f))){val rad=h*.12f;repeat(4){i->drawCircle(Color(0xFF5D402A).copy(alpha=.7f),rad*(1f-i*.15f),q,style=Stroke(1.5f))};repeat(16){i->val a=i*PI/8;drawLine(Color(0xFF5D402A),Offset(q.x+cos(a).toFloat()*rad*.77f,q.y+sin(a).toFloat()*rad*.77f),Offset(q.x+cos(a).toFloat()*rad,q.y+sin(a).toFloat()*rad),1f)};drawPath(Path().apply{moveTo(q.x,q.y-rad*.9f);lineTo(q.x+rad*.16f,q.y);lineTo(q.x,q.y+rad*.9f);lineTo(q.x-rad*.16f,q.y);close()},Color(0xFF684627))}}
            "skin-gs","skin-fb","skin-bjk","skin-ts" -> {repeat(10){i->val x=w*(i-2)*.17f;drawPath(Path().apply{moveTo(x,0f);lineTo(x+w*.09f,0f);lineTo(x+w*.34f,h);lineTo(x+w*.25f,h);close()},(if(i%2==0)theme.hues.a else theme.hues.c).copy(alpha=.25f))};drawOval(Color(0xFF26333D),pt(-.15f,.45f),Size(w*1.3f,h*.85f));repeat(1000){drawCircle(homePalette(theme)[it%10].copy(alpha=.45f),h*.0015f,pt(r.nextFloat(),.52f+r.nextFloat()*.33f))};drawOval(Brush.verticalGradient(listOf(Color(0xFF54764C),Color(0xFF233C2C))),pt(-.08f,.83f),Size(w*1.16f,h*.30f));drawLine(Color.White.copy(alpha=.36f),pt(.5f,.83f),pt(.5f,1f),1.5f);for(x in listOf(.035f,.965f)){glow(Color.White.copy(alpha=.45f),x,.48f,.27f);repeat(5){i->drawCircle(Color.White.copy(alpha=.85f),h*.0035f,pt(x+(i-2)*.006f,.48f))}}}
        }
        if(!theme.light)drawRect(Brush.verticalGradient(listOf(Color.Black.copy(alpha=.12f),Color.Black.copy(alpha=.23f),Color.Black.copy(alpha=.10f))))
    }
}
