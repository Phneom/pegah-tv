package com.pegah.tv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pegah.tv.data.model.MediaItem
import com.pegah.tv.player.VideoPlayer
import com.pegah.tv.ui.theme.Brand
import com.pegah.tv.ui.theme.screenBackground

// ---------------- dados de exemplo (trocados pelas suas listas no próximo estágio) ----------------
private data class Poster(val title: String, val sub: String, val c1: Color, val c2: Color, val nota: String = "")
private data class Channel(val nome: String, val sigla: String, val cor: Color, val agora: String, val live: Boolean)
private data class Game(val home: String, val away: String, val camp: String, val hora: String, val live: Boolean, val placar: String = "")

private val pal = listOf(
    Color(0xFF6A3DBE) to Color(0xFFC9A6FF),
    Color(0xFF1E5C8A) to Color(0xFF8CC4DE),
    Color(0xFF8A3A6E) to Color(0xFFF0A6CF),
    Color(0xFF2A6E52) to Color(0xFF9BE8C7),
    Color(0xFFB4472E) to Color(0xFFF0B49B),
    Color(0xFF3A4EA0) to Color(0xFFA6B4F0),
)
private fun posters(vararg t: Pair<String, String>) =
    t.mapIndexed { i, (title, nota) -> Poster(title, "", pal[i % pal.size].first, pal[i % pal.size].second, nota) }

private object Sample {
    const val DEMO_STREAM = "https://devstreaming-cdn.apple.com/videos/streaming/examples/bipbop_4x3/bipbop_4x3_variant.m3u8"
    val lives = listOf(
        Poster("Litoral x Serrano", "Copa da Serra · 63'", pal[0].first, pal[0].second),
        Poster("Vale Azul x Porto Real", "Liga Costeira · 20'", pal[1].first, pal[1].second),
        Poster("Falcões x Trovão", "Quadra BR · Q3", pal[2].first, pal[2].second),
    )
    val filmes = posters("A Última Estrada" to "8,7", "Pedra Alta" to "7,9", "Noite Clara" to "8,2", "Cinzas" to "8,9")
    val series = posters("Maré Baixa" to "8,4", "Fronteira" to "8,0", "Abismo" to "9,0", "Litoral Sul" to "8,6")
    val animes = posters("Fenda Zero" to "9,1", "Lâmina Azul" to "8,7", "Horizonte" to "8,4", "Vento Norte" to "9,3")
    val continuar = listOf(
        Poster("Maré Baixa", "T2 E4 · O Farol", pal[1].first, pal[1].second),
        Poster("A Última Estrada", "Filme · faltam 48 min", pal[0].first, pal[0].second),
    )
    val canais = listOf(
        Channel("TV Litoral", "TL", Color(0xFF4E8FD0), "Jornal da Noite", false),
        Channel("Canal Gol", "CG", Brand.Green, "Litoral x Serrano", true),
        Channel("Arena Sports", "AS", Brand.Purple, "Falcões x Trovão", true),
        Channel("CineMax BR", "CX", Color(0xFFB4472E), "Filme: Pedra Alta", false),
        Channel("Séries+", "S+", Color(0xFF6A3DBE), "Maré Baixa T2 E3", false),
        Channel("Notícias 24h", "N24", Color(0xFF3A4EA0), "Plantão", false),
    )
    val jogos = listOf(
        Game("Litoral", "Serrano", "Copa da Serra", "", true, "2 x 1"),
        Game("Vale Azul", "Porto Real", "Liga Costeira", "20:30", false),
        Game("Aurora", "Pedra Branca", "Copa da Serra", "21:45", false),
        Game("Falcões", "Trovão", "Quadra BR", "", true, "58 x 61"),
    )
}

// ---------------- componentes reutilizáveis ----------------
@Composable
private fun GradientPoster(w: Int, h: Int, c1: Color, c2: Color, radius: Int = 14, content: @Composable BoxScope.() -> Unit = {}) {
    Box(
        Modifier.size(w.dp, h.dp)
            .clip(RoundedCornerShape(radius.dp))
            .background(Brush.linearGradient(listOf(c1, c2))),
        content = content,
    )
}

