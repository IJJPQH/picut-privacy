package com.shangyi.lib_article.ui.web


import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.view.Window
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.shangyi.lib_article.R
import com.shangyi.lib_article.widget.ProgressWebview


class ArticleWebActivity : ComponentActivity() {

    companion object {
        private const val ARTICLE_URL = "article_url"
        private const val ARTICLE_TITLE = "article_title"
        private const val INNER_URL_OPEN_IN_BROWSER = "inner_url_open_in_browser"

        /**
         * @param url 文章链接
         * @param title 文章标题
         * @param innerUrlOpenInBrowser 文章内部链接是否用浏览器打开
         */
        @JvmStatic
        fun start(context: Context, url: String, title: String) {
            val starter = Intent(context, ArticleWebActivity::class.java)
            starter.putExtra(ARTICLE_URL, url)
            starter.putExtra(ARTICLE_TITLE, title)
            context.startActivity(starter)
        }
        @JvmStatic
        fun start(context: Context, url: String, title: String, innerUrlOpenInBrowser: Boolean) {
            val starter = Intent(context, ArticleWebActivity::class.java)
            starter.putExtra(ARTICLE_URL, url)
            starter.putExtra(ARTICLE_TITLE, title)
            starter.putExtra(INNER_URL_OPEN_IN_BROWSER, innerUrlOpenInBrowser)
            context.startActivity(starter)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            StatusBarColor(color = Color.White)
            val title = remember { intent?.getStringExtra(ARTICLE_TITLE) ?: "" }
            val url = remember { intent?.getStringExtra(ARTICLE_URL) ?: "" }
            val innerUrlOpenInBrowser = remember { intent.getBooleanExtra(INNER_URL_OPEN_IN_BROWSER, true) }
            WebPage(title, url, innerUrlOpenInBrowser) {
                finish()
            }
        }
    }
}

@Composable
private fun WebPage(title: String, url: String, innerUrlOpenInBrowser: Boolean = true, onBack: () -> Unit = {}) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Header(title, onBack)
        },
        content = { paddingValues ->
            Box(modifier = Modifier.fillMaxSize()) {
                AndroidView(
                    modifier = Modifier.padding(paddingValues),
                    factory = { context ->
                        ProgressWebview(context, innerUrlOpenInBrowser).apply {
                            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                        }
                    },
                    update = {
                        it.loadUrl(url)
                    })
            }
        }
    )
}

@Preview
@Composable
private fun HeaderPreview() {
    Header("标题")
}

@Composable
private fun Header(title: String, onBack: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(Color.White),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            modifier = Modifier
                .padding(start = 10.dp)
                .fillMaxHeight()
                .clickable { onBack() }
                .padding(horizontal = 14.dp), painter = painterResource(id = R.mipmap.base_fanhui), contentDescription = ""
        )
        Text(
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            text = title,
            fontSize = 16.sp,
            color = Color(0XFF333333),
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.width(38.dp))
    }
}

@Composable
private fun StatusBarColor(color: Color = Color.Transparent, darkIcon: Boolean = true, fitsSystemWindows: Boolean = true) {
    findWindow()?.apply {
        statusBarColor = color.toArgb()
        WindowCompat.setDecorFitsSystemWindows(this, fitsSystemWindows)
        WindowCompat.getInsetsController(this, LocalView.current).isAppearanceLightStatusBars = darkIcon
    }
}

@Composable
private fun findWindow(): Window? =
    (LocalView.current.parent as? DialogWindowProvider)?.window
        ?: LocalView.current.context.findWindow()

private tailrec fun Context.findWindow(): Window? =
    when (this) {
        is Activity -> window
        is ContextWrapper -> baseContext.findWindow()
        else -> null
    }
