# FinanceFlow Compose

FinanceFlow Compose é um aplicativo Android simples desenvolvido com Jetpack Compose para registrar lançamentos financeiros e visualizar um resumo de entradas, saídas e saldo.

## Tecnologias principais
- **Kotlin**
- **Jetpack Compose** (Material 3)
- **Navigation Compose** para navegação entre telas
- **ViewModel / AndroidViewModel** para manter os dados e acessar o banco local
- **SQLite** embutido para armazenamento

## Funcionalidades
- Cadastro de lançamentos com tipo (crédito/débito), valor, descrição e data
- Validação de campos (mensagem de erro quando algo está em branco)
- Lista dos lançamentos registrados
- Componente de resumo exibindo total de entradas, saídas e saldo atual, com suporte a valores digitados em português ou inglês
- Persistência local usando SQLite, preservando os lançamentos mesmo após fechar o aplicativo

## Estrutura do app
- `MainActivity.kt`: define a navegação, telas, formulário e listagem
- `FinanceViewModel.kt`: responsável por persistir e carregar os dados no banco
- `strings.xml`: concentra todas as strings para fácil tradução

## Rodando o projeto
1. Abra o projeto no Android Studio.
2. Sincronize as dependências Gradle.
3. Conecte um dispositivo físico ou inicie um emulador.
4. Clique em **Run** para instalar e testar o app.

## Como usar
1. Na tela inicial, preencha tipo, valor, descrição e data. Toque em **Salvar**.
2. Use o botão **Ver Lançamentos** para abrir a tela de listagem.
3. A tela de lançamentos exibe o resumo no topo e a lista dos registros.