@Composable
private fun StarBadge(nota: String) {
    if (nota.isBlank()) return
    Row(
        Modifier.padding(8.dp).clip(RoundedCornerShape(8.dp))
            .background(Color(0xCC0B0918)).padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Star, null, tint = Brand.Yellow, modifier = Modifier.size(12.dp))
        Spacer(Modifier.width(4.dp))
        Text(nota, color = Brand.Yellow, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SectionTitle(t: String, action: String? = null, onAction: () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(t, style = MaterialTheme.typography.titleLarge, color = Brand.Text)
        if (action != null) Text(action, style = MaterialTheme.typography.labelSmall, color = Brand.Dim,
            modifier = Modifier.clickable { onAction() })
    }
}

@Composable
private fun PosterRow(items: List<Poster>, onClick: (Poster) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(top = 10.dp),
    ) {
        items(items) { p ->
            Column(Modifier.width(124.dp).clickable { onClick(p) }) {
                GradientPoster(124, 176, p.c1, p.c2) { StarBadge(p.nota) }
                Spacer(Modifier.height(7.dp))
                Text(p.title, style = MaterialTheme.typography.labelLarge, color = Brand.Text, maxLines = 1)
                if (p.sub.isNotBlank()) Text(p.sub, style = MaterialTheme.typography.labelSmall, color = Brand.Dim, maxLines = 1)
            }
        }
    }
}

// ---------------- telas ----------------
@Composable
private fun HomeScreen(onOpenCanais: () -> Unit, onOpenFontes: () -> Unit, onPlay: () -> Unit) {
    Column(Modifier.screenBackground().verticalScroll(rememberScrollState()).padding(bottom = 16.dp)) {
        // topo
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 22.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("pegah", style = MaterialTheme.typography.headlineLarge, color = Brand.Red)
            IconButton(onClick = onOpenFontes) { Icon(Icons.Filled.Settings, "Fontes", tint = Brand.Text) }
        }
        // ao vivo agora
        SectionTitle("Ao vivo agora", "ver tudo", onOpenCanais)
        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 10.dp)) {
            items(Sample.lives) { p ->
                Column(Modifier.width(230.dp).clickable { onPlay() }) {
                    Box {
                        GradientPoster(230, 130, p.c1, p.c2)
                        Box(Modifier.padding(8.dp).clip(RoundedCornerShape(7.dp)).background(Brand.Red).padding(horizontal = 8.dp, vertical = 3.dp)) {
                            Text("AO VIVO", color = Brand.OnRed, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(p.title, style = MaterialTheme.typography.labelLarge, color = Brand.Text, maxLines = 1)
                    Text(p.sub, style = MaterialTheme.typography.labelSmall, color = Brand.Dim, maxLines = 1)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        SectionTitle("Em alta nos Filmes"); PosterRow(Sample.filmes) { onPlay() }
        Spacer(Modifier.height(18.dp))
        SectionTitle("Em alta nas Séries"); PosterRow(Sample.series) { onPlay() }
        Spacer(Modifier.height(18.dp))
        SectionTitle("Em alta nos Animes"); PosterRow(Sample.animes) { onPlay() }
        Spacer(Modifier.height(20.dp))
        SectionTitle("Continuar assistindo")
        Column(Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
            Sample.continuar.forEach { p ->
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { onPlay() }, verticalAlignment = Alignment.CenterVertically) {
                    GradientPoster(120, 70, p.c1, p.c2, 12)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(p.title, style = MaterialTheme.typography.titleMedium, color = Brand.Text, maxLines = 1)
                        Text(p.sub, style = MaterialTheme.typography.labelSmall, color = Brand.Dim, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun BrowseScreen(title: String, hero: Poster, rows: List<Pair<String, List<Poster>>>, onPlay: () -> Unit) {
    Column(Modifier.screenBackground().verticalScroll(rememberScrollState()).padding(bottom = 16.dp)) {
        Text(title, style = MaterialTheme.typography.headlineLarge, color = Brand.Text,
            modifier = Modifier.padding(start = 20.dp, top = 22.dp, bottom = 12.dp))
        Box(Modifier.padding(horizontal = 20.dp).clickable { onPlay() }) {
            GradientPoster(350, 196, hero.c1, hero.c2, 20)
            Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                Text(hero.title, style = MaterialTheme.typography.headlineSmall, color = Brand.Text)
                Text(hero.sub, style = MaterialTheme.typography.labelSmall, color = Brand.Dim)
            }
        }
        rows.forEach { (t, items) ->
            Spacer(Modifier.height(20.dp)); SectionTitle(t); PosterRow(items) { onPlay() }
        }
    }
}

@Composable
private fun CanaisScreen(vm: PegahViewModel, onPlay: (String) -> Unit, onOpenFontes: () -> Unit) {
    val canais = vm.liveChannels
    LazyColumn(Modifier.screenBackground(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("TV ao vivo", style = MaterialTheme.typography.headlineLarge, color = Brand.Text, modifier = Modifier.padding(bottom = 6.dp)) }
        if (vm.loading) item { Text("Carregando sua lista…", color = Brand.Dim, style = MaterialTheme.typography.bodyMedium) }
        vm.error?.let { e -> item { Text(e, color = Brand.Red, style = MaterialTheme.typography.bodyMedium) } }
        if (!vm.loading && canais.isEmpty()) {
            item { EmptyHint(onOpenFontes) }
        }
        items(canais) { c ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Brand.Surface).clickable { onPlay(c.streamUrl) }.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val sig = c.title.take(2).uppercase()
                Box(Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(Brand.Surface2), contentAlignment = Alignment.Center) {
                    Text(sig, color = Brand.Text, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(c.title, style = MaterialTheme.typography.titleMedium, color = Brand.Text, maxLines = 1)
                    c.group?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = Brand.Dim, maxLines = 1) }
                }
                Icon(Icons.Filled.PlayArrow, "Assistir", tint = Brand.Red)
            }
        }
    }
}

@Composable
private fun VodScreen(title: String, list: List<MediaItem>, loading: Boolean, onPlay: (String) -> Unit, onOpenFontes: () -> Unit) {
    Column(Modifier.screenBackground()) {
        Text(title, style = MaterialTheme.typography.headlineLarge, color = Brand.Text,
            modifier = Modifier.padding(start = 20.dp, top = 22.dp, bottom = 10.dp))
        when {
            loading -> Text("Carregando…", color = Brand.Dim, modifier = Modifier.padding(20.dp))
            list.isEmpty() -> EmptyHint(onOpenFontes)
            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                gridItems(list) { m ->
                    val c = pal[(m.title.hashCode() and 0x7fffffff) % pal.size]
                    Column(Modifier.clickable { onPlay(m.streamUrl) }) {
                        Box(Modifier.fillMaxWidth().aspectRatio(0.66f).clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(listOf(c.first, c.second))))
                        Spacer(Modifier.height(6.dp))
                        Text(m.title, style = MaterialTheme.typography.labelSmall, color = Brand.Text, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHint(onOpenFontes: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Filled.LiveTv, null, tint = Brand.Dim, modifier = Modifier.size(40.dp))
        Spacer(Modifier.height(12.dp))
        Text("Nenhuma lista carregada", style = MaterialTheme.typography.titleMedium, color = Brand.Text)
        Text("Adicione sua lista M3U em Fontes.", style = MaterialTheme.typography.bodyMedium, color = Brand.Dim)
        Spacer(Modifier.height(14.dp))
        Button(onClick = onOpenFontes, colors = ButtonDefaults.buttonColors(containerColor = Brand.Red, contentColor = Brand.OnRed)) {
            Text("Abrir Fontes", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun FontesScreen(vm: PegahViewModel) {
    val scroll = rememberScrollState()
    Column(Modifier.screenBackground().verticalScroll(scroll).padding(20.dp)) {
        Text("Fontes e ajustes", style = MaterialTheme.typography.headlineLarge, color = Brand.Text)
        Spacer(Modifier.height(4.dp))
        Text("Use UMA das opções abaixo. O link precisa abrir como texto começando com #EXTM3U.",
            style = MaterialTheme.typography.bodyMedium, color = Brand.Dim)
        Spacer(Modifier.height(14.dp))

        SourceSection("1 · Lista M3U (um link só)", "Uma lista única com tudo (canais + filmes + séries).") {
            FieldBlock("Link M3U", "https://… .m3u ou .m3u8", vm.m3uUrl) { vm.m3uUrl = it }
        }
        Divider()
        SourceSection("2 · Links separados (estilo Saimo)", "Um link para os canais e outro para filmes/séries.") {
            FieldBlock("Canais (TV ao vivo)", "link dos canais", vm.canaisUrl) { vm.canaisUrl = it }
            FieldBlock("Filmes e séries", "link dos filmes/séries", vm.vodUrl) { vm.vodUrl = it }
        }
        Divider()
        SourceSection("3 · Conta Xtream", "Servidor + usuário + senha do provedor.") {
            FieldBlock("Servidor", "http://servidor:porta", vm.xtHost) { vm.xtHost = it }
            FieldBlock("Usuário", "seu usuário", vm.xtUser) { vm.xtUser = it }
            FieldBlock("Senha", "sua senha", vm.xtPass) { vm.xtPass = it }
        }
        Divider()
        SourceSection("Capas, notas e trailer", "Opcional — destrava sinopse, nota e trailer.") {
            FieldBlock("Chave TMDB", "themoviedb.org", vm.tmdbKey) { vm.tmdbKey = it }
            FieldBlock("Chave OMDb", "omdbapi.com", vm.omdbKey) { vm.omdbKey = it }
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { vm.saveAndLoad() }, enabled = !vm.loading,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Brand.Red, contentColor = Brand.OnRed),
        ) {
            Text(if (vm.loading) "Carregando…" else "Salvar e carregar", style = MaterialTheme.typography.labelLarge)
        }
        vm.error?.let { Text(it, color = Brand.Red, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 10.dp)) }
        if (vm.items.isNotEmpty()) Text(
            "Carregado: ${vm.liveChannels.size} canais, ${vm.movies.size} filmes, ${vm.series.size} séries.",
            color = Brand.Green, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 10.dp),
        )
        Text(
            "As listas e chaves ficam só neste aparelho. O app não traz canais/filmes embutidos.",
            style = MaterialTheme.typography.labelSmall, color = Brand.Dim, modifier = Modifier.padding(top = 14.dp),
        )
    }
}

@Composable
private fun SourceSection(title: String, desc: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = Brand.Red)
        Text(desc, style = MaterialTheme.typography.labelSmall, color = Brand.Dim)
        content()
    }
}

@Composable
private fun Divider() {
    HorizontalDivider(color = Brand.Line, modifier = Modifier.padding(vertical = 10.dp))
}

@Composable
private fun FieldBlock(title: String, desc: String, value: String, onChange: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = Brand.Text)
        Text(desc, style = MaterialTheme.typography.labelSmall, color = Brand.Dim)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = value, onValueChange = onChange,
            placeholder = { Text("colar aqui", color = Brand.Dim) },
            singleLine = true, modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Brand.Red, unfocusedBorderColor = Brand.Line,
                focusedTextColor = Brand.Text, unfocusedTextColor = Brand.Text,
            ),
        )
    }
}

@Composable
private fun PlayerOverlay(url: String, onClose: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        VideoPlayer(streamUrl = url, modifier = Modifier.fillMaxSize(), useController = true)
        IconButton(onClick = onClose, modifier = Modifier.align(Alignment.TopStart).padding(12.dp)) {
            Icon(Icons.Filled.Close, "Fechar", tint = Color.White)
        }
    }
}

// ---------------- navegação principal ----------------
private data class Tab(val id: String, val label: String, val icon: ImageVector)

@Composable
fun PegahApp() {
    val tabs = listOf(
        Tab("home", "Início", Icons.Filled.Home),
        Tab("tv", "TV", Icons.Filled.LiveTv),
        Tab("esportes", "Esportes", Icons.Filled.SportsSoccer),
        Tab("filmes", "Filmes", Icons.Filled.Movie),
        Tab("series", "Séries", Icons.Filled.Tv),
        Tab("animes", "Animes", Icons.Filled.Star),
    )
    val vm: PegahViewModel = viewModel()
    var tab by rememberSaveable { mutableStateOf("home") }
    var overlay by rememberSaveable { mutableStateOf<String?>(null) } // "fontes"
    var playing by rememberSaveable { mutableStateOf<String?>(null) }

    if (playing != null) {
        PlayerOverlay(playing!!) { playing = null }
        return
    }

    Scaffold(
        containerColor = Brand.Ink,
        bottomBar = {
            if (overlay == null) NavigationBar(containerColor = Brand.Surface) {
                tabs.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t.id,
                        onClick = { tab = t.id },
                        icon = { Icon(t.icon, t.label) },
                        label = { Text(t.label, style = MaterialTheme.typography.labelSmall) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Brand.Red, selectedTextColor = Brand.Red,
                            unselectedIconColor = Brand.Dim, unselectedTextColor = Brand.Dim,
                            indicatorColor = Brand.Surface2,
                        ),
                    )
                }
            }
        },
    ) { pad ->
        Box(Modifier.padding(pad)) {
            when (overlay) {
                "fontes" -> BackScaffold("Fontes", { overlay = null }) { FontesScreen(vm) }
                else -> when (tab) {
                    "home" -> HomeScreen(
                        onOpenCanais = { tab = "tv" },
                        onOpenFontes = { overlay = "fontes" },
                        onPlay = { playing = Sample.DEMO_STREAM },
                    )
                    "tv" -> CanaisScreen(vm, onPlay = { playing = it }, onOpenFontes = { overlay = "fontes" })
                    "esportes" -> EsportesScreen { playing = Sample.DEMO_STREAM }
                    "filmes" -> VodScreen("Filmes", vm.movies, vm.loading, onPlay = { playing = it }, onOpenFontes = { overlay = "fontes" })
                    "series" -> VodScreen("Séries", vm.series, vm.loading, onPlay = { playing = it }, onOpenFontes = { overlay = "fontes" })
                    "animes" -> VodScreen("Animes", vm.animes, vm.loading, onPlay = { playing = it }, onOpenFontes = { overlay = "fontes" })
                }
            }
        }
    }
}

@Composable
private fun EsportesScreen(onPlay: () -> Unit) {
    LazyColumn(Modifier.screenBackground(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Esportes", style = MaterialTheme.typography.headlineLarge, color = Brand.Text, modifier = Modifier.padding(bottom = 6.dp)) }
        items(Sample.jogos) { g ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Brand.Surface).clickable { onPlay() }.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (g.live) {
                            Box(Modifier.clip(RoundedCornerShape(6.dp)).background(Brand.Red).padding(horizontal = 6.dp, vertical = 2.dp)) {
                                Text("AO VIVO", color = Brand.OnRed, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(8.dp))
                        } else {
                            Text(g.hora, color = Brand.Red, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(g.camp, style = MaterialTheme.typography.labelSmall, color = Brand.Dim)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (g.placar.isBlank()) "${g.home}  x  ${g.away}" else "${g.home}  ${g.placar}  ${g.away}",
                        style = MaterialTheme.typography.titleMedium, color = Brand.Text,
                    )
                }
                Icon(Icons.Filled.PlayArrow, "Assistir", tint = Brand.Red)
            }
        }
    }
}

@Composable
private fun BackScaffold(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(Brand.Ink).padding(start = 8.dp, top = 8.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Voltar", tint = Brand.Text) }
        }
        Box(Modifier.weight(1f)) { content() }
    }
}
