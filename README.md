# Calistenia Queima Calorias

Aplicativo Android nativo em **Kotlin + Jetpack Compose** para treino de calistenia (peso do corpo, sem equipamentos) focado em queima de calorias.

- **100% em português do Brasil (pt-BR)**
- **100% offline**: sem permissão de internet, sem conta, sem login, sem servidor e sem anúncios
- **Integração com Health Connect (Google Fit)**: sincronização local no aparelho de sessões de calistenia, calorias estimadas e importação opcional do peso corporal
- **Persistência local**: Room (favoritos, treinos livres e histórico) + DataStore (peso corporal, tema claro/escuro, som, vibração e sincronização)

---

## Funcionalidades implementadas

### 1. Biblioteca de exercícios (45 exercícios)
Cobre as 7 categorias da calistenia:
- **Aquecimento** (6): Polichinelo Leve, Corrida no Lugar, Círculos de Braço, Agachamento Sem Peso, Marcha com Joelho Alto, Rotação de Tronco em Pé.
- **Cardio HIIT** (8): Burpee Clássico, Burpee Sem Salto, Mountain Climber, Jumping Jack, High Knees, Skater, Agachamento com Salto, Sprawl.
- **Pernas e glúteos** (7): Agachamento Livre, Afundo Alternado, Ponte de Glúteo, Elevação de Panturrilha, Agachamento Sumô, Agachamento Búlgaro, Avanço Reverso.
- **Empurrar** (7): Flexão de Braço Tradicional, Flexão Inclinada, Flexão com Joelhos Apoiados, Flexão Diamante, Mergulho na Cadeira, Pike Push-Up, Flexão Arqueiro.
- **Puxar** (5): Barra Fixa Pronada, Barra Fixa Supinada (Chin-Up), Remada Australiana, Superman, Remada com Toalha na Porta.
- **Core** (7): Prancha Isométrica, Prancha Lateral, Abdominal Crunch, Elevação de Pernas, Russian Twist, Dead Bug, Abdominal Bicicleta.
- **Mobilidade e alongamento** (5): Gato-Vaca (Cat-Cow), Alongamento de Posterior de Coxa, Abertura de Quadril, Rotação de Tronco Deitado, Postura da Criança.

Cada exercício inclui: categoria, nível (Iniciante/Intermediário/Avançado), impacto (Sem impacto/Com impacto), músculos trabalhados, **queima estimada em kcal/min**, **técnica em 3 passos curtos**, busca por nome/músculo, filtros combináveis e botão de favoritos.

### 2. Demonstração animada em loop de 3 segundos
- Animação vetorial biomecânica desenhada em Jetpack Compose `Canvas` (zero dependência de vídeos externos), em loop contínuo de 3 segundos mostrando postura inicial e final do movimento.
- Roda automaticamente na tela do exercício e no player guiado, com botão de **pausar/retomar** e aviso explícito de que se trata de uma demonstração animada ilustrativa.

### 3. Circuitos prontos (7 circuitos) e Player Guiado
1. **Queima Express Sem Impacto** (Iniciante • Sem impacto)
2. **Circuito Corpo Todo** (Iniciante)
3. **HIIT Queima Gordura** (Intermediário)
4. **Pernas e Glúteos** (Intermediário • Sem impacto)
5. **Core de Aço** (Intermediário • Sem impacto)
6. **Empurrar e Puxar** (Intermediário • Sem impacto)
7. **Desafio Avançado** (Avançado — com burpees e barra fixa)

O **Player Guiado** conta com:
- Contagem regressiva inicial (`Prepare-se!`)
- Fases de **Exercício** e **Descanso** com cronômetro gigante (legível à distância) e tela mantida acesa
- Apito sonoro (`ToneGenerator`) e vibração tátil na contagem 3-2-1 e na troca de fase
- Demonstração animada de 3s do exercício atual e visualização constante do próximo exercício
- Botões grandes de **Voltar etapa**, **Pausar/Retomar** e **Pular etapa**
- Tela final com resumo (tempo total, kcal estimadas, exercícios concluídos) salvo automaticamente no histórico e sincronizado com o Health Connect (quando ativado)

### 4. Treino Livre, Peso Corporal, Histórico e Health Connect / Google Fit
- **Treino Livre**: escolha exercícios da biblioteca, defina séries, tempo de trabalho e descanso por exercício, salve com nome e execute no mesmo player guiado.
- **Peso corporal**: calcula `kcal = MET × peso(kg) × horas`. Sem peso informado, utiliza explicitamente **80 kg** como referência e exibe aviso na tela.
- **Histórico**: registra data, circuito, duração e kcal; exibe kcal do dia, dos últimos 7 dias, total de treinos, sequência de dias seguidos (**streak**) e status/botão de sincronização com o Health Connect.
- **Health Connect / Google Fit**:
  - Grava automaticamente `ExerciseSessionRecord` (tipo *Calistenia*) e `TotalCaloriesBurnedRecord` ao concluir o treino.
  - Permite importar o último peso corporal registrado no Health Connect com 1 toque em **Configurações**.
  - Funciona localmente no dispositivo (sem permissão de internet). Para visualizar no **Google Fit**, basta ativar *"Sincronizar o Fit com o Health Connect"* nas configurações do Google Fit.
