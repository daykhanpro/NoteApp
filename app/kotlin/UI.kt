package com.oraz.noteapp

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NoteApp() {
    val ctx = LocalContext.current
    var notes by remember { mutableStateOf(Store.load(ctx)) }
    var editing by remember { mutableStateOf<Note?>(null) }

    fun persist(l: List<Note>) { notes = l; Store.save(ctx, l) }

    AnimatedContent(
        targetState = editing,
        transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(150)) },
        label = "screen"
    ) { n ->
        if (n == null) {
            ListScreen(
                notes = notes,
                onOpen = { editing = it },
                onNew = { editing = Note(System.currentTimeMillis(), "", "", (0 until NoteColorCount).random(), false, System.currentTimeMillis()) }
            )
        } else {
            Editor(
                note = n,
                isNew = notes.none { it.id == n.id },
                onSave = { s ->
                    val rest = notes.filter { it.id != s.id }
                    persist(if (s.title.isBlank() && s.body.isBlank()) rest else rest + s)
                    editing = null
                },
                onDelete = { persist(notes.filter { it.id != n.id }); editing = null }
            )
        }
    }
}

@Composable
fun ListScreen(notes: List<Note>, onOpen: (Note) -> Unit, onNew: () -> Unit) {
    val dark = isSystemInDarkTheme()
    val ink = MaterialTheme.colorScheme.onSurface
    var q by remember { mutableStateOf("") }
    val shown = remember(notes, q) {
        notes.filter { q.isBlank() || it.title.contains(q, true) || it.body.contains(q, true) }
            .sortedWith(compareByDescending<Note> { it.pinned }.thenByDescending { it.time })
    }

    Box(Modifier.fillMaxSize().background(bgBrush(dark))) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Column(Modifier.padding(horizontal = 24.dp, vertical = 18.dp)) {
                Text("Bellikler", fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = ink)
                Text("${notes.size} bellik", fontSize = 14.sp, color = ink.copy(alpha = .55f))
            }
            TextField(
                value = q,
                onValueChange = { q = it },
                singleLine = true,
                placeholder = { Text("🔍  Gözle...") },
                shape = RoundedCornerShape(22.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = if (dark) Color(0x22FFFFFF) else Color.White,
                    unfocusedContainerColor = if (dark) Color(0x22FFFFFF) else Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth()
                    .shadow(if (dark) 0.dp else 6.dp, RoundedCornerShape(22.dp), ambientColor = Violet, spotColor = Violet)
            )
            Spacer(Modifier.height(14.dp))
            if (shown.isEmpty()) {
                Column(Modifier.fillMaxSize().padding(bottom = 120.dp), Arrangement.Center, Alignment.CenterHorizontally) {
                    Text("📝", fontSize = 64.sp)
                    Spacer(Modifier.height(10.dp))
                    Text("Entek bellik ýok", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ink)
                    Text("+ düwmä basyp başla", fontSize = 14.sp, color = ink.copy(alpha = .55f), textAlign = TextAlign.Center)
                }
            } else {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 130.dp),
                    verticalItemSpacing = 12.dp,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(shown, key = { it.id }) { NoteCard(it, dark) { onOpen(it) } }
                }
            }
        }

        Box(
            Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(24.dp)
                .size(66.dp)
                .shadow(14.dp, CircleShape, ambientColor = Violet, spotColor = Violet)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Violet, Pink)))
                .clickable(onClick = onNew),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.size(26.dp)) {
                val s = 3.5.dp.toPx()
                drawLine(Color.White, Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), s, StrokeCap.Round)
                drawLine(Color.White, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), s, StrokeCap.Round)
            }
        }
    }
}

@Composable
fun NoteCard(n: Note, dark: Boolean, onClick: () -> Unit) {
    val ink = MaterialTheme.colorScheme.onSurface
    val shape = RoundedCornerShape(26.dp)
    val date = remember(n.time) { SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(n.time)) }
    Column(
        Modifier.fillMaxWidth()
            .shadow(if (dark) 0.dp else 5.dp, shape, ambientColor = Violet, spotColor = Violet)
            .clip(shape)
            .background(noteColor(n.color, dark))
            .clickable(onClick = onClick)
            .padding(18.dp)
    ) {
        if (n.pinned) Text("📌", fontSize = 14.sp)
        if (n.title.isNotBlank()) {
            Text(n.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(6.dp))
        }
        if (n.body.isNotBlank()) {
            Text(n.body, fontSize = 14.sp, lineHeight = 20.sp, color = ink.copy(alpha = .75f), maxLines = 7, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.height(12.dp))
        Text(date, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = ink.copy(alpha = .45f))
    }
}

@Composable
fun Field(value: String, onChange: (String) -> Unit, hint: String, style: TextStyle, modifier: Modifier = Modifier) {
    BasicTextField(
        value = value,
        onValueChange = onChange,
        textStyle = style,
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        modifier = modifier,
        decorationBox = { inner ->
            Box {
                if (value.isEmpty()) Text(hint, style = style.copy(color = style.color.copy(alpha = .35f)))
                inner()
            }
        }
    )
}

@Composable
fun RoundBtn(label: String, active: Boolean = true, onClick: () -> Unit) {
    Box(
        Modifier.size(46.dp).clip(CircleShape)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = .08f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(label, fontSize = 20.sp, modifier = Modifier.alpha(if (active) 1f else .35f)) }
}

@Composable
fun Editor(note: Note, isNew: Boolean, onSave: (Note) -> Unit, onDelete: () -> Unit) {
    val dark = isSystemInDarkTheme()
    val ink = MaterialTheme.colorScheme.onSurface
    var title by remember { mutableStateOf(note.title) }
    var body by remember { mutableStateOf(note.body) }
    var color by remember { mutableStateOf(note.color) }
    var pinned by remember { mutableStateOf(note.pinned) }
    val bg by animateColorAsState(noteColor(color, dark), tween(300), label = "bg")

    val save: () -> Unit = {
        val changed = title != note.title || body != note.body || color != note.color || pinned != note.pinned
        onSave(note.copy(title = title.trim(), body = body.trim(), color = color, pinned = pinned,
            time = if (changed) System.currentTimeMillis() else note.time))
    }
    BackHandler { save() }

    Column(Modifier.fillMaxSize().background(bg).statusBarsPadding().navigationBarsPadding().imePadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundBtn("←", onClick = save)
            Spacer(Modifier.weight(1f))
            RoundBtn("📌", active = pinned) { pinned = !pinned }
            if (!isNew) {
                Spacer(Modifier.size(10.dp))
                RoundBtn("🗑", onClick = onDelete)
            }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
            Field(title, { title = it }, "Sözbaşy",
                TextStyle(color = ink, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 36.sp),
                Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            Field(body, { body = it }, "Bellik ýaz...",
                TextStyle(color = ink.copy(alpha = .85f), fontSize = 17.sp, lineHeight = 26.sp),
                Modifier.fillMaxWidth().heightIn(min = 400.dp))
        }
        Row(
            Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            for (i in 0 until NoteColorCount) {
                Box(
                    Modifier.padding(horizontal = 6.dp).size(36.dp).clip(CircleShape)
                        .background(noteColor(i, dark))
                        .border(
                            if (i == color) 3.dp else 1.dp,
                            if (i == color) MaterialTheme.colorScheme.primary else ink.copy(alpha = .15f),
                            CircleShape
                        )
                        .clickable { color = i }
                )
            }
        }
    }
}
