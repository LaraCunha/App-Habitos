<div align="center">

# 🌷 Hábitos

**Um app Android para acompanhar metas diárias e semanais no seu ritmo.**

[Versões no GitHub](https://github.com/LaraCunha/App-Habitos/releases) · [Como executar](#como-executar)

</div>

O Hábitos é um aplicativo Android desenvolvido para auxiliar na organização da rotina, na construção de novos hábitos e no acompanhamento de metas pessoais. Permite criar hábitos personalizados, definir frequências e objetivos quantitativos, registrar atividades e acompanhar a evolução ao longo do tempo por meio de calendários, gráficos, estatísticas e conquistas. Seu objetivo é incentivar a constância de forma simples, visual e flexível, respeitando o ritmo e as necessidades de cada usuário.

## A rotina do dia

| Hoje | Hábitos | Calendário |
| :---: | :---: | :---: |
| <img src="docs/screenshots/hoje.webp" width="240" alt="Hoje com três de cinco hábitos concluídos e progresso de 60%"> | <img src="docs/screenshots/habitos.webp" width="240" alt="Lista de hábitos com opções para criar, editar e excluir"> | <img src="docs/screenshots/calendario.webp" width="240" alt="Calendário de dezembro com seis dias de academia destacados"> |

- **Hábitos simples** ganham uma marca de conclusão com um toque.
- **Metas por quantidade** permitem registrar o progresso ao longo do dia, como os copos de água que somam 2.000 ml ou as páginas de um livro.
- **Histórico editável** permite voltar ao dia em que você fez uma atividade e esqueceu de registrá-la.

## Progresso e widgets

| Estatísticas | Evolução por hábito | Widgets no Android |
| :---: | :---: | :---: |
| <img src="docs/screenshots/estatisticas.webp" width="240" alt="Resumo com 12 conclusões, percentual de sucesso e quatro medalhas"> | <img src="docs/screenshots/evolucao.webp" width="240" alt="Academia com seis dias registrados para uma meta semanal de cinco"> | <img src="docs/screenshots/widgets.webp" width="240" alt="Quatro widgets coloridos na primeira linha da tela inicial do Android"> |

Em **Estatísticas**, confira o total de conclusões, a taxa de sucesso e as medalhas conquistadas. Selecione um hábito para comparar sua sequência atual com a melhor e consultar os totais da semana, do mês e do ano.

Para registrar uma atividade direto da tela inicial do Android, adicione o widget **Hábito individual** e escolha o hábito. Um toque alterna a conclusão de um hábito simples ou abre o registro de quantidade para uma meta numérica.

## Por dentro do projeto

O app é escrito em **Kotlin**. A interface usa **Jetpack Compose** e **Material 3**, com **ViewModel** para gerenciar o estado das telas. O **Room** armazena os hábitos e registros no dispositivo. Os widgets usam **Jetpack Glance**.

## Como executar

1. Clone o repositório.

   ```bash
   git clone https://github.com/LaraCunha/App-Habitos.git
   ```

2. Abra a pasta `App-Habitos` no Android Studio e aguarde a sincronização do Gradle.
3. Confira se a plataforma **Android SDK 37** está instalada no SDK Manager.
4. Selecione um emulador ou aparelho com **Android 7.0 (API 24)** ou superior e execute o módulo `app`.

Para gerar um APK de depuração pelo PowerShell, use o comando abaixo na raiz do projeto.

```powershell
.\gradlew.bat assembleDebug
```

O APK ficará em `app/build/outputs/apk/debug/app-debug.apk`.

---

Desenvolvido por [Lara Finkler Cunha](https://github.com/LaraCunha).
