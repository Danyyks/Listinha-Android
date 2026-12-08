"""
traduzir.py  —  gera os HTML dos prints em inglês (en-US) a partir dos de português.

As fotos continuam vindo de ../../src/img; as telas do app em inglês ficam em en/src/img.
Uso (na raiz do repositório):
    python store/screenshots/en/traduzir.py
    python store/screenshots/make_prints.py store/screenshots/en/src store/screenshots/en
"""
import pathlib
import re

AQUI = pathlib.Path(__file__).resolve().parent
PT = AQUI.parent / "src"
EN = AQUI / "src"

I = '<span style="font-style: italic">'
TROCAS = {
    "01_capa.html": [
        (f"Deu vontade?<br>Virou {I}lista.</span>", f"Craving it?<br>Now it’s a {I}list.</span>"),
        ("font-size: 74px", "font-size: 66px"),
        ("Pão brioche", "Brioche bun"), ("Carne moída", "Ground beef"),
        ("Duas mãos erguem um hambúrguer alto contra o céu azul", "Two hands holding up a tall burger against a blue sky"),
    ],
    "02_vontade.html": [
        (f"Receitas que<br>dão {I}vontade</span><br>de salvar", f"Recipes you’ll<br>{I}want</span> to<br>save"),
        ("Pra quando bate a vontade de…", "For when you’re craving…"),
        ("cookie às 2 da manhã", "a cookie at 2 a.m."),
        ("Só precisa de…", "All it takes is…"),
        ("2 ingredientes, e ainda rende foto", "2 ingredients, still photo-worthy"),
        ("O segredo pra impressionar é…", "The secret to impressing is…"),
        ("carbonara em 20 min", "carbonara in 20 min"),
        ("Cookies com gotas de chocolate", "Chocolate chip cookies"),
        ("Mão segurando uma casquinha de sorvete com duas bolas", "Hand holding a two-scoop ice cream cone"),
        ("Carbonara cremosa em prato listrado de azul", "Creamy carbonara on a blue striped plate"),
    ],
    "03_feed.html": [
        ('Igual ao seu feed.<br>Só que <span class="i">dá pra</span><br><span class="i">comer.</span>',
         'Just like your feed.<br>Except <span class="i">you can</span><br><span class="i">eat it.</span>'),
        ('<span style="font-size:14px">receitas</span><span style="font-size:23px;margin-top:3px">rápidas</span>',
         '<span style="font-size:15px">quick</span><span style="font-size:22px;margin-top:3px">recipes</span>'),
        # O título em inglês ocupa duas linhas e desce o botão "+": o selo sobe para não cobrir.
        ("right:8px;top:232px;width:104px", "right:8px;top:186px;width:104px"),
    ],
    "04_so_o_que_falta.html": [
        ('Só o que falta<br>vai pra <span class="i">lista</span>', 'Only what’s missing<br>goes on the <span class="i">list</span>'),
        ("font-size:62px;letter-spacing:-1.9px", "font-size:56px;letter-spacing:-1.7px"),
        (">sua lista<", ">your list<"),
        ("</span>Espaguete<", "</span>Spaghetti<"), ("</span>Gemas<", "</span>Egg yolks<"), ("</span>Pimenta<", "</span>Black pepper<"),
        # Em inglês o botão "Add 3 to list" começa mais à esquerda (o "Cook" é mais curto).
        ("left:30px;top:968px;width:385px", "left:8px;top:968px;width:431px"),
        ("width:638.9px;left:-229px", "width:638.9px;left:-183.4px"),
    ],
    "05_um_por_linha.html": [
        ('Escreveu,<br><span class="i">organizou.</span>', 'You write it.<br><span class="i">We sort it.</span>'),
        ('<span style="font-size:14px">do seu</span><span style="font-size:25px;margin-top:3px">jeito</span>',
         '<span style="font-size:15px">your</span><span style="font-size:27px;margin-top:3px">way</span>'),
        ("categorias<br>sozinhas", "auto<br>categories"),
    ],
    "06_mao_na_massa.html": [
        ('Mão na massa,<br>tela <span class="i">acesa</span>', 'Messy hands,<br>screen <span class="i">stays on</span>'),
        ("font-size:68px;letter-spacing:-2px", "font-size:62px;letter-spacing:-1.8px"),
    ],
    "07_orcamento.html": [
        ('Compre sem<br><span class="i">estourar</span> a grana', 'Shop without<br><span class="i">blowing</span> the budget'),
        ("Total da lista", "List total"), (">R$ 98,10<", ">$98.10<"),
        ("Orçamento: R$ 150,00", "Budget: $150.00"), ("Restante: R$ 51,90", "Left: $51.90"),
    ],
    "feature-graphic.html": [
        (f"Deu vontade?<br>Virou {I}lista.</span>", f"Craving it?<br>Now it’s a {I}list.</span>"),
        ("font-size: 86px", "font-size: 78px"),
        ("Garfo erguendo lasanha com queijo derretido sobre fundo roxo", "Fork lifting lasagna with melted cheese on a purple background"),
    ],
}


def main() -> None:
    EN.mkdir(parents=True, exist_ok=True)
    for nome, trocas in TROCAS.items():
        html = (PT / nome).read_text(encoding="utf-8")
        for antes, depois in trocas:
            if antes not in html:
                raise SystemExit(f"{nome}: não achei {antes!r}")
            html = html.replace(antes, depois)
        html = html.replace('lang="pt-BR"', 'lang="en"')
        # Fotos vêm da pasta em português; telas do app, da pasta em inglês.
        html = re.sub(r'src="img/(?!tela_)', 'src="../../src/img/', html)
        (EN / nome).write_text(html, encoding="utf-8")
        print("ok", nome)


if __name__ == "__main__":
    main()
