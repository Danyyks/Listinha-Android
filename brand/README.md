# Identidade Visual — Listinha

Documento da marca do app **Listinha** (lista de compras). Guarda o conceito,
o ícone, os sabores, as fontes, as fotos e o mapa dos ícones usados no app.

---

## Conceito

"Deu vontade? Virou *lista.*" A lista de compras vira uma **notinha de papel
picotada**, que é a assinatura do app: ela aparece na lista, com o total como
cupom, nos ingredientes das receitas e nos estados vazios. Cada área tem um
fundo chapado com nome de comida. Peças em `ui/components/BrandKit.kt`.

---

## Ícone do app: "A mordida"

A notinha picotada com uma mordida no canto: a lista deu tanta vontade que
alguém mordeu. Fundo ameixa chapado, notinha em papel de pão e migalhas de gema.

**Arquivos-fonte** (nesta pasta `brand/`): `app_icon.svg` (fonte da verdade,
tela de 108 dp) e `app_icon.png` (1024 px). A loja usa `store/icon-512.png`,
enquadrado na área visível de 72 dp. Os arquivos `logo.*` são de um logo antigo,
**aposentado**.

| Recurso Android | O que é |
|-----------------|---------|
| `res/drawable/ic_launcher_foreground.xml` | A notinha: frente do ícone e da **splash** |
| `res/drawable/ic_launcher_background.xml` | Fundo do ícone: ameixa `#4A2C6E` |
| `res/drawable/ic_launcher_monochrome.xml` | Ícone temático do Android 13+ (linhas são furos) |
| `res/mipmap-anydpi-v26/ic_launcher*.xml` | Junta as camadas no **ícone adaptativo** |

> Mantenha o desenho dentro do círculo seguro de 66 dp.

### Abertura animada: "Escreve e morde"

Ao abrir o app, a notinha aparece em branco, as três linhas são escritas uma a
uma e vem o "nhac": o pedaço do canto se solta e cai, a notinha balança e as
migalhas de gema pulam. O último quadro é exatamente o ícone. Em seguida o ícone
cresce e some enquanto a Lista se abre num círculo a partir do centro. Total de
cerca de 1,1 s. Prévia aprovada pelo Dany em 02/12/2026.

| Onde | O que faz |
|------|-----------|
| `res/drawable/avd_abertura.xml` | O ícone animado (0,78 s). A notinha tem duas peças: o corpo, que já é o contorno mordido do ícone, e o pedaço do canto, que some. Para mudar o desenho do ícone, mude aqui também |
| `res/values-v31/themes.xml` | Liga o ícone animado na abertura do Android 12+ |
| `res/values/themes.xml` | Android 8 a 11: ícone parado |
| `MainActivity.animarSaidaDaAbertura` | A saída: espera o ícone terminar, o ícone cresce e some, e a Lista abre em círculo |

Com as animações desligadas no celular (acessibilidade), a abertura sai direto, sem movimento.

---

## Sabores

Definidos em `app/src/main/java/com/listinha/app/ui/theme/Color.kt`. Desde a
paleta 3.0 (dezembro de 2026) são **pastel retrô**, com cara de embalagem antiga:
cada área tem uma **dupla de contraste**, um fundo pastel chapado e uma tinta
funda no título. No tema escuro a dupla se inverte: o fundo fica profundo e o
pastel vira o título. Troque de sabor com `AreaTheme`.

| Dupla | Área | Claro: fundo · título | Escuro: fundo · título |
|-------|------|-----------------------|------------------------|
| Gema e ameixa | Lista | `#F6E2A6` · `#4A2C6E` | `#251A36` · `#F6E2A6` |
| Pistache e abóbora | Modo compra | `#D9E6B8` · `#8F3A12` | `#2B1B0E` · `#D9E6B8` |
| Anil e tomate | Receitas | `#CADCEC` · `#B0302A` | `#321518` · `#CADCEC` |
| Pêssego e marinho | Nova receita | `#F6D5BC` · `#1F3A5F` | `#142238` · `#F6D5BC` |
| Goiaba e petróleo | Boas-vindas e Perfil | `#F4CBC6` · `#1D4B4F` | `#123033` · `#F4CBC6` |
| Cacau e damasco | Modo cozinhar (sempre escuro) | `#231B1A` · `#F2B98A` | igual |

