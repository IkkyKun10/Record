package org.riezki.record.main.presenter.ui.component.record

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.riezki.record.R
import org.riezki.record.core.domain.model.FileInfoDomain
import org.riezki.record.main.utils.FileUtils
import org.riezki.record.ui.theme.RecordTheme
import java.util.Locale

/**
 * @author riezky maisyar
 */

@Composable
fun FileManagerScreen(
    modifier: Modifier = Modifier,
    files: List<FileInfoDomain>,
    onItemFileClick: (FileInfoDomain) -> Unit
) {

    val totalFilesInDirectory = remember { FileUtils.getTotalFilesInDirectory(FileUtils.dirSentuhRecorder) }
    val totalSizeInDirectory = remember { FileUtils.getTotalSizeInDirectoryMb(FileUtils.dirSentuhRecorder) }

    Card(
        modifier = modifier
            .padding(top = 30.dp)
            .wrapContentWidth()
            .height(328.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White,
        ),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(18.dp)
                .padding(bottom = 14.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = "File Manager",
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 14.dp),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                fontSize = 32.sp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.folder_ic),
                    contentDescription = "folder icon",
                    modifier = Modifier
                        .size(30.dp)
                )
                Text(
                    text = "Smartboard",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .align(Alignment.Bottom)
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .wrapContentWidth(Alignment.End)
                ) {
                    Text(
                        text = "Total Size ${String.format(Locale.US,"%.2f", totalSizeInDirectory)} Mb",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 8.sp,
                        modifier = Modifier
                            .padding(end = 16.dp, top = 2.dp)
                            .align(Alignment.CenterVertically)
                    )
                    Text(
                        text = "$totalFilesInDirectory files",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 8.sp,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .align(Alignment.CenterVertically)
                    )
                }
                /*Text(
                    text = "...",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .weight(1f)
                        .wrapContentWidth(Alignment.End)
                )*/
            }

            /*Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 35.dp, top = 14.dp)
                    .heightIn(min = 30.dp, max = 250.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                files.forEach { file ->
                    ItemFileComponent(
                        fileInfoDomain = file,
                        onItemClick = { fileDomain ->
                            onItemFileClick(fileDomain)
                        }
                    )
                }
            }*/

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 35.dp, top = 14.dp)
                    .heightIn(min = 30.dp, max = 250.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                items(
                    files,
                    key = { it.name.toString() }
                ) { file ->
                    ItemFileComponent(
                        fileInfoDomain = file,
                        onItemClick = { fileDomain ->
                            onItemFileClick(fileDomain)
                        }
                    )
                }
            }
        }
    }
}

@Preview(device = "spec:width=1920dp,height=1080dp,dpi=160")
@Composable
private fun CardFilesPrevScreen() {
    RecordTheme {
        FileManagerScreen(
            files = listOf(
                FileInfoDomain("nama_test", "mp4", "200mb"),
                FileInfoDomain("nama_test", "mp4", "200mb"),
                FileInfoDomain("nama_test", "mp4", "200mb"),
            ),
            onItemFileClick = {}
        )
    }
}