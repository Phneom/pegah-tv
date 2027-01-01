# PegaH TV — app Android (celular + Android TV)

Player de mídia que lê **as SUAS listas** (M3U / Xtream) e **addons Stremio**.
O app **não traz** canais, filmes ou séries embutidos — as fontes são sempre suas.
Metadados (capa, sinopse, nota, trailer) vêm de APIs gratuitas (TMDB/OMDb) com
chave no seu nome, guardada no aparelho.

## O que já está nesta base (estágio 1 — fundação)

- Projeto Android (Kotlin + Jetpack Compose + **Compose for TV**), roda em celular e Android TV.
- **Player nativo** Media3/ExoPlayer (HLS `.m3u8`, TS, DASH) — `player/VideoPlayer.kt`.
- **Trailer (modelo 2)**: WebView do YouTube carregada só na tela de trailer e destruída ao sair — `player/TrailerPlayer.kt`. Fica fora do player dividido.
- **Leitura de listas**: `data/playlist/M3uParser.kt` (M3U/M3U8) e `data/playlist/XtreamApi.kt` (Xtream Codes).
- **Metadados**: `data/meta/Metadata.kt` (TMDB: sinopse/capa/nota/trailer; OMDb: IMDb + Rotten).
- **Modelos** de dados em `data/model/Models.kt`.
- **Armazenamento local** das listas e chaves em `data/store/SettingsStore.kt` (DataStore).
- Tema escuro (roxo/azul/preto + vermelho) em `ui/theme/Theme.kt`.

## Como abrir e compilar (no SEU computador)

1. Instale o **Android Studio** (Hedgehog ou mais novo).
2. `File → Open` e aponte para esta pasta `pegah-tv`.
3. O Studio baixa as dependências e gera o `gradle-wrapper.jar` (aceite se ele perguntar)
   e os ícones que faltam. Se pedir, rode `Build → Generate App Bundles or APKs → APK`.
4. Para instalar no celular/TV: ative **Fontes desconhecidas** e abra o `.apk`,
   ou instale direto pelo Studio com o aparelho em modo desenvolvedor.

> Obs.: este projeto foi escrito fora do Android Studio, então pode precisar de
> pequenos ajustes de versão na primeira abertura (o Studio aponta e corrige).

## Próximos estágios (na ordem sugerida)

2. **Telas** portadas do protótipo de design: Início, Esportes (filtros + player dividido),
   Canais ao vivo (EPG), Filmes/Séries/Animes (filtro gênero/estúdio), Busca em tempo real,
   Ver tudo (ano/Oscar/ator-diretor), Ficha, Player dividido + 2 toques = tela cheia.
3. **Navegação** e detecção celular × TV (menu inferior × menu lateral, foco por controle).
4. **EPG/XMLTV** (guia de programação dos canais).
5. **Addons Stremio** (ler `manifest.json` e catálogos).
6. **Player de canal** com zapear (↑/↓) e mini-guia.
7. Empacotar, testar em aparelho e gerar o APK final (celular + Android TV).

## Limites honestos

- Só lê formatos **abertos** (M3U, Xtream, Stremio). Não abre o formato cifrado/proprietário
  de outros apps (ex.: o "padrão Saimo"). Se suas listas estiverem nesse formato, peça ao
  provedor o link **M3U ou Xtream** equivalente.
- DRM: HLS/TS simples e ClearKey são viáveis com Media3; Widevine depende da fonte.
