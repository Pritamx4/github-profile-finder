package com.example.githubfinder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage

// ---------- GitHub-inspired dark palette ----------
object GhColors {
    val Background = Color(0xFF0D1117)
    val Surface = Color(0xFF161B22)
    val Border = Color(0xFF30363D)
    val TextPrimary = Color(0xFFC9D1D9)
    val TextSecondary = Color(0xFF8B949E)
    val AccentBlue = Color(0xFF58A6FF)
    val Green = Color(0xFF3FB950)
    val ButtonGreen = Color(0xFF238636)
    val Yellow = Color(0xFFE3B341)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(background = GhColors.Background)) {
                Surface(color = GhColors.Background) {
                    GitHubFinderScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GitHubFinderScreen(viewModel: GitHubViewModel = viewModel()) {
    val uiState = viewModel.uiState
    val uriHandler = LocalUriHandler.current

    Scaffold(
        containerColor = GhColors.Background,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Code,
                            contentDescription = null,
                            tint = GhColors.TextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Profile Finder",
                            color = GhColors.TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GhColors.Surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(GhColors.Background)
        ) {
            SearchBar(
                query = viewModel.query,
                onQueryChange = viewModel::onQueryChange,
                onSearch = viewModel::search
            )

            when (uiState) {
                is UiState.Idle -> IdleState()
                is UiState.Loading -> LoadingState()
                is UiState.Error -> ErrorState(uiState.message)
                is UiState.Success -> ProfileContent(
                    user = uiState.user,
                    repos = uiState.repos,
                    onOpenUrl = { uriHandler.openUri(it) }
                )
            }
        }
    }
}

@Composable
fun SearchBar(query: String, onQueryChange: (String) -> Unit, onSearch: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text("Search GitHub username", color = GhColors.TextSecondary) },
            singleLine = true,
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = null, tint = GhColors.TextSecondary)
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = GhColors.TextPrimary,
                unfocusedTextColor = GhColors.TextPrimary,
                focusedBorderColor = GhColors.AccentBlue,
                unfocusedBorderColor = GhColors.Border,
                focusedContainerColor = GhColors.Surface,
                unfocusedContainerColor = GhColors.Surface,
                cursorColor = GhColors.AccentBlue
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch() })
        )
        Spacer(modifier = Modifier.width(8.dp))
        Button(
            onClick = onSearch,
            colors = ButtonDefaults.buttonColors(containerColor = GhColors.ButtonGreen),
            shape = RoundedCornerShape(6.dp)
        ) {
            Text("Go")
        }
    }
}

@Composable
fun IdleState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Filled.Code,
            contentDescription = null,
            tint = GhColors.TextSecondary,
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Search any GitHub username to view their profile",
            color = GhColors.TextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
fun LoadingState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = GhColors.AccentBlue)
    }
}

