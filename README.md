# Calistenia Queima Calorias

Aplicativo Android nativo em **Kotlin + Jetpack Compose** para treino de calistenia (peso do corpo, sem equipamentos) focado em queima de calorias.

- **100% em português do Brasil (pt-BR)**
- **100% offline**: sem permissão de internet, sem conta, sem login, sem servidor e sem anúncios
- **Persistência local**: Room (favoritos, treinos livres e histórico) + DataStore (peso corporal, tema claro/escuro, som e vibração)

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
- Tela final com resumo (tempo total, kcal estimadas, exercícios concluídos) salvo automaticamente no histórico

### 4. Treino Livre, Peso Corporal e Histórico
- **Treino Livre**: escolha exercícios da biblioteca, defina séries, tempo de trabalho e descanso por exercício, salve com nome e execute no mesmo player guiado.
- **Peso corporal**: calcula `kcal = MET × peso(kg) × horas`. Sem peso informado, utiliza explicitamente **80 kg** como referência e exibe aviso na tela.
- **Histórico**: registra data, circuito, duração e kcal; exibe kcal do dia, dos últimos 7 dias, total de treinos e sequência de dias seguidos (**streak**).
- **Tema Claro / Escuro / Sistema**, layout responsivo, ícones Material 3 e avisos claros de saúde e segurança.

---

## Arquitetura do Projeto (MVVM)

```text
app/src/main/java/br/com/calisteniaqueimacalorias/
├── CalisteniaApp.kt              # Inicialização local (Room, DataStore, FeedbackManager)
├── MainActivity.kt               # Activity principal com Compose e tema claro/escuro
├── domain/
│   ├── CalorieCalculator.kt      # Fórmula MET × peso × horas, referência 80 kg e streak
│   └── model/                    # Exercise, WorkoutCircuit, WorkoutSession, UserSettings
├── data/
│   ├── catalog/                  # ExerciseCatalog (45 exercícios) e CircuitCatalog (7 circuitos)
│   ├── local/                    # AppDatabase (Room), DAOs, Entities e DataStore
│   └── repository/               # CalisteniaRepository
├── util/
│   └── WorkoutFeedbackManager.kt # Apito sonoro e vibração nas trocas de fase
└── ui/
    ├── theme/                    # Color, Type e Theme (claro/escuro)
    ├── components/               # ExerciseAnimationCanvas (loop 3s) e banners/badges
    ├── viewmodel/                # MainViewModel e WorkoutPlayerViewModel
    ├── screens/                  # Home, CircuitDetail, Library, ExerciseDetail, Custom, Player, History, Settings
    └── navigation/               # AppNavigation (BottomBar + NavHost)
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

## Como instalar o APK no celular Android

1. Transfira o arquivo `app-release.apk` (ou `app-debug.apk`) para o seu celular via cabo USB, Google Drive, Telegram/WhatsApp ou e-mail.
2. No celular, abra o app **Arquivos** (ou **Meus Arquivos**) e toque no arquivo `.apk` baixado.
3. Caso o Android exiba um aviso de segurança ("Por segurança, seu smartphone não tem permissão para instalar apps desconhecidos desta fonte"):
   - Toque em **Configurações**.
   - Ative a opção **Permitir desta fonte** (instalação de fontes desconhecidas).
   - Volte para a tela anterior e toque em **Instalar**.
4. Aguarde a conclusão e toque em **Abrir** para começar a treinar!

---

## Aviso de saúde
As calorias exibidas são **estimativas** baseadas em valores MET médios e no peso corporal informado (ou referência de 80 kg). Este aplicativo não substitui o acompanhamento de um profissional de educação física ou médico. Interrompa o exercício imediatamente em caso de dor, tontura ou desconforto.

---

## Ideias para evoluir depois
- Vídeos reais curtos (3–5 s) por exercício, hospedados no próprio APK.
- Plano semanal automático (ex.: seg/qua/sex força, ter/qui HIIT).
- Integração com Health Connect para gravar o treino e as calorias.
- Desafios de 7/14/30 dias com medalhas.
- Modo sem impacto global para proteger articulações.