Papel de pão (a notinha): `#FBF3E0` no claro e `#2C2530` no escuro. Ameixa
`#4A2C6E` é a tinta da marca; no escuro ela vira gema. O contraste de todas as
duplas é conferido por `tests/android/contraste.py`.

A paleta anterior (2.0: manteiga, pistache, morango, mirtilo, açaí e noite)
ficou no histórico do Git.

---

## Fontes (Google Fonts, licença OFL)

Arquivos fixos por peso em `res/font/`, configurados em `ui/theme/Type.kt`.

| Fonte | Uso |
|-------|-----|
| **Fraunces** | Títulos, com uma palavra em itálico (`*palavra*` nos textos). Gerada com opsz 144, SOFT 100 e WONK 1; licença em `OFL-Fraunces.txt` |
| **Fredoka** | A marca "Listinha", o total e o timer |
| **Nunito** | Corpo e interface |

---

## Ícones (todos em `res/drawable/`, estilo linha/minimalista, sem emojis)

| Ícone | Onde é usado |
|-------|--------------|
| `ic_cart` | Botão "Comprar" (modo de compra) |
| `ic_google` | Botão "Continuar com Google" |
| `ic_lock` | Linha "entrar é rápido e seguro" (login) |
| `ic_add` / `ic_remove` | Seletor de quantidade, "adicionar", "definir orçamento" |
| `ic_delete` | Apagar item / limpar histórico |
| `ic_sun` / `ic_moon` / `ic_auto` | Seletor de tema (perfil) |
| `ic_star` | Avaliar o app (perfil) |
| `ic_share` | Compartilhar o app (perfil) |
| `ic_heart` | Saudação do perfil |
| `ic_chevron_right` | Setas ">" das opções do perfil |
| `ic_list` / `ic_recipes` / `ic_person` | Navegação inferior (Lista / Receitas / Perfil) |
| `ic_recipes` | Estado vazio das Receitas |
| `ic_food_*` (12: panela, panqueca, salada, camadas, macarrão, pizza, hambúrguer, pão, bolo, bebida, café, peixe) | Miniaturas que o usuário escolhe para cada receita |
| `ic_sparkle` | Botão "Gerar receita com IA" (Premium) |
| `ic_search` | Campo de busca (Receitas) |
| `ic_back` | Voltar (detalhe da receita) |
| `ic_camera` | Adicionar foto à receita |

**Fotos da interface** (licença Pexels, uso comercial permitido, sem atribuição
obrigatória; sem rostos nem marcas):

| Arquivo em `res/drawable/` | Onde | Autor | Link |
|---|---|---|---|
| `profile_cover.jpg` | Capa do Perfil | Alena Darmel | https://www.pexels.com/photo/7223306/ |
| `welcome_burger.jpg` | Boas-vindas | Lucas Andrade | https://www.pexels.com/photo/person-holding-burgers-with-bacon-5179783/ |
| `empty_cookies.jpg` | Lista vazia | Terrance Barksdale | https://www.pexels.com/photo/round-tin-can-with-assorted-cookies-5607399/ |
| `empty_strawberry.jpg` | Receitas vazias | Alesia Talkachova | https://www.pexels.com/photo/shallow-focus-of-chocolate-covered-strawberry-7619935/ |

## Vitrine de telas (só em desenvolvimento)

`app/src/debug/.../PreviewActivity.kt` mostra as telas com dados falsos, sem
Firebase e sem conta. Não entra na versão da loja.

```bash
adb shell am start -n com.danyks.listinha/com.listinha.app.debug.PreviewActivity --es tela lista --es tema claro
```

Telas: `boasvindas`, `lista`, `vazia`, `compra`, `receitas`, `semreceitas`,
`detalhe`, `nova`, `colada`, `cozinhar`, `perfil`. Temas: `claro`, `escuro`.