@Composable
fun ErrorState(message: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Filled.ErrorOutline,
            contentDescription = null,
            tint = GhColors.Yellow,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(message, color = GhColors.TextPrimary, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
fun ProfileContent(user: GitHubUser, repos: List<GitHubRepo>, onOpenUrl: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { ProfileHeader(user, onOpenUrl) }
        item { StatsRow(user) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Repositories",
                    color = GhColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(GhColors.Surface)
                        .border(1.dp, GhColors.Border, CircleShape)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(user.publicRepos.toString(), color = GhColors.TextSecondary, fontSize = 12.sp)
                }
            }
        }

        if (repos.isEmpty()) {
            item {
                Text(
                    "No public repositories found.",
                    color = GhColors.TextSecondary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        } else {
            items(repos) { repo ->
                RepoCard(repo, onOpenUrl)
            }
        }
    }
}

@Composable
fun ProfileHeader(user: GitHubUser, onOpenUrl: (String) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = GhColors.Surface),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, GhColors.Border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                AsyncImage(
                    model = user.avatarUrl,
                    contentDescription = "Avatar",
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .border(1.dp, GhColors.Border, CircleShape)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        user.name ?: user.login,
                        color = GhColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Text(
                        "@${user.login}",
                        color = GhColors.TextSecondary,
                        fontSize = 15.sp
                    )
                    if (!user.bio.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(user.bio, color = GhColors.TextPrimary, fontSize = 14.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenUrl(user.htmlUrl) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.OpenInNew, contentDescription = null, tint = GhColors.AccentBlue, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("View on GitHub", color = GhColors.AccentBlue, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(10.dp))

            InfoLine(icon = Icons.Filled.Business, text = user.company)
            InfoLine(icon = Icons.Filled.Place, text = user.location)
            InfoLine(icon = Icons.Filled.Link, text = user.blog, isLink = true, onOpenUrl = onOpenUrl)

            Spacer(modifier = Modifier.height(6.dp))

            Row {
                Icon(Icons.Filled.Group, contentDescription = null, tint = GhColors.TextSecondary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "${user.followers} followers · ${user.following} following",
                    color = GhColors.TextSecondary,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun InfoLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String?,
    isLink: Boolean = false,
    onOpenUrl: ((String) -> Unit)? = null
) {
    if (text.isNullOrBlank()) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .then(
                if (isLink && onOpenUrl != null) {
                    val url = if (text.startsWith("http")) text else "https://$text"
                    Modifier.clickable { onOpenUrl(url) }
                } else Modifier
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = GhColors.TextSecondary, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text,
            color = if (isLink) GhColors.AccentBlue else GhColors.TextSecondary,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun StatsRow(user: GitHubUser) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatBox(label = "Repos", value = user.publicRepos, modifier = Modifier.weight(1f))
        StatBox(label = "Followers", value = user.followers, modifier = Modifier.weight(1f))
        StatBox(label = "Following", value = user.following, modifier = Modifier.weight(1f))
        StatBox(label = "Gists", value = user.publicGists, modifier = Modifier.weight(1f))
    }
}

@Composable
fun StatBox(label: String, value: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(GhColors.Surface, RoundedCornerShape(8.dp))
            .border(1.dp, GhColors.Border, RoundedCornerShape(8.dp))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value.toString(), color = GhColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(label, color = GhColors.TextSecondary, fontSize = 11.sp)
    }
}

@Composable
fun RepoCard(repo: GitHubRepo, onOpenUrl: (String) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = GhColors.Surface),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, GhColors.Border),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenUrl(repo.htmlUrl) }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                repo.name,
                color = GhColors.AccentBlue,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
            if (!repo.description.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    repo.description,
                    color = GhColors.TextSecondary,
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                repo.language?.let { lang ->
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(languageColor(lang))
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(lang, color = GhColors.TextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(14.dp))
                }
                Icon(Icons.Filled.Star, contentDescription = null, tint = GhColors.Yellow, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text(repo.stars.toString(), color = GhColors.TextSecondary, fontSize = 12.sp)
                Spacer(modifier = Modifier.width(14.dp))
                Icon(Icons.Filled.CallSplit, contentDescription = null, tint = GhColors.TextSecondary, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text(repo.forks.toString(), color = GhColors.TextSecondary, fontSize = 12.sp)
            }
        }
    }
}

fun languageColor(language: String): Color = when (language.lowercase()) {
    "kotlin" -> Color(0xFFA97BFF)
    "java" -> Color(0xFFB07219)
    "python" -> Color(0xFF3572A5)
    "javascript" -> Color(0xFFF1E05A)
    "typescript" -> Color(0xFF3178C6)
    "swift" -> Color(0xFFFFAC45)
    "c++" -> Color(0xFFF34B7D)
    "c" -> Color(0xFF555555)
    "c#" -> Color(0xFF178600)
    "go" -> Color(0xFF00ADD8)
    "rust" -> Color(0xFFDEA584)
    "html" -> Color(0xFFE34C26)
    "css" -> Color(0xFF563D7C)
    "ruby" -> Color(0xFF701516)
    "php" -> Color(0xFF4F5D95)
    "dart" -> Color(0xFF00B4AB)
    "shell" -> Color(0xFF89E051)
    else -> GhColors.TextSecondary
}
