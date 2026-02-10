package com.example.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.android.feature.virtualcampus.VirtualCampusRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    repository: VirtualCampusRepository = remember { VirtualCampusRepository() }
) {
    var selectedCategory by remember { mutableStateOf("Technology") }
    var searchQuery by remember { mutableStateOf("") }
    var books by remember { mutableStateOf<List<VirtualCampusRepository.Book>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    val categories = listOf("Technology", "Education", "Business", "Professional")

    LaunchedEffect(selectedCategory) {
        isLoading = true
        books = repository.getLibraryBooks(selectedCategory)
        isLoading = false
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(bottom = 16.dp)
            ) {
                // Title
                Text(
                    "Digital Library",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    modifier = Modifier.padding(16.dp),
                    fontWeight = FontWeight.Bold
                )
                
                // Search
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by Title, Author, or ISBN...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                    trailingIcon = { Icon(Icons.Default.FilterList, contentDescription = null, tint = Color.White) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(Color.White, RoundedCornerShape(8.dp)),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            
            // Categories Tab
            ScrollableTabRow(
                selectedTabIndex = categories.indexOf(selectedCategory),
                edgePadding = 16.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[categories.indexOf(selectedCategory)]),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            ) {
                categories.forEachIndexed { index, category ->
                     Tab(
                         selected = selectedCategory == category,
                         onClick = { selectedCategory = category },
                         text = { Text(  
                             text = if(category == "Technology") "School of Tech" 
                                    else if (category == "Education") "School of Edu" 
                                    else if (category == "Business") "School of Biz"
                                    else "Professional",
                             fontWeight = if(selectedCategory == category) FontWeight.Bold else FontWeight.Normal
                         )}
                     )
                }
            }

            if (isLoading) {
                 Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                     CircularProgressIndicator()
                 }
            } else {
                 // Content
                 val filteredBooks = if (searchQuery.isEmpty()) books else books.filter { 
                     it.title.contains(searchQuery, ignoreCase = true) || it.author.contains(searchQuery, ignoreCase = true)
                 }
                 
                 LazyColumn(
                     modifier = Modifier.fillMaxSize(),
                     contentPadding = PaddingValues(16.dp),
                     verticalArrangement = Arrangement.spacedBy(16.dp)
                 ) {
                     // "Featured" Header for Category
                     item {
                         Text(
                             "Top Picks in $selectedCategory", 
                             style = MaterialTheme.typography.titleMedium, 
                             fontWeight = FontWeight.Bold,
                             color = Color.Gray
                         )
                     }
                     
                     items(filteredBooks) { book ->
                         BookCard(book)
                     }
                 }
            }
        }
    }
}

@Composable
fun BookCard(book: VirtualCampusRepository.Book) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().height(160.dp).clickable { }
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Cover Image Placeholder
            Box(
                modifier = Modifier
                    .width(110.dp)
                    .fillMaxHeight()
                    .background(Color(book.color))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Book, 
                    contentDescription = null, 
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(48.dp)
                )
            }
            
            // Details
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        book.title, 
                        style = MaterialTheme.typography.titleMedium, 
                        fontWeight = FontWeight.Bold, 
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(book.author, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Call No: ${book.callNumber}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
                
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    
                    // Status Badge
                    Surface(
                        color = if(book.status == "Available") Color(0xFFE8F5E9) else if (book.status == "Borrowed") Color(0xFFECEFF1) else Color(0xFFFFF3E0),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            book.status.uppercase(),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if(book.status == "Available") Color(0xFF2E7D32) else if (book.status == "Borrowed") Color(0xFF455A64) else Color(0xFFEF6C00)
                        )
                    }
                    
                    Icon(
                        if(book.status == "Reserved") Icons.Default.BookmarkBorder else Icons.Default.Star, // Star as favorite/action
                        contentDescription = "Action",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
