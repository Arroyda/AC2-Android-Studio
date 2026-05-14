# Gerenciador de Livros - AC2 Mobile

Aplicativo Android (Java) para cadastrar e organizar livros lidos, em leitura ou que o usuário deseja ler. Todos os dados são persistidos no **Firebase Firestore**.

---

## ⚙️ Versões / Matriz de compatibilidade

Este projeto está configurado com versões **alinhadas e oficialmente suportadas**:

| Componente              | Versão  |
|-------------------------|---------|
| Gradle                  | 8.4     |
| Android Gradle Plugin   | 8.1.4   |
| google-services         | 4.4.0   |
| Firebase BoM            | 32.7.0  |
| compileSdk / targetSdk  | 34      |
| minSdk                  | 24      |

**Android Studio mínimo:** Flamingo (2022.2.1) ou mais novo.

---

## 🛠️ Troubleshooting

### Erro: `java.lang.NoSuchMethodError: ... DependencyHandler.module`

Isso acontece quando o Gradle Wrapper está incompleto ou aponta para uma versão antiga do Gradle. **Esta versão do projeto já está corrigida** — o arquivo `gradle/wrapper/gradle-wrapper.properties` está definido para Gradle 8.4.

Se mesmo assim o erro persistir:

1. Feche o Android Studio
2. Delete as pastas ocultas `.gradle/` e `.idea/` da raiz do projeto
3. Delete a pasta `app/build/`
4. Reabra o projeto no Android Studio e aguarde o **Sync** finalizar (vai baixar o Gradle 8.4 automaticamente)

### Falta o arquivo `gradle-wrapper.jar`?

O Android Studio detecta a ausência e regenera automaticamente ao abrir o projeto. Se preferir gerar manualmente antes:

```bash
gradle wrapper --gradle-version=8.4
```

(exige ter o Gradle instalado globalmente — não é necessário se você usar o Android Studio)

---

## ✅ Funcionalidades implementadas

### Obrigatórias
- [x] **Cadastro de livro** com Título, Autor, Gênero (Spinner), Ano de publicação, Status de leitura (Spinner) e Favorito (CheckBox)
- [x] **Listagem** com Título, Autor, Gênero, Ano e Status
- [x] **Filtro por gênero** via Spinner
- [x] **Clique curto** na lista → carrega os dados para edição
- [x] **Clique longo** na lista → opção de excluir
- [x] **Validações** mínimas (todos os campos obrigatórios)

### Extras escolhidos
- [x] **Diálogo de confirmação antes de excluir** (AlertDialog)
- [x] **Exibição da quantidade total de livros cadastrados** (com contador também para o filtro)

---

## 📁 Estrutura do projeto

```
GerenciadorLivros/
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/arruda/gerenciadorlivros/
│       │   ├── MainActivity.java     # CRUD completo com Firestore
│       │   ├── Livro.java            # POJO do modelo
│       │   └── LivroAdapter.java     # Adapter do RecyclerView
│       └── res/
│           ├── layout/
│           │   ├── activity_main.xml # Form + filtro + lista
│           │   └── item_livro.xml    # Card de cada livro
│           └── values/
│               ├── strings.xml       # Arrays dos Spinners
│               ├── colors.xml
│               └── themes.xml
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew                            # Script Unix
├── gradlew.bat                        # Script Windows
└── gradle/wrapper/
    └── gradle-wrapper.properties      # ← Configura o Gradle 8.4
```

---

## 🚀 Como configurar e rodar

### 1. Abrir o projeto no Android Studio
- Abra o Android Studio
- File → Open → selecione a pasta `GerenciadorLivros`
- Aguarde o Gradle sincronizar (vai baixar o Gradle 8.4 e o gradle-wrapper.jar automaticamente)

### 2. Criar o projeto no Firebase
1. Acesse https://console.firebase.google.com/
2. Clique em **Adicionar projeto** → dê o nome `GerenciadorLivros`
3. Dentro do projeto, clique em **Adicionar app** → selecione o ícone **Android**
4. Preencha o **nome do pacote** exatamente como: `com.arruda.gerenciadorlivros`
5. Faça o download do `google-services.json`
6. Cole o arquivo dentro da pasta `app/` do projeto (no mesmo nível do `build.gradle` do módulo app)

### 3. Habilitar o Firestore
1. No console do Firebase, vá em **Build → Firestore Database**
2. Clique em **Criar banco de dados**
3. Escolha **Modo de teste** (acesso liberado para desenvolvimento)
4. Selecione a região mais próxima (ex.: `southamerica-east1`)

### 4. Regras do Firestore (modo de teste)
```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if true;
    }
  }
}
```

### 5. Executar
- Conecte um dispositivo físico ou inicie um emulador
- Clique em **Run** (▶) no Android Studio
- O app irá abrir e já estará conectado ao Firestore

---

## 📊 Coleção criada no Firestore

O app cria automaticamente a coleção `livros` com a seguinte estrutura por documento:

| Campo            | Tipo    | Exemplo                        |
|------------------|---------|--------------------------------|
| `titulo`         | string  | "O Senhor dos Anéis"           |
| `autor`          | string  | "J. R. R. Tolkien"             |
| `genero`         | string  | "Fantasia"                     |
| `anoPublicacao`  | number  | 1954                           |
| `statusLeitura`  | string  | "Concluido"                    |
| `favorito`       | boolean | true                           |

O `id` do documento é gerado pelo Firestore e usado internamente nas operações de UPDATE/DELETE.

---

## 🎤 Checklist para apresentação (pontuação)

1. **Cadastrar** 2-3 livros diferentes (gêneros variados) → mostra CREATE
2. **Mostrar a coleção `livros`** no console do Firebase → comprova persistência
3. **Aplicar filtro** por gênero → mostra a consulta
4. **Clique curto** em um livro → mostra UPDATE
5. **Clique longo** → mostra o diálogo de confirmação → mostra DELETE
6. **Tentar salvar com campos vazios** → mostra as validações
7. **Fechar e reabrir o app** → mostra que os dados continuam lá
