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

> **Em reconstrução:** a app está a ser refeita de raiz em Compose Multiplatform, com novo design. Por agora tem só a base: tema, navegação e ecrãs provisórios. O que se segue descreve a versão de 2023, guardada na tag [`v1.0`](https://github.com/luispereira1999/travel-memories/tree/v1.0).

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

Precisas do [Android Studio](https://developer.android.com/studio) e de um emulador ou telemóvel com Android 7.0 ou superior.

1. Clona o repositório e muda para a branch da versão nova:

   ```sh
   git clone -b dev https://github.com/luispereira1999/travel-memories.git
   ```

2. Abre o projeto no Android Studio e corre a configuração `androidApp`.

### Versão de 2023

Muda para a tag `v1.0` (`git checkout v1.0`). O projeto Firebase original já não está ativo, por isso tens de usar o teu: cria uma app Android com o identificador `com.ipca.travelmemories`, ativa o Authentication, o Firestore e o Storage, e substitui o `google-services.json` da pasta `app/`.

## Estrutura

| Pasta | O que tem |
| :-- | :-- |
| `androidApp/` | Arranque da app no Android e ícone |
| `shared/` | Ecrãs, tema, navegação e textos, partilhados entre Android e iOS |
| `licenses/` | Licenças dos tipos de letra |

## Licença

Código disponível com a licença [MIT](LICENSE).
