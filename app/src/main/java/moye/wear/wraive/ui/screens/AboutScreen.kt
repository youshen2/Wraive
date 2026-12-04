package moye.wear.wraive.ui.screens

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.History
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.Dialog
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TitleCard
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import moye.wear.wraive.BuildConfig
import moye.wear.wraive.R
import moye.wear.wraive.ui.components.LocalItemTransformModifier
import moye.wear.wraive.ui.components.LocalSurfaceTransformation
import moye.wear.wraive.ui.components.WearActionButton
import moye.wear.wraive.ui.components.WearBackButton
import moye.wear.wraive.ui.components.WearListScreen
import moye.wear.wraive.ui.components.WearSectionHeader
import moye.wear.wraive.ui.tr

private const val SOURCE_URL = "https://github.com/youshen2/Wraive"

@Composable
fun AboutScreen() {
    var showLicense by rememberSaveable { mutableStateOf(false) }
    if (showLicense) CnWearOverlayLicenseDialog { showLicense = false }
    var showingSource by remember { mutableStateOf(false) }
    WearListScreen("关于软件") {
        item(key = "app-identity") { AppIdentity() }
        surfaceItem(key = "developer-section") { WearSectionHeader("开发者") }
        surfaceItem(key = "developer") { DeveloperPanel() }
        surfaceItem(key = "source-section") { WearSectionHeader("开源项目") }
        surfaceItem(key = "source") {
            WearActionButton(
                "开源地址",
                { showingSource = true },
                icon = Icons.Default.Code,
                secondary = SOURCE_URL.removePrefix("https://")
            )
        }
        surfaceItem(key = "credits-section") { WearSectionHeader("参考与致谢") }
        surfaceItem(key = "cnwearoverlay") {
            WearActionButton(
                "CN Wear Overlay 1.2.2 · Star_ZER0",
                { showLicense = true },
                icon = Icons.Default.Code,
                secondary = "Apache-2.0 WITH LLVM-exception"
            )
        }
        surfaceItem(key = "kelivo-credit") {
            AboutPanel("Kelivo", Icons.Default.Code) {
                Text(
                    tr("本应用参考了 Kelivo 项目，感谢其带来的启发。"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        surfaceItem(key = "changelog-section") { WearSectionHeader("版本记录") }
        surfaceItem(key = "changelog") {
            AboutPanel("更新内容", Icons.Default.History) {
                Text(
                    "v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
                stringArrayResource(R.array.changelog_entries).forEach { entry ->
                    ChangelogBulletItem(entry)
                }
            }
        }
        item(key = "footer") {
            Text(
                "Wraive · By MOYE",
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
    if (showingSource) SourceAddressDialog { showingSource = false }
}

@Composable
private fun SourceAddressDialog(onDismiss: () -> Unit) {
    val qrCode = remember {
        val size = 384
        val matrix = QRCodeWriter().encode(SOURCE_URL, BarcodeFormat.QR_CODE, size, size)
        val pixels = IntArray(size * size) { index ->
            if (matrix[index % size, index / size]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
        }
        Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888).asImageBitmap()
    }
    val qrSize = LocalConfiguration.current.screenWidthDp.dp * 0.5f
    Dialog(visible = true, onDismissRequest = onDismiss) {
        WearListScreen("开源地址", edgeButton = { WearBackButton(onDismiss) }) {
            item(key = "source-qr") {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(qrCode, contentDescription = tr("开源仓库二维码"), modifier = Modifier.size(qrSize))
                }
            }
            item(key = "source-url") {
                Text(
                    SOURCE_URL,
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            item(key = "source-hint") {
                Text(
                    tr("使用手机扫码访问"),
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AppIdentity() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painterResource(R.drawable.wraive_mark),
            contentDescription = null,
            modifier = Modifier.size(76.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            "v${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.secondary
        )
        Text(
            Build.MODEL,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp, start = 12.dp, end = 12.dp)
        )
    }
}

@Composable
private fun AboutPanel(title: String, icon: ImageVector, content: @Composable ColumnScope.() -> Unit) {
    TitleCard(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    tr(title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .then(LocalItemTransformModifier.current),
        transformation = LocalSurfaceTransformation.current,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            content()
        }
    }
}

@Composable
private fun DeveloperPanel() {
    TitleCard(
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painterResource(R.drawable.developer_moye),
                    contentDescription = tr("开发者头像"),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(40.dp).clip(CircleShape)
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "爅峫",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        tr("设计与开发"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .then(LocalItemTransformModifier.current),
        transformation = LocalSurfaceTransformation.current,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    )
}

@Composable
private fun ChangelogBulletItem(text: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text("• ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        Text(tr(text), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun CnWearOverlayLicenseDialog(onDismiss: () -> Unit) {
    val assets = LocalContext.current.assets
    val paragraphs = remember(assets) {
        assets.open("licenses/cnwearoverlay/LICENSE.txt").bufferedReader().use { it.readText() }
            .trim().split("\n\n").map { paragraph -> paragraph.lineSequence().joinToString(" ") { it.trim() } }
    }
    Dialog(visible = true, onDismissRequest = onDismiss) {
        WearListScreen("CN Wear Overlay", edgeButton = { WearBackButton(onDismiss) }) {
            paragraphs.forEach { paragraph ->
                item { Text(paragraph, style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}
