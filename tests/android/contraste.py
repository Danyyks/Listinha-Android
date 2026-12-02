def L(h):
    r,g,b=[(h>>s)&255 for s in (16,8,0)]
    f=lambda v:(v/255/12.92) if v/255<=0.03928 else (((v/255)+0.055)/1.055)**2.4
    return 0.2126*f(r)+0.7152*f(g)+0.0722*f(b)
def cr(a,b):
    la,lb=sorted((L(a),L(b)),reverse=True); return (la+0.05)/(lb+0.05)
fl={ # bg,title,titleOnPaper,secondary,text,on,soft  (paleta 3.0, pastel retrô)
'claro LISTA':(0xF6E2A6,0x4A2C6E,0x4A2C6E,0x5C4A2A,0x33204F,0xFBF3E0,0xFAEDC4),
'claro MERCADO':(0xD9E6B8,0x8F3A12,0x8F3A12,0x4A5A33,0x3B2A14,0xFBF3E0,0xEAF1D5),
'claro RECEITAS':(0xCADCEC,0xB0302A,0xB0302A,0x3E5670,0x1E2F45,0xFBF3E0,0xE2ECF5),
'claro NOVA':(0xF6D5BC,0x1F3A5F,0x1F3A5F,0x6A4A35,0x1F3A5F,0xFBF3E0,0xFBE6D6),
'claro PERFIL':(0xF4CBC6,0x1D4B4F,0x1D4B4F,0x6B3F3F,0x2A3B3C,0xFBF3E0,0xF9E0DC),
'COZINHAR':(0x231B1A,0xF2B98A,0xF2B98A,0xCDBFAE,0xF1E6D6,0x231B1A,0x3C302C),
'esc LISTA':(0x251A36,0xF6E2A6,0xF6E2A6,0xCDBFDD,0xFBF0D2,0x251A36,0x382A4F),
'esc MERCADO':(0x2B1B0E,0xD9E6B8,0xD9E6B8,0xD2C2A8,0xEEF3DD,0x2B1B0E,0x42301E),
'esc RECEITAS':(0x321518,0xCADCEC,0xCADCEC,0xE0BDBA,0xF6E6E4,0x321518,0x4A2327),
'esc NOVA':(0x142238,0xF6D5BC,0xF6D5BC,0xB4C1D4,0xF3E9DF,0x142238,0x213453),
'esc PERFIL':(0x123033,0xF4CBC6,0xF4CBC6,0xB5CFCC,0xEEE6DF,0x123033,0x1E4549),
}
print("fundo x titulo / secundario / texto  |  (titulo sobre a 'soft')")
for k,(bg,ti,tp,se,tx,on,so) in fl.items():
    print(f"{k:14} titulo {cr(bg,ti):5.2f}  sec {cr(bg,se):5.2f}  texto {cr(bg,tx):5.2f}  titulo/soft {cr(so,ti):5.2f}  texto/soft {cr(so,tx):5.2f}")
P={'claro':(0xFBF3E0,0x2E2430,0x6C6070,0xA8322A,0x3C6A2E,0xA8322A,0x4A2C6E),'escuro':(0x2C2530,0xF2E9DA,0xBFB3C2,0xF0B3AA,0xB5DCA2,0xF5B0A6,0xF6E2A6)}
for k,(pa,ink,mu,da,ok,bad,br) in P.items():
    print(k,'papel: ink',round(cr(pa,ink),2),'muted',round(cr(pa,mu),2),'ok',round(cr(pa,ok),2),'bad',round(cr(pa,bad),2),'brand',round(cr(pa,br),2))
# titleOnPaper de cada sabor claro sobre papel claro
for k in ('claro LISTA','claro MERCADO','claro RECEITAS','claro NOVA','claro PERFIL'):
    print(k,'titleOnPaper/paper',round(cr(0xFBF3E0,fl[k][2]),2),'botao: on/bg',round(cr(fl[k][0],fl[k][5]),2))
print('botao + branco sobre #A58B7B?')
