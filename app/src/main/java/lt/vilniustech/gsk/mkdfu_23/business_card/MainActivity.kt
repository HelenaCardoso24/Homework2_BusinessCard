package lt.vilniustech.gsk.mkdfu_23.business_card

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.core.os.LocaleListCompat
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import lt.vilniustech.gsk.mkdfu_23.business_card.R
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = Repo(applicationContext)
        setContent { MaterialTheme { Surface(Modifier.fillMaxSize()) { App(repo) } } }
    }
}

private fun toggleLanguage() {
    val cur = AppCompatDelegate.getApplicationLocales()[0]?.language ?: Locale.getDefault().language
    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(if (cur == "pt") "en" else "pt"))
}

@Composable
fun App(repo: Repo) {
    var contact by rememberSaveable { mutableStateOf(false) }
    if (contact) ContactForm { contact = false } else Home(repo) { contact = true }
}

@Composable
fun Home(repo: Repo, openContact: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val entries by repo.entries.collectAsState(emptyList())
    var showMore by rememberSaveable { mutableStateOf(false) }
    var photoVersion by rememberSaveable { mutableIntStateOf(0) }
    val photo = File(ctx.filesDir, "photo.jpg")
    val tmp = File(ctx.filesDir, "photo_tmp.jpg")
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) { tmp.copyTo(photo, overwrite = true); photoVersion++ }
    }

    val card = @Composable {
        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            val m = Modifier.size(160.dp).clip(CircleShape)
            if (photo.exists()) {
                AsyncImage(
                    ImageRequest.Builder(ctx).data(photo).memoryCacheKey("photo$photoVersion")
                        .diskCachePolicy(CachePolicy.DISABLED).build(),
                    null, m, contentScale = ContentScale.Crop)
            } else Icon(Icons.Default.AccountCircle, null, m)
            TextButton(onClick = {
                val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", tmp)
                try { camera.launch(uri) } catch (_: ActivityNotFoundException) {
                    Toast.makeText(ctx, "No camera app", Toast.LENGTH_SHORT).show() }
            }) { Icon(Icons.Default.PhotoCamera, null); Spacer(Modifier.width(8.dp)); Text(stringResource(
                R.string.change_photo)) }
            Text(stringResource(R.string.my_name), style = MaterialTheme.typography.headlineMedium)
            Text(stringResource(R.string.my_title), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Email, null); Spacer(Modifier.width(8.dp)); Text(stringResource(
                R.string.my_email)) }
            Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Phone, null); Spacer(Modifier.width(8.dp)); Text(stringResource(
                R.string.my_phone)) }
            Spacer(Modifier.height(12.dp))
            Button(onClick = { showMore = !showMore }) { Text(stringResource(if (showMore) R.string.hide_more else R.string.show_more)) }
            OutlinedButton(onClick = openContact) { Text(stringResource(R.string.contact_me)) }
            TextButton(onClick = ::toggleLanguage) { Icon(Icons.Default.Language, null); Spacer(Modifier.width(8.dp)); Text(stringResource(
                R.string.language)) }
        }
    }
    val details = @Composable {
        Details(entries, onAdd = { scope.launch { repo.add(it) } }, onDelete = { scope.launch { repo.delete(it) } })
    }

    // Responsive: side-by-side on wide screens (tablet / landscape), stacked on narrow ones.
    BoxWithConstraints(Modifier.fillMaxSize().systemBarsPadding()) {
        if (maxWidth >= 600.dp) {
            Row(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).verticalScroll(rememberScrollState())) { card() }
                if (showMore) Box(Modifier.weight(1.4f).verticalScroll(rememberScrollState())) { details() }
            }
        } else {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) { card(); if (showMore) details() }
        }
    }
}

