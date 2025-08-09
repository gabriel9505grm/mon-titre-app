        package com.example.monttitre

        import android.os.Bundle
        import androidx.activity.ComponentActivity
        import androidx.activity.compose.setContent
        import androidx.compose.animation.Crossfade
        import androidx.compose.foundation.layout.*
        import androidx.compose.foundation.shape.RoundedCornerShape
        import androidx.compose.material.*
        import androidx.compose.runtime.*
        import androidx.compose.ui.Alignment
        import androidx.compose.ui.Modifier
        import androidx.compose.ui.graphics.Color
        import androidx.compose.ui.unit.dp
        import androidx.compose.ui.unit.sp
        import androidx.compose.ui.text.font.FontWeight

        class MainActivity : ComponentActivity() {
            override fun onCreate(savedInstanceState: Bundle?) {
                super.onCreate(savedInstanceState)
                setContent { MonTitreApp() }
            }
        }

        @Composable
        fun MonTitreApp() {
            var lang by remember { mutableStateOf("pt") } // pt ou fr
            var screen by remember { mutableStateOf("home") } // home ou survey
            Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF5F7FB)) {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    TopAppBar(title = { Text("Mon Titre", fontWeight = FontWeight.Bold) }, backgroundColor = Color.White)
                    Spacer(Modifier.height(12.dp))
                    Crossfade(targetState = screen) { current ->
                        when (current) {
                            "home" -> HomeScreen(lang) { lang = it; screen = "survey" }
                            "survey" -> SurveyScreen(lang) { screen = "home" }
                        }
                    }
                }
            }
        }

        @Composable
        fun HomeScreen(lang: String, onStart: (String)->Unit) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text(if (lang=="pt") "Bem-vindo ao Mon Titre" else "Bienvenue sur Mon Titre", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))
                Row {
                    Button(onClick = { onStart("pt") }, colors = ButtonDefaults.buttonColors(backgroundColor = if(lang=="pt") Color(0xFF0055A4) else Color.White)) {
                        Text("Português", color = if(lang=="pt") Color.White else Color.Black)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = { onStart("fr") }, colors = ButtonDefaults.buttonColors(backgroundColor = if(lang=="fr") Color(0xFF0055A4) else Color.White)) {
                        Text("Français", color = if(lang=="fr") Color.White else Color.Black)
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text(if (lang=="pt") "Este app fornece uma estimativa informativa, não é um conselho jurídico." else "Cette application fournit une estimation informative, ce n'est pas un conseil juridique.")
            }
        }

        @Composable
        fun SurveyScreen(lang: String, onBack: ()->Unit) {
            val questionsPt = listOf("Você vive na França há mais de 5 anos?","Você tem contrato de trabalho?","Você tem filhos ou cônjuge na UE?","Você corre risco no país de origem?")
            val questionsFr = listOf("Vous vivez en France depuis plus de 5 ans?","Avez-vous un contrat de travail?","Avez-vous un conjoint/enfant dans l'UE?","Courrez-vous un risque dans votre pays d'origine?")
            val questions = if(lang=="pt") questionsPt else questionsFr
            val answers = remember { mutableStateMapOf<Int,Boolean>() }
            Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                for (i in questions.indices) {
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), elevation = 4.dp, shape = RoundedCornerShape(10.dp)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(questions[i], modifier = Modifier.weight(1f))
                            Button(onClick = { answers[i]=true }) { Text(if(lang=="pt") "Sim" else "Oui") }
                            Spacer(Modifier.width(8.dp))
                            OutlinedButton(onClick = { answers[i]=false }) { Text(if(lang=="pt") "Não" else "Non") }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                var result by remember { mutableStateOf<Int?>(null) }
                var reportPt by remember { mutableStateOf("") }
                var reportFr by remember { mutableStateOf("") }
                Button(onClick = {
                    val weights = listOf(30,25,30,40)
                    var score = 0; var max = 0
                    for (j in weights.indices) { max+=weights[j]; if (answers[j]==true) score+=weights[j] }
                    result = if (max==0) 0 else (score*100/max)
                    reportPt = when {
                        result!! >= 70 -> """Alta probabilidade:
1) Reúna documentos: contrato, comprovante de residência, certidões.
2) Agende atendimento na préfecture com dossiê completo.
3) Consulte service-public.fr e legifrance.gouv.fr"""
                        result!! >= 40 -> """Probabilidade média:
1) Fortaleça provas (trabalho, residência).
2) Participe de cursos de integração/idioma.
3) Procure ONG/advogado para revisão do dossiê."""
                        else -> """Baixa probabilidade:
1) Procure associações (Cimade, GISTI).
2) Avalie pedido humanitário.
3) Reúna documentos e melhore estabilidade antes de aplicar."""
                    reportFr = when {
                        result!! >= 70 -> """Haute probabilité:
1) Réunir les documents: contrat, justificatif de domicile, actes.
2) Prendre rendez-vous à la préfecture avec dossier complet.
3) Consulter service-public.fr et legifrance.gouv.fr"""
                        result!! >= 40 -> """Probabilité moyenne:
1) Renforcez les preuves (emploi, résidence).
2) Participez aux cours d'intégration/langue.
3) Consultez une ONG/avocat pour revoir le dossier."""
                        else -> """Faible probabilité:
1) Contactez des associations (Cimade, GISTI).
2) Envisagez une demande humanitaire.
3) Rassemblez des documents et stabilisez la situation avant de postuler."""
                }) { Text(if(lang=="pt") "Calcular probabilidade" else "Calculer la probabilité") }
                Spacer(Modifier.height(12.dp))
                result?.let {
                    Card(modifier = Modifier.fillMaxWidth().padding(6.dp), elevation = 6.dp) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(if(lang=="pt") "Estimativa de chance: $it%" else "Estimation de chance: $it%", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text(reportPt)
                            Spacer(Modifier.height(8.dp))
                            Text(reportFr)
                            Spacer(Modifier.height(8.dp))
                            Text(if(lang=="pt") "Links úteis: service-public.fr, legifrance.gouv.fr, interieur.gouv.fr" else "Liens utiles: service-public.fr, legifrance.gouv.fr, interieur.gouv.fr")
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = onBack) { Text(if(lang=="pt") "Voltar" else "Retour") }
            }
        }
