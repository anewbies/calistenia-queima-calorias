package br.com.calisteniaqueimacalorias

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.calisteniaqueimacalorias.ui.theme.CalisteniaTheme

/**
 * Tela de justificativa de privacidade exibida pelo sistema Android / Health Connect
 * quando o usuário consulta por que o aplicativo solicita permissões de saúde.
 */
class PermissionsRationaleActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CalisteniaTheme {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Privacidade • Health Connect") }
                        )
                    }
                ) { padding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Como o Calistenia Queima Calorias usa o Health Connect",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "• Gravar exercícios (Calistenia): registra no Health Connect o horário de início, término e nome do treino concluído para que Google Fit e outros apps compatíveis exibam sua atividade.",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = "• Gravar calorias queimadas: salva a estimativa de calorias do treino concluído no Health Connect.",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = "• Ler peso corporal (opcional): usado apenas quando você escolhe importar seu peso mais recente para calibrar a estimativa de calorias (fórmula MET × peso × horas).",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }

                        Text(
                            text = "100% Offline e Privado",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Este aplicativo não possui permissão de internet, não exibe anúncios, não cria conta e nunca envia seus dados de saúde para nenhum servidor externo. Todas as informações ficam exclusivamente no seu aparelho e sob o seu controle no Health Connect.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = { finish() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Entendi")
                        }
                    }
                }
            }
        }
    }
}