- **Tema Claro / Escuro / Sistema**, layout responsivo, ícones Material 3 e avisos claros de saúde e segurança.

---

## Arquitetura do Projeto (MVVM)

```text
app/src/main/java/br/com/calisteniaqueimacalorias/
├── CalisteniaApp.kt                  # Inicialização local (Room, DataStore, FeedbackManager, HealthConnectManager)
├── MainActivity.kt                   # Activity principal com Compose e tema claro/escuro
├── PermissionsRationaleActivity.kt   # Tela de justificativa de privacidade exigida pelo Health Connect
├── domain/
│   ├── CalorieCalculator.kt          # Fórmula MET × peso × horas, referência 80 kg e streak
│   └── model/                        # Exercise, WorkoutCircuit, WorkoutSession, UserSettings
├── data/
│   ├── catalog/                      # ExerciseCatalog (45 exercícios) e CircuitCatalog (7 circuitos)
│   ├── health/                       # HealthConnectManager (sessões de calistenia, kcal e leitura de peso)
│   ├── local/                        # AppDatabase (Room v2 + MIGRATION_1_2), DAOs, Entities e DataStore
│   └── repository/                   # CalisteniaRepository
├── util/
│   └── WorkoutFeedbackManager.kt     # Apito sonoro e vibração nas trocas de fase
└── ui/
    ├── theme/                        # Color, Type e Theme (claro/escuro)
    ├── components/                   # ExerciseAnimationCanvas (loop 3s) e banners/badges
    ├── viewmodel/                    # MainViewModel e WorkoutPlayerViewModel
    ├── screens/                      # Home, CircuitDetail, Library, ExerciseDetail, Custom, Player, History, Settings
    └── navigation/                   # AppNavigation (BottomBar + NavHost)
```

---

## Como compilar e gerar os APKs

### Pré-requisitos
- **JDK 17 ou 21**
- **Android SDK** com `compileSdk = 35` (configure `sdk.dir` no `local.properties` ou `ANDROID_HOME`)

### Comandos de build

```bash
# Executar testes unitários
./gradlew testDebugUnitTest

# Gerar APK Debug (pronto para testes)
./gradlew assembleDebug

# Gerar APK Release (otimizado com R8/ProGuard)
./gradlew assembleRelease
```

### Onde ficam os APKs gerados
- **Debug**: `app/build/outputs/apk/debug/app-debug.apk`
- **Release**: `app/build/outputs/apk/release/app-release.apk`

> **Assinatura para publicação na Google Play Store**: por padrão, caso `keystore.properties` não exista na raiz do projeto, o `assembleRelease` usa a assinatura local de teste para permitir instalação direta no celular. Para assinar com sua chave de produção, crie um arquivo `keystore.properties` na raiz (não versione no Git):
> ```properties
> storeFile=/caminho/para/sua-chave.jks
> storePassword=SUA_SENHA_STORE
> keyAlias=SEU_ALIAS
> keyPassword=SUA_SENHA_KEY
> ```

---

## Como instalar o APK e ativar o Health Connect / Google Fit

1. Transfira o arquivo `app-release.apk` (ou `app-debug.apk`) para o celular via cabo USB, Drive ou mensageiro.
2. Abra o app **Arquivos** no celular e toque no arquivo `.apk`.
3. Se o Android exibir aviso de fontes desconhecidas:
   - Toque em **Configurações** → ative **Permitir desta fonte**.
   - Volte e toque em **Instalar**.
4. Para sincronizar com o **Google Fit** via **Health Connect**:
   - No app **Calistenia Queima Calorias**, toque no ícone de engrenagem (**Configurações**) → **Conectar ao Health Connect** e autorize gravar exercícios, calorias e (opcionalmente) ler peso.
   - No app **Google Fit**, vá em **Perfil → Configurações → Sincronizar o Fit com o Health Connect** e ative a opção.
   - Em Android 14+, o Health Connect já vem nativo no sistema. Em Android 9–13, o botão no app leva direto para instalar/atualizar o **Conexão Saúde (Health Connect)** na Play Store.

---

## Aviso de saúde
As calorias exibidas são **estimativas** baseadas em valores MET médios e no peso corporal informado (ou referência de 80 kg). Este aplicativo não substitui o acompanhamento de um profissional de educação física ou médico. Interrompa o exercício imediatamente em caso de dor, tontura ou desconforto.

---

## Ideias para evoluir depois
- Vídeos reais curtos (3–5 s) por exercício, hospedados no próprio APK.
- Plano semanal automático (ex.: seg/qua/sex força, ter/qui HIIT).
- Desafios de 7/14/30 dias com medalhas.
- Modo sem impacto global para proteger articulações.
