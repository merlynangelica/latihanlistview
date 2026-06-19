package com.example.latihanlistview

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.latihanlistview.ui.theme.LatihanlistviewTheme

// Data class for Fruit
data class Fruit(
    val name: String,
    val origin: String,
    val taste: String,
    val description: String,
    val benefits: List<String>,
    val imageRes: Int
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LatihanlistviewTheme {
                FruitApp()
            }
        }
    }
}

@Composable
fun FruitApp() {
    // State to keep track of the selected fruit for navigation
    var selectedFruit by remember { mutableStateOf<Fruit?>(null) }

    if (selectedFruit == null) {
        FruitListScreen(onFruitClick = { selectedFruit = it })
    } else {
        FruitDetailScreen(fruit = selectedFruit!!, onBack = { selectedFruit = null })
        // Handle back button on Android
        BackHandler {
            selectedFruit = null
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FruitListScreen(onFruitClick: (Fruit) -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Buah-buahan", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF212121))
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            items(getFruitData()) { fruit ->
                FruitItem(fruit = fruit, onClick = { onFruitClick(fruit) })
                HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
            }
        }
    }
}

@Composable
fun FruitItem(fruit: Fruit, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Gunakan placeholder jika resource tidak ditemukan agar tidak error saat build
        val context = androidx.compose.ui.platform.LocalContext.current
        val imageResId = remember(fruit.name) {
            val resId = context.resources.getIdentifier(
                fruit.name.lowercase().replace(" ", ""), 
                "drawable", 
                context.packageName
            )
            if (resId != 0) resId else android.R.drawable.ic_menu_gallery
        }
        val imagePainter = painterResource(id = imageResId)
        
        Image(
            painter = imagePainter,
            contentDescription = fruit.name,
            modifier = Modifier.size(64.dp),
            contentScale = ContentScale.Fit
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = fruit.name,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = Color.DarkGray
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FruitDetailScreen(fruit: Fruit, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail: ${fruit.name}", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF212121))
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF5F5F5))
        ) {
            // Header Section with Green Background (matching image)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2E7D32))
                    .padding(vertical = 32.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.size(200.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White
                ) {
                    val context = androidx.compose.ui.platform.LocalContext.current
                    val imageResId = remember(fruit.name) {
                        val resId = context.resources.getIdentifier(
                            fruit.name.lowercase().replace(" ", ""),
                            "drawable", 
                            context.packageName
                        )
                        if (resId != 0) resId else android.R.drawable.ic_menu_gallery
                    }
                    val imagePainter = painterResource(id = imageResId)
                    Image(
                        painter = imagePainter,
                        contentDescription = fruit.name,
                        modifier = Modifier.padding(16.dp),
                        contentScale = ContentScale.Fit
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = fruit.name,
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(modifier = Modifier.padding(16.dp)) {
                // Info Section (Asal and Rasa)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoCard(label = "Asal", value = fruit.origin, icon = "🌍", modifier = Modifier.weight(1f))
                    InfoCard(label = "Rasa", value = fruit.taste, icon = "😋", modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Description
                SectionTitle(title = "Deskripsi", icon = "📖")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Text(
                        text = fruit.description,
                        modifier = Modifier.padding(16.dp),
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Health Benefits
                SectionTitle(title = "Manfaat Kesehatan", icon = "✅")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        fruit.benefits.forEach { benefit ->
                            Text(
                                text = "• $benefit",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoCard(label: String, value: String, icon: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = icon, fontSize = 12.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = label, fontSize = 12.sp, color = Color.Gray)
            }
            Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        }
    }
}

@Composable
fun SectionTitle(title: String, icon: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
        Text(text = icon, fontSize = 18.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
    }
}

// Data generator for the list
fun getFruitData(): List<Fruit> {
    return listOf(
        Fruit(
            "Apel", "Asia Tengah", "Manis-asam segar",
            "Apel adalah buah pomaceous dari pohon Malus domestica. Buah ini merupakan salah satu buah paling populer di dunia dengan ratusan varietas berbeda.",
            listOf("Menjaga kesehatan jantung", "Menurunkan risiko diabetes", "Membantu pencernaan", "Kaya antioksidan"),
            0
        ),
        Fruit(
            "Jeruk", "Asia Tenggara", "Manis dan asam",
            "Jeruk adalah buah dari berbagai spesies sitrus dalam keluarga Rutaceae. Sangat dikenal karena kandungan vitamin C-nya yang tinggi.",
            listOf("Meningkatkan sistem imun", "Kesehatan kulit", "Mencegah anemia", "Menurunkan tekanan darah"),
            0
        ),
        Fruit(
            "Pisang", "Asia Tenggara", "Manis",
            "Pisang adalah sebutan umum untuk tumbuhan terna raksasa berdaun besar memanjang dari suku Musaceae. Sumber kalium yang sangat baik.",
            listOf("Menambah energi", "Kesehatan jantung", "Melancarkan pencernaan", "Baik untuk otot"),
            0
        ),
        Fruit(
            "Mangga", "India", "Manis",
            "Mangga atau mempelam adalah nama sejenis buah, demikian pula nama pohonnya. Mangga termasuk ke dalam marga Mangifera.",
            listOf("Mendukung kesehatan mata", "Meningkatkan imunitas", "Kesehatan pencernaan", "Membantu kesehatan tulang"),
            0
        ),
        Fruit(
            "Anggur", "Timur Tengah", "Manis dan sedikit asam",
            "Anggur merupakan buah berupa perdu merambat yang termasuk ke dalam keluarga Vitaceae. Buah ini biasanya digunakan untuk membuat jus, jelly, atau dimakan langsung.",
            listOf("Menjaga kesehatan jantung", "Kaya antioksidan resveratrol", "Membantu kesehatan otak", "Anti-inflamasi"),
            0
        ),
        Fruit(
            "Stroberi", "Eropa", "Asam manis",
            "Stroberi atau arbei adalah buah yang banyak dibudidayakan di seluruh dunia karena aromama yang khas dan warnanya yang merah cerah.",
            listOf("Kaya vitamin C", "Menjaga kesehatan jantung", "Mengontrol gula darah", "Kesehatan kulit"),
            0
        ),
        Fruit(
            "Nanas", "Amerika Selatan", "Asam manis segar",
            "Nanas adalah tumbuhan tropis dengan buah yang dapat dimakan dan tumbuhan yang paling ekonomis dalam keluarga Bromeliaceae.",
            listOf("Membantu pencernaan (Bromelain)", "Meningkatkan imun", "Mempercepat penyembuhan luka", "Kesehatan tulang"),
            0
        ),
        Fruit(
            "Semangka", "Afrika Selatan", "Manis dan sangat berair",
            "Semangka adalah tanaman merambat yang berasal dari daerah setengah gurun di Afrika bagian selatan.",
            listOf("Hidrasi tubuh", "Kesehatan jantung", "Mencegah degenerasi makula", "Meredakan nyeri otot"),
            0
        ),
        Fruit(
            "Melon", "Lembah Indu", "Manis segar",
            "Melon merupakan nama buah sekaligus tanaman yang menghasilkannya, yang termasuk dalam suku labu-labuan atau Cucurbitaceae.",
            listOf("Kesehatan mata", "Kesehatan kulit", "Hidrasi", "Membantu tekanan darah"),
            0
        ),
        Fruit(
            "Pepaya", "Meksiko", "Manis lembut",
            "Pepaya adalah tumbuhan yang berasal dari Meksiko bagian selatan dan bagian utara dari Amerika Selatan.",
            listOf("Sangat baik untuk pencernaan", "Meningkatkan imun", "Kesehatan jantung", "Anti-inflamasi"),
            0
        ),
        Fruit(
            "Durian", "Asia Tenggara", "Manis dan creamy",
            "Durian adalah nama tumbuhan tropis yang berasal dari wilayah Asia Tenggara, sekaligus nama buahnya yang bisa dimakan. Dijuluki sebagai 'King of Fruit'.",
            listOf("Menambah energi", "Membantu tidur lebih nyenyak", "Kesehatan tulang", "Mengatur gula darah"),
            0
        ),
        Fruit(
            "Rambutan", "Asia Tenggara", "Manis",
            "Rambutan adalah tanaman tropis yang tergolong ke dalam suku lerak-lerakan atau Sapindaceae, berasal dari daerah kepulauan di Asia Tenggara.",
            listOf("Meningkatkan energi", "Kesehatan kulit dan rambut", "Membantu pencernaan", "Meningkatkan imun"),
            0
        ),
        Fruit(
            "Leci", "Tiongkok", "Manis segar",
            "Leci adalah buah dari pohon tropis yang berasal dari provinsi Guangdong dan Fujian di Tiongkok.",
            listOf("Kaya vitamin C", "Kesehatan jantung", "Meningkatkan metabolisme", "Kesehatan kulit"),
            0
        ),
        Fruit(
            "Salak", "Indonesia", "Manis dan sepat",
            "Salak adalah sejenis palma dengan buah yang biasa dimakan. Ia dikenal juga sebagai snake fruit karena kulitnya yang mirip sisik ular.",
            listOf("Kesehatan mata", "Membantu pencernaan", "Menjaga stamina", "Baik untuk jantung"),
            0
        ),
        Fruit(
            "Jambu Biji", "Amerika Tengah", "Manis segar",
            "Jambu biji adalah tanaman tropis yang berasal dari Brasil, disebarkan ke Indonesia melalui Thailand.",
            listOf("Meningkatkan sistem imun", "Kesehatan pencernaan", "Kesehatan jantung", "Menurunkan gula darah"),
            0
        ),
        Fruit(
            "Kiwi", "Tiongkok", "Asam manis",
            "Kiwi adalah nama yang diberikan kepada buah beri yang dapat dimakan dari beberapa jenis tanaman merambat berkayu dalam genus Actinidia.",
            listOf("Sangat tinggi vitamin C", "Membantu tidur", "Kesehatan pencernaan", "Mendukung fungsi imun"),
            0
        ),
        Fruit(
            "Buah Naga", "Amerika Tengah", "Manis ringan",
            "Buah naga adalah buah dari beberapa jenis kaktus dari marga Hylocereus and Selenicereus.",
            listOf("Kaya serat", "Kesehatan pencernaan", "Meningkatkan zat besi", "Sumber antioksidan"),
            0
        ),
        Fruit(
            "Alpukat", "Meksiko", "Gurih and creamy",
            "Alpukat adalah tumbuhan penghasil buah meja dengan nama sama. Berasal dari Meksiko and Amerika Tengah.",
            listOf("Lemak sehat untuk jantung", "Membantu penyerapan nutrisi", "Kesehatan mata", "Mencegah osteoporosis"),
            0
        ),
        Fruit(
            "Sirsak", "Amerika Tengah", "Asam manis segar",
            "Sirsak adalah tumbuhan berguna yang berasal dari Karibia, Amerika Tengah and Amerika Selatan.",
            listOf("Anti-kanker", "Meningkatkan imun", "Melawan bakteri", "Meredakan peradangan"),
            0
        ),
        Fruit(
            "Markisa", "Brasil", "Asam manis eksotis",
            "Markisa tergolong ke dalam tanaman genus Passiflora, berasal dari daerah tropis and subtropis di Amerika.",
            listOf("Kaya antioksidan", "Sumber serat yang baik", "Membantu relaksasi", "Kesehatan mata"),
            0
        )
    )
}