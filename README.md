<p align="center">
  <a href="https://luispereiralabs.com/projetos/travel-memories.html"><img src="https://luispereiralabs.com/assets/travel-memories/page-cover.webp" alt="Capa do projeto Travel Memories" width="100%"></a>
</p>

<h1 align="center">Travel Memories</h1>

<p align="center">Um álbum de viagens no teu telemóvel.</p>

<p align="center">
  <a href="https://luispereiralabs.com/projetos/travel-memories.html"><img src="https://img.shields.io/badge/Ver_no_portfolio-392358?style=for-the-badge" alt="Ver no portfolio"></a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-392358?logo=kotlin&logoColor=03e9f4" alt="Kotlin">
  <img src="https://img.shields.io/badge/Android-392358?logo=android&logoColor=03e9f4" alt="Android">
  <img src="https://img.shields.io/badge/Firebase-392358?logo=firebase&logoColor=03e9f4" alt="Firebase">
</p>

## Sobre o projeto

Travel Memories é uma aplicação móvel para registares as tuas viagens. Guardas fotos, escreves um diário e anotas despesas, para mais tarde recordares tudo num único sítio.

| Ano | 2023 |
| :-- | :-- |
| **Plataforma** | Android 5.0 ou superior |
| **Contexto** | Projeto universitário de Desenvolvimento de Jogos para Plataformas Móveis, Licenciatura em Engenharia em Desenvolvimento de Jogos Digitais, Instituto Politécnico do Cávado e do Ave |
| **Equipa** | Henrique Azevedo, Luís Pereira, Vânia Pereira |

## O que faz

- **Viagens:** país, cidades, datas e uma foto de capa.
- **Diário:** um texto para cada dia da viagem.
- **Despesas:** categoria, valor, descrição e data.
- **Fotos:** um álbum por viagem, com descrições.
- **Conta:** registo, início de sessão e perfil.

## Imagens

<p align="center">
  <img src="https://luispereiralabs.com/assets/travel-memories/login.webp" alt="Início de sessão" width="24%">
  <img src="https://luispereiralabs.com/assets/travel-memories/home.webp" alt="Lista de viagens" width="24%">
  <img src="https://luispereiralabs.com/assets/travel-memories/create-trip.webp" alt="Criar uma viagem" width="24%">
  <img src="https://luispereiralabs.com/assets/travel-memories/trip.webp" alt="Página de uma viagem" width="24%">
</p>

## Como executar

Precisas do [Android Studio](https://developer.android.com/studio) e de um projeto no [Firebase](https://firebase.google.com).

> **Importante:** o projeto Firebase original já não está ativo. Para a app funcionar, tens de usar o teu.

1. Clona o repositório:

   ```sh
   git clone https://github.com/luispereira1999/travel-memories.git
   ```

2. No Firebase, cria uma app Android com o identificador `com.ipca.travelmemories` e ativa o Authentication, o Firestore e o Storage.
3. Descarrega o teu `google-services.json` e substitui o que está na pasta `app/`.
4. Abre o projeto no Android Studio e corre-o num emulador ou num telemóvel.

## Estrutura

O código está em `app/src/main/java/com/ipca/travelmemories/`:

| Pasta | O que tem |
| :-- | :-- |
| `views/` | Um ecrã por pasta, com a interface e o ViewModel |
| `models/` | Dados das viagens, dias, despesas, fotos e utilizadores |
| `repositories/` | Leitura e escrita dos dados no Firebase |
| `services/` | Notificações |
| `utils/` | Funções auxiliares |

## Licença

Código disponível com a licença [MIT](LICENSE).
