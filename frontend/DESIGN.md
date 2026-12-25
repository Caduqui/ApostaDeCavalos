---
name: Berranteiro
description: Turfe elegante para uma casa de apostas de cavalo premium.
colors:
  vinho: "#5a1029"
  vinho-forte: "#3d0a1b"
  tinta: "#24101a"
  salmao: "#ffb8a0"
  salmao-forte: "#ff9f80"
  salmao-claro: "#ffebe3"
  vermelho: "#c22a12"
  verde: "#12694a"
  verde-claro: "#d6ede2"
  neutro: "#e7dfe2"
  fundo: "#f1eff0"
  superficie: "#ffffff"
  borda: "#ddd5d8"
  borda-campo: "#85737b"
  texto-suave: "#65525b"
typography:
  display:
    fontFamily: "Red Hat Display, Red Hat Text, sans-serif"
    fontSize: "2.5rem"
    fontWeight: 600
    lineHeight: 1.1
    letterSpacing: "-0.015em"
  title:
    fontFamily: "Red Hat Display, Red Hat Text, sans-serif"
    fontSize: "1.375rem"
    fontWeight: 600
    lineHeight: 1.25
  body:
    fontFamily: "Red Hat Text, sans-serif"
    fontSize: "1rem"
    fontWeight: 400
    lineHeight: 1.5
  label:
    fontFamily: "Red Hat Text, sans-serif"
    fontSize: "0.875rem"
    fontWeight: 600
rounded:
  none: "0"
spacing:
  painel: "24px"
  secao: "28px"
components:
  botao:
    backgroundColor: "{colors.vinho}"
    textColor: "{colors.superficie}"
    rounded: "{rounded.none}"
    height: "48px"
    padding: "0 22px"
  botao-hover:
    backgroundColor: "{colors.vinho-forte}"
  botao-claro:
    backgroundColor: "{colors.salmao}"
    textColor: "{colors.tinta}"
    height: "48px"
  botao-odd:
    backgroundColor: "{colors.superficie}"
    textColor: "{colors.vinho}"
    height: "44px"
    width: "76px"
  botao-odd-escolhido:
    backgroundColor: "{colors.vinho}"
    textColor: "{colors.superficie}"
  botao-secundario:
    backgroundColor: "{colors.superficie}"
    textColor: "{colors.tinta}"
    height: "48px"
  campo:
    backgroundColor: "{colors.superficie}"
    textColor: "{colors.tinta}"
    height: "48px"
    padding: "0 12px"
  painel:
    backgroundColor: "{colors.superficie}"
    padding: "24px"
---

# Design System: Berranteiro

## Overview
**Creative North Star: "Dia de turfe"**

A silhueta de um cavalo com jockey, simples como nos programas de turfe, acompanha cada número na lista, na aposta, na pista e no histórico. O mundo entra por cor, tipo e cavalo; navegação, formulários e tabelas continuam comuns.

**Key Characteristics:**
- O cavalo correndo é o único ícone do sistema e sempre representa um cavalo do páreo.
- Canto reto, cor chapada, superfícies brancas sobre cinza rosado.
- Vinho e salmão, longe do azul-marinho com amarelo usado por outras casas de aposta.

## Colors
Vinho em regiões inteiras, neutros puxados para o vinho e salmão como único acento.

### Primary
- **Vinho** (#5a1029): cabeçalho, corrida em destaque, pista, fecho da aposta, botão principal e seleção.
- **Salmão** (#ffb8a0): botão principal sobre vinho. A versão clara (#ffebe3) marca a linha escolhida e a odd que mudou.

### Neutral
- **Tinta** (#24101a): texto e borda do botão secundário.
- **Fundo** (#f1eff0): página. **Superfície** (#ffffff): painéis.

### Named Rules
**The Cor Tem Dono Rule.** A cor N pertence ao cavalo N em todas as telas. Marca e tela de entrada usam salmão e branco.

## Typography
**Display Font:** Red Hat Display 500 a 700. **Body Font:** Red Hat Text 400 a 700. Ambas ficam em `public/fonts`.

### Hierarchy
- **Display** (600, 2.5rem; 2rem no celular): título da página.
- **Title** (600, 1.375rem): título de painel.
- **Body** (400, 1rem, 1.5): texto, com até 70ch.
- **Label** (600, 0.875rem): cabeçalho de tabela e selos.

Números são tabulares. Odds, saldos e retornos usam a Display.

## Layout
Conteúdo com até 1328px. Seções separadas por 28px, painéis com 24px internos. Pontos de quebra: 1080px (aposta ao lado da lista), 1000px (nome do usuário some) e 760px (tabelas viram blocos com rótulo).

## Elevation & Depth
Superfícies planas. Sombra só no que flutua: avisos (`0 12px 32px rgb(36 16 26 / 35%)`) e o atalho de aposta (`0 8px 24px rgb(36 16 26 / 30%)`).

## Shapes
Raio zero. Campos, seletores e divisórias têm borda de 1px; o botão secundário, 2px.

## Components
### Botões
Retangulares, 48px. Principal vinho com texto branco, ou salmão quando está sobre vinho. Secundário branco com borda tinta. Desabilitado, cinza.
### Botão de odd
A odd é o botão que escolhe o cavalo, e a área de clique cobre a linha inteira. Escolhida, fica em vinho.
### Opções
Botões unidos para filtro, ordenação e valores rápidos; o ativo fica em vinho.
### Bilhete
Fica ao lado da lista e acompanha a rolagem. Termina em uma faixa vinho com o retorno e o botão salmão.
### Tabela de odds
Abre em leitura, em grupos (Favoritos, Na disputa, Azarões), com chance e quanto R$ 10 viram. Editar é um passo separado.
### Campos
48px, borda de 1px. Erro usa borda e texto vermelhos.
### Navegação
Abas no cabeçalho vinho; a ativa toma a cor do fundo da página.
### Ícone de cavalo
Desenho próprio em `icone-cavalo`, com duas poses alternadas a cada 180ms durante a corrida. Dez cores fixas por número, com contraste de 3:1 ou mais sobre branco e sobre a pista.
### Manta
Número e ícone do cavalo, lado a lado.
### Pista
Raias verde-claras com nome à esquerda e faixa quadriculada na chegada. O cavalo desliza conforme o progresso; com movimento reduzido, fica em uma pose só.

## Do's and Don'ts
### Do:
- **Do** mostrar número ou nome junto do ícone; a cor nunca informa sozinha.
- **Do** explicar o termo de aposta no lugar em que ele aparece.
### Don't:
- **Don't** usar padrões geométricos ou azulejos (decisão do usuário).
- **Don't** preencher a raia conforme o cavalo avança: só o ícone se move.
- **Don't** usar salmão cheio em ação secundária.
- **Don't** repetir na interface que o dinheiro é fictício.