@Composable
fun Details(entries: List<Entry>, onAdd: (Entry) -> Unit, onDelete: (Long) -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var dialog by rememberSaveable { mutableStateOf(false) }
    val kind = if (tab == 0) Kind.CV else Kind.PORTFOLIO
    Column(Modifier.padding(horizontal = 16.dp)) {
        TabRow(tab) {
            Tab(tab == 0, { tab = 0 }, text = { Text(stringResource(R.string.cv)) })
            Tab(tab == 1, { tab = 1 }, text = { Text(stringResource(R.string.portfolio)) })
        }
        entries.filter { it.kind == kind }.forEach { e ->
            Card(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                if (kind == Kind.PORTFOLIO) NetImage(e.imageUrl, Modifier.fillMaxWidth().height(180.dp))
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(e.title, style = MaterialTheme.typography.titleMedium)
                        Text(e.description)
                    }
                    IconButton({ onDelete(e.id) }) { Icon(Icons.Default.Delete, stringResource(R.string.delete)) }
                }
            }
        }
        Button({ dialog = true }, Modifier.padding(vertical = 8.dp)) { Icon(Icons.Default.Add, null); Text(stringResource(
            R.string.add_entry)) }
    }
    if (dialog) {
        var t by remember { mutableStateOf("") }; var d by remember { mutableStateOf("") }; var u by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { dialog = false },
            title = { Text(stringResource(R.string.add_entry)) },
            text = {
                Column {
                    OutlinedTextField(t, { t = it }, label = { Text(stringResource(R.string.title)) }, singleLine = true)
                    OutlinedTextField(d, { d = it }, label = { Text(stringResource(R.string.description)) })
                    if (kind == Kind.PORTFOLIO) OutlinedTextField(u, { u = it }, label = { Text(stringResource(
                        R.string.image_url)) }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton({
                    if (t.isNotBlank()) { onAdd(
                        Entry(
                            System.currentTimeMillis(),
                            kind,
                            t.trim(),
                            d.trim(),
                            u.trim()
                        )
                    ); dialog = false }
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton({ dialog = false }) { Text(stringResource(R.string.cancel)) } })
    }
}

/** Coil image with custom loading/error placeholders and a retry button. */
@Composable
fun NetImage(url: String, modifier: Modifier) {
    var retry by remember { mutableIntStateOf(0) }
    val req = ImageRequest.Builder(LocalContext.current).data(url.ifBlank { null })
        .setParameter("retry", retry).crossfade(true).build() // changing the parameter forces a reload
    SubcomposeAsyncImage(
        model = req, contentDescription = null, modifier = modifier, contentScale = ContentScale.Crop,
        loading = { Image(painterResource(R.drawable.ph_loading), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) },
        error = {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Image(painterResource(R.drawable.ph_error), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                FilledTonalButton({ retry++ }) { Icon(Icons.Default.Refresh, null); Spacer(Modifier.width(6.dp)); Text(stringResource(
                    R.string.retry)) }
            }
        })
}

@Composable
fun ContactForm(onBack: () -> Unit) {
    val ctx = LocalContext.current
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var question by rememberSaveable { mutableStateOf("") }
    val myEmail = stringResource(R.string.my_email)
    val subject = stringResource(R.string.mail_subject)
    Column(
        Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp)
            .widthIn(max = 600.dp).wrapContentWidth(Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource(R.string.contact_me), style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text(stringResource(
            R.string.your_name)) }, singleLine = true)
        OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text(stringResource(
            R.string.your_email)) }, singleLine = true)
        OutlinedTextField(question, { question = it }, Modifier.fillMaxWidth(), label = { Text(stringResource(
            R.string.your_question)) }, minLines = 3)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onBack) { Text(stringResource(R.string.back)) }
            Button({
                if (name.isBlank() || email.isBlank() || question.isBlank()) {
                    Toast.makeText(ctx, R.string.fill_all, Toast.LENGTH_SHORT).show(); return@Button
                }
                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
                    putExtra(Intent.EXTRA_EMAIL, arrayOf(myEmail))
                    putExtra(Intent.EXTRA_SUBJECT, subject)
                    putExtra(Intent.EXTRA_TEXT, "$question\n\n— $name <$email>")
                }
                try { ctx.startActivity(intent) } catch (_: ActivityNotFoundException) {
                    Toast.makeText(ctx, R.string.no_mail_app, Toast.LENGTH_SHORT).show() }
            }) { Icon(Icons.AutoMirrored.Filled.Send, null); Spacer(Modifier.width(6.dp)); Text(stringResource(
                R.string.send)) }
        }
    }
}
