package com.arupakaman.rutodesu.uiModules.about

import android.text.Spanned
import android.text.style.URLSpan
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.arupakaman.rutodesu.R
import com.arupakaman.rutodesu.uiModules.theme.ReiRed
import com.arupakaman.rutodesu.uiModules.theme.RutodesuTheme
import com.arupakaman.rutodesu.uiModules.theme.TextStyles

@Composable
fun AboutScreen(onContact: () -> Unit, onShare: () -> Unit, onRate: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().verticalScroll(rememberScrollState()), contentAlignment = Alignment.TopCenter) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 600.dp).padding(10.dp)
        ) {
            Paragraph(AnnotatedString(stringResource(R.string.msg_app_dedicated)), TextStyles.menu, 30.dp)
            Image(
                painter = painterResource(R.drawable.ic_rei_name),
                contentDescription = stringResource(R.string.title_rei),
                colorFilter = ColorFilter.tint(ReiRed),
                modifier = Modifier.padding(top = 10.dp).height(24.dp)
            )
            Paragraph(AnnotatedString(stringResource(R.string.title_root_god)), TextStyles.menu, 35.dp)
            Paragraph(AnnotatedString(stringResource(R.string.msg_about_root)), TextStyles.paragraph, 10.dp)
            Paragraph(linkedText(R.string.msg_about_rutodesu), TextStyles.paragraph, 30.dp)
            Action(R.string.title_contact, onContact, Modifier.padding(top = 50.dp))
            Row(Modifier.padding(top = 20.dp), horizontalArrangement = Arrangement.spacedBy(40.dp)) {
                Action(R.string.title_share, onShare)
                Action(R.string.title_rate, onRate)
            }
        }
    }
}

@Composable
private fun Paragraph(text: AnnotatedString, style: TextStyle, topPadding: Dp) {
    Text(
        text = text,
        style = style,
        color = RutodesuTheme.palette.text,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = topPadding)
    )
}

@Composable
private fun Action(@StringRes label: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(label),
        style = TextStyles.menu,
        color = RutodesuTheme.palette.text,
        textDecoration = TextDecoration.Underline,
        modifier = modifier.clickable(role = Role.Button, onClick = onClick)
    )
}

/** A string resource whose `<a href>` tags stay clickable. */
@Composable
private fun linkedText(@StringRes id: Int): AnnotatedString {
    val text = LocalResources.current.getText(id)
    val linkStyle = TextLinkStyles(SpanStyle(RutodesuTheme.palette.icon, textDecoration = TextDecoration.Underline))
    return buildAnnotatedString {
        append(text.toString())
        if (text is Spanned) {
            text.getSpans(0, text.length, URLSpan::class.java).forEach { span ->
                addLink(LinkAnnotation.Url(span.url, linkStyle), text.getSpanStart(span), text.getSpanEnd(span))
            }
        }
    }
}
