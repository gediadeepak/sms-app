package com.gediadeepak.smsapp.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gediadeepak.smsapp.R
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.sin

@Composable
fun SandeshLogo(modifier: Modifier = Modifier) {
    Image(painterResource(R.drawable.sandesh_logo), contentDescription = "DirectMessage: a winged message lifted by a hand",
        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary), modifier = modifier)
}

/** Native animation keeps the original hand/winged mark, with no baked-in old wordmark. */
@Composable
fun SandeshSplash(onFinished: () -> Unit) {
    val entrance=remember {Animatable(0f)}
    val flight=remember {Animatable(0f)}
    val finish by rememberUpdatedState(onFinished)
    BackHandler {finish()}
    LaunchedEffect(Unit) {
        coroutineScope {
            launch {entrance.animateTo(1f,tween(600,easing=FastOutSlowInEasing))}
            launch {flight.animateTo(1f,tween(1700,easing=FastOutSlowInEasing))}
        }
        finish()
    }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).pointerInput(Unit) {
        awaitPointerEventScope {while(true)awaitPointerEvent().changes.forEach {it.consume()}}
    },
        verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally) {
        SandeshLogo(Modifier.widthIn(max=260.dp).fillMaxWidth(.68f).aspectRatio(1f).graphicsLayer {
            alpha=entrance.value
            scaleX=.9f+.1f*entrance.value;scaleY=scaleX
            translationY=-18.dp.toPx()*sin(flight.value*Math.PI).toFloat()
        })
        Spacer(Modifier.height(24.dp))
        Text("DirectMessage",color=MaterialTheme.colorScheme.primary,fontSize=30.sp,fontWeight=FontWeight.SemiBold,
            modifier=Modifier.graphicsLayer {alpha=entrance.value})
    }
}
