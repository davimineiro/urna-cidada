# Urna Cidadã

Simulador de urna eletrônica feito para o projeto de extensão da disciplina de
Programação Orientada a Objetos (Ciência da Computação, UNIJORGE, 2026.2).
A ideia é levar a urna para oficinas com alunos do Ensino Médio, deixar que eles
votem e, depois, conversar sobre desinformação nas eleições.

Os partidos e candidatos são todos inventados. Nenhum tem relação com partido ou
político real.

## Entregas do projeto de extensão

Os documentos dos desafios estão na pasta [entregas](entregas):

| Entrega | PDF | Word |
|---|---|---|
| Desafio 1, Cronograma | [Desafio1-Cronograma.pdf](entregas/Desafio1-Cronograma.pdf) | [docx](entregas/Desafio1-Cronograma.docx) |
| Desafio 2, Correlação com os ODS | [Desafio2-ODS.pdf](entregas/Desafio2-ODS.pdf) | [docx](entregas/Desafio2-ODS.docx) |
| Desafio 3, Relatório Final | [Desafio3-Relatorio-Final.pdf](entregas/Desafio3-Relatorio-Final.pdf) | [docx](entregas/Desafio3-Relatorio-Final.docx) |
| Cartilha "Não caia nessa!" | [Cartilha-Nao-Caia-Nessa.pdf](entregas/Cartilha-Nao-Caia-Nessa.pdf) | |
| Questionário da oficina | [Questionario-Oficina.pdf](entregas/Questionario-Oficina.pdf) | |
| Slides da apresentação | [Slides-Apresentacao.pdf](entregas/Slides-Apresentacao.pdf) | |

O código-fonte, os testes e a modelagem estão neste mesmo repositório (pastas
`src`, `test` e `docs`).

## O que a urna faz

- Votação em dois cargos, na mesma ordem da urna de verdade: primeiro o cargo
  proporcional (Vereador, 5 dígitos) e depois o majoritário (Prefeito, 2 dígitos).
- Teclas BRANCO, CORRIGE e CONFIRMA, com os bipes da urna.
- Voto de legenda no cargo proporcional: digitar só os 2 números do partido e
  confirmar, ou digitar um candidato que não existe dentro de um partido que existe.
- Número que não é de nenhum partido vira voto nulo.
- Para votar em branco é preciso apagar antes o que foi digitado, igual na urna real.
- Tela de FIM e liberação automática para o próximo eleitor depois de 4 segundos.
- Botão "Mesário" (com senha) que abre o boletim de urna com a contagem, os votos
  por partido e se haveria ou não segundo turno para prefeito. Antes do primeiro
  voto, o boletim sai zerado, que é a zerésima.
- Também dá para votar pelo teclado do computador: números, Enter (confirma),
  Backspace (corrige) e B (branco).

## Como rodar

Precisa do JDK 17 ou mais novo instalado.

```
executar.bat
```

O script compila tudo para a pasta `out` e abre a urna. Sem nenhuma configuração,
os votos ficam em `dados/votos-oficina-teste.csv`.

Para rodar os testes das regras de votação:

```
testar.bat
```

## Firebase

Os votos podem ir pro Cloud Firestore. A integração foi feita pela API REST do
Firestore usando o `HttpClient` do próprio Java, então o projeto não depende de
nenhuma biblioteca externa nem de Maven.

1. No [console do Firebase](https://console.firebase.google.com), crie um projeto e
   ative o Cloud Firestore.
2. Em Configurações do projeto > Geral, adicione um app da Web e copie o
   `projectId` e a `apiKey`.
3. Copie `config.exemplo.properties` para `config.properties` e preencha
   `firebase.projectId` e `firebase.apiKey`.
4. Nas regras do Firestore, libere leitura e criação só na coleção da urna:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /eleicoes/{sessao}/votos/{voto} {
      allow read, create: if true;
    }
  }
}
```

Os votos ficam em `eleicoes/{sessao}/votos`. Cada oficina usa um nome de sessão
diferente (`eleicao.sessao` no config), então uma votação não se mistura com a outra.
O voto não guarda nada sobre quem votou, só o cargo, o tipo, o número e a hora.

Na escola a internet nem sempre ajuda. Por isso todo voto é gravado primeiro no
arquivo local e só depois enviado para o Firebase, numa thread separada. Se a
conexão cair, o voto entra numa fila (`dados/pendentes-*.csv`) e é reenviado junto
com o próximo eleitor. Cada voto tem um id próprio, então o reenvio não duplica nada.
Na apuração, a urna tenta ler da nuvem, que junta todas as urnas da oficina; se não
conseguir, usa o arquivo daquele computador.

## Trocar candidatos

Os candidatos ficam em `dados/partidos.csv` e `dados/candidatos.csv`. Dá para mudar
sem mexer no código. O número de todo candidato começa com o número do partido, e a
urna recusa abrir se alguma linha estiver errada, dizendo qual é.

## Organização do código

```
src/urna
├── Main.java               monta a eleição e abre a janela
├── Configuracao.java       lê o config.properties
├── modelo/                 Partido, Cargo, Candidato e subclasses
├── voto/                   Voto e seus quatro tipos
├── eleicao/                Eleicao (regras), Apuracao, ResultadoCargo, CarregadorDados
├── persistencia/           RepositorioVotos e as implementações (arquivo, Firebase, sincronizado)
└── ui/                     TelaUrna, PainelTela, PainelTeclado, TelaApuracao, Som
test/urna/TesteUrna.java    testes das regras
docs/modelagem.md           casos de uso, diagrama de classes e modelo dos dados
```

## POO no código

`Cargo`, `Candidato` e `Voto` são abstratas e `RepositorioVotos` é interface, por isso a tela nem sabe se o voto vai pro arquivo ou pra nuvem.
Os atributos são `private final` e o construtor do candidato valida o numero (quantidade de digitos e se começa com o do partido), então não tem como montar candidato invalido.
Herança: os cargos herdam de `Cargo`, os candidatos de `Candidato` e os 4 tipos de voto de `Voto`.
O polimorfismo aparece mais na apuração: cada voto chama `contabilizar()` e se soma do seu jeito, sem if por tipo. O candidato majoritario tambem mostra o vice na tela sem a tela precisar saber disso.
