package com.shangyi.lib_article.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.shangyi.lib_article.net.ArticleUtils
import com.shangyi.lib_article.ui.web.ArticleWebActivity

class ArticleActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val articleList by ArticleUtils.getArticleList(
                intent.getStringExtra("category") ?: "Word"
            ).collectAsStateWithLifecycle(
                initialValue = emptyList(),
                minActiveState = Lifecycle.State.CREATED
            )
            LazyColumn(verticalArrangement = Arrangement.spacedBy(15.dp)) {
                items(articleList) {
                    Row(modifier = Modifier
                        .padding(horizontal = 15.dp)
                        .fillMaxWidth()
                        .clickable {
                            ArticleWebActivity.start(context, it.article_link, it.title ?: "文章")
                        }) {
                        AsyncImage(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .width(108.dp)
                                .height(75.dp), model = it.cover, contentDescription = ""
                        )
                        Text(
                            modifier = Modifier
                                .padding(start = 15.dp)
                                .fillMaxWidth(),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            text = it.title ?: ""
                        )
                    }
                }
            }
        }
    }
}