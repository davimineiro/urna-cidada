# Modelagem da Urna Cidadã

Os diagramas estão em Mermaid. O GitHub desenha sozinho ao abrir este arquivo.

## Casos de uso

Atores: **Eleitor** (o aluno da oficina) e **Mesário** (alguém do grupo).

| Caso de uso | Ator | Resumo |
|---|---|---|
| UC01 Votar no cargo proporcional | Eleitor | Digita 5 números (candidato) ou 2 (só o partido), confere na tela e confirma. |
| UC02 Votar no cargo majoritário | Eleitor | Digita 2 números, confere nome, partido e vice, e confirma. |
| UC03 Votar em branco | Eleitor | Aperta BRANCO sem ter digitado nada e confirma. |
| UC04 Corrigir | Eleitor | Aperta CORRIGE e recomeça o voto daquele cargo. |
| UC05 Encerrar votação do eleitor | Sistema | Depois do último cargo grava os votos, mostra FIM e libera a urna. |
| UC06 Emitir boletim de urna | Mesário | Entra com a senha e vê a contagem. Antes do primeiro voto o boletim sai zerado (zerésima). |
| UC07 Sincronizar com o Firebase | Sistema | Envia os votos para o Firestore e reenvia os que ficaram pendentes por falta de internet. |

```mermaid
flowchart LR
    Eleitor((Eleitor))
    Mesario((Mesário))
    subgraph Urna Cidadã
        UC01[Votar no cargo proporcional]
        UC02[Votar no cargo majoritário]
        UC03[Votar em branco]
        UC04[Corrigir]
        UC05[Encerrar votação do eleitor]
        UC06[Emitir boletim de urna]
        UC07[Sincronizar com o Firebase]
    end
    Eleitor --- UC01
    Eleitor --- UC02
    Eleitor --- UC03
    Eleitor --- UC04
    UC02 -. include .-> UC05
    UC05 -. include .-> UC07
    Mesario --- UC06
```

### Regras da votação (UC01 e UC02)

| O que foi digitado | Cargo proporcional | Cargo majoritário |
|---|---|---|
| Número completo de candidato que existe | voto nominal | voto nominal |
| Número completo, candidato não existe, partido existe | voto de legenda | não se aplica |
| Só os 2 números de um partido que existe | voto de legenda | voto nominal (2 dígitos já é o número completo) |
| Número de partido que não existe | voto nulo | voto nulo |
| Nada, e apertou BRANCO | voto em branco | voto em branco |

## Diagrama de classes

```mermaid
classDiagram
    class Partido {
        -String numero
        -String sigla
        -String nome
    }
    class Cargo {
        <<abstract>>
        -String nome
        -int quantidadeDigitos
        +aceitaVotoDeLegenda()* boolean
        +getSistema()* String
    }
    class CargoProporcional
    class CargoMajoritario
    Cargo <|-- CargoProporcional
    Cargo <|-- CargoMajoritario

    class Candidato {
        <<abstract>>
        -String numero
        -String nome
        +getLinhasTela()* List~String~
        +getIniciais() String
    }
    class CandidatoProporcional
    class CandidatoMajoritario {
        -String vice
    }
    Candidato <|-- CandidatoProporcional
    Candidato <|-- CandidatoMajoritario
    Candidato --> Partido
    Candidato --> Cargo

    class Voto {
        <<abstract>>
        -String id
        -String cargo
        -String numero
        -Instant dataHora
        +getTipo()* TipoVoto
        +contabilizar(ResultadoCargo)*
        +getLinhasTela(Eleicao)* List~String~
    }
    class VotoNominal
    class VotoLegenda
    class VotoBranco
    class VotoNulo
    Voto <|-- VotoNominal
    Voto <|-- VotoLegenda
    Voto <|-- VotoBranco
    Voto <|-- VotoNulo

    class Eleicao {
        -String sessao
        +montarVoto(Cargo, String) Voto
        +votoEmBranco(Cargo) Voto
        +buscarCandidato(String, String) Candidato
        +buscarPartido(String) Partido
    }
    Eleicao o-- "2" Cargo
    Eleicao o-- "*" Partido
    Eleicao o-- "*" Candidato

    class Apuracao {
        +getResultado(Cargo) ResultadoCargo
        +gerarBoletim(String) String
    }
    class ResultadoCargo {
        +somarNominal(String)
        +somarLegenda(String)
        +somarBranco()
        +somarNulo()
        +getValidos() int
    }
    Apuracao --> Eleicao
    Apuracao *-- ResultadoCargo

    class RepositorioVotos {
        <<interface>>
        +salvar(List~Voto~)
        +listarTodos() List~Voto~
    }
    class RepositorioArquivo
    class RepositorioFirebase
    class RepositorioSincronizado
    RepositorioVotos <|.. RepositorioArquivo
    RepositorioVotos <|.. RepositorioFirebase
    RepositorioVotos <|.. RepositorioSincronizado
    RepositorioSincronizado --> RepositorioArquivo
    RepositorioSincronizado --> RepositorioVotos : nuvem

    class TelaUrna
    TelaUrna --> Eleicao
    TelaUrna --> RepositorioVotos
    TelaUrna --> PainelTela
    TelaUrna --> PainelTeclado
```

## Dados no Firebase (Cloud Firestore)

```
eleicoes                    (coleção)
└── {sessao}                (documento, ex.: oficina-colegio-x-2026-11-20)
    └── votos               (subcoleção)
        └── {idDoVoto}      (documento, id gerado pela urna)
            ├── cargo      : string     "Vereador"
            ├── tipo       : string     "NOMINAL" | "LEGENDA" | "BRANCO" | "NULO"
            ├── numero     : string     "91001" (vazio no voto em branco)
            └── dataHora   : timestamp
```

O documento do voto não tem nenhum dado do eleitor. Foi uma escolha de propósito,
para mostrar na oficina que o voto é secreto: nem quem tem acesso ao banco consegue
saber quem votou em quem.
