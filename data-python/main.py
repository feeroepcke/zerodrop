"""Job de dados ZeroDrop: importa a base, treina o modelo e grava clientes, scores e acao_catalogo no banco.

Gerado a partir de zerodrop_dados_modelo.ipynb. Configuração por variáveis de ambiente:
CSV_PATH, DATABASE_URL, METRICAS_PATH.
"""

# # ZeroDrop: dados, modelo e fila por receita em risco (v2)
# Base: **IBM Telco Customer Churn**. Fluxo: carregar, limpar, separar treino/teste, treinar, medir no teste, gerar fatores, calcular receita em risco e lucro esperado, classificar em filas e gravar no banco.
# 
# **Configuração (variáveis de ambiente, sem segredos no repositório):**
# - `CSV_PATH`: caminho do CSV (padrão `Telco-Customer-Churn.csv`)
# - `DATABASE_URL`: ex. `postgresql+psycopg2://usuario:senha@db:5432/zerodrop` (padrão: SQLite local, só para testar)
# 
# > Os valores financeiros (margem, custos, taxas de salvamento) são **premissas editáveis**, não dados reais da Unifique.

import os, json
import numpy as np
import pandas as pd
from sqlalchemy import create_engine
from sklearn.model_selection import train_test_split
from sklearn.compose import ColumnTransformer
from sklearn.preprocessing import OneHotEncoder, StandardScaler
from sklearn.pipeline import Pipeline
from sklearn.linear_model import LogisticRegression

CSV_PATH = os.getenv("CSV_PATH", "data/Telco-Customer-Churn.csv")
DATABASE_URL = os.getenv("DATABASE_URL", "sqlite:///zerodrop_local.db")
SEED = 42
TOP_FRAC = 0.10          # os 10% de maior risco (métrica oficial)

# Variáveis do modelo. None = todas (exceto id e alvo). A proposta da equipe usa 4.
VARIAVEIS = ["Contract", "MonthlyCharges", "tenure", "TechSupport"]

# ## 1. Carregar e conhecer a base

df = pd.read_csv(CSV_PATH)
print(df.shape)
print(df["Churn"].value_counts(normalize=True))

# ## 2. Limpeza
# `TotalCharges` vem como texto e tem vazios (clientes novos); `Churn` é Yes/No. Esta versão do CSV não traz colunas que já embutem o resultado (motivo do cancelamento, churn score, CLTV); se usarem a versão em Excel da IBM, **remova essas colunas** para evitar vazamento.

df = df.drop_duplicates().copy()
assert df["customerID"].is_unique
df["TotalCharges"] = pd.to_numeric(df["TotalCharges"], errors="coerce").fillna(0.0)
df["churn"] = (df["Churn"] == "Yes").astype(int)

COLUNAS_VAZAMENTO = ["Churn Reason", "Churn Score", "CLTV", "Churn Label", "Churn Value"]
df = df.drop(columns=[c for c in COLUNAS_VAZAMENTO if c in df.columns])
print(df.isna().sum().sum(), "nulos restantes")

# ## 3. Separar treino e teste (antes de qualquer ajuste)

todas = [c for c in df.columns if c not in ("customerID", "Churn", "churn")]
usadas = VARIAVEIS or todas
X = df[usadas]
y = df["churn"]

X_train, X_test, y_train, y_test = train_test_split(
    X, y, test_size=0.2, stratify=y, random_state=SEED
)
df["conjunto"] = "treino"
df.loc[X_test.index, "conjunto"] = "teste"
print(df["conjunto"].value_counts())

# ## 4. Modelo
# Regressão logística **sem** `class_weight`: assim o score é uma probabilidade razoavelmente calibrada (necessária para calcular receita em risco). Com `class_weight='balanced'` o ranking é quase igual, mas as probabilidades ficam infladas.

num_cols = [c for c in ["tenure", "MonthlyCharges", "TotalCharges", "SeniorCitizen"] if c in usadas]
cat_cols = [c for c in usadas if c not in num_cols]

prep = ColumnTransformer([
    ("num", StandardScaler(), num_cols),
    ("cat", OneHotEncoder(handle_unknown="ignore"), cat_cols),
])
modelo = Pipeline([("prep", prep), ("clf", LogisticRegression(max_iter=1000))])
modelo.fit(X_train, y_train)

p_teste = modelo.predict_proba(X_test)[:, 1]
print("prob. média prevista no teste:", round(p_teste.mean(), 3), "| taxa real:", round(y_test.mean(), 3))

# ## 5. Medir no teste: modelo x regra simples

def metricas_topo(y_true, score, frac=TOP_FRAC):
    y_true = np.asarray(y_true); score = np.asarray(score)
    n_top = max(1, int(round(len(score) * frac)))
    idx = np.argsort(-score, kind="stable")[:n_top]
    acertos = y_true[idx].sum()
    return {"n_top": int(n_top),
            "recall_top10": float(acertos / y_true.sum()),
            "precisao_top10": float(acertos / n_top)}

# Regra simples (proxy: a base IBM não tem fatura em atraso):
# contrato mensal + pagamento por cheque eletrônico, desempate pela mensalidade
dados_regra = df.loc[X_test.index]
def score_regra(d):
    return ((d["Contract"] == "Month-to-month").astype(int) * 2
            + (d["PaymentMethod"] == "Electronic check").astype(int)
            + d["MonthlyCharges"] / df["MonthlyCharges"].max() * 0.5)

res = {"modelo": metricas_topo(y_test, p_teste),
       "regra_simples": metricas_topo(y_test, score_regra(dados_regra)),
       "taxa_churn_teste": float(y_test.mean())}
print(json.dumps(res, indent=2))

# ## 6. Fatores de risco por cliente
# Contribuição = valor transformado × coeficiente. As 3 maiores contribuições positivas viram frases simples.

FRASES = {
    "Contract_Month-to-month": "Contrato mensal (sem fidelidade)",
    "Contract_One year": "Contrato de 1 ano",
    "Contract_Two year": "Contrato de 2 anos",
    "TechSupport_No": "Sem suporte técnico contratado",
    "TechSupport_No internet service": "Sem internet contratada",
    "TechSupport_Yes": "Com suporte técnico contratado",
    "InternetService_Fiber optic": "Internet por fibra óptica",
    "PaymentMethod_Electronic check": "Pagamento por cheque eletrônico",
    "PaperlessBilling_Yes": "Fatura digital (sem papel)",
    "OnlineSecurity_No": "Sem segurança online contratada",
    "OnlineBackup_No": "Sem backup online contratado",
    "DeviceProtection_No": "Sem proteção de dispositivo",
    "StreamingTV_Yes": "Usa streaming de TV",
    "StreamingMovies_Yes": "Usa streaming de filmes",
    "Partner_No": "Sem parceiro(a) no plano",
    "Dependents_No": "Sem dependentes no plano",
    "SeniorCitizen": "Cliente idoso",
}
def frase(nome, valor_num):
    nome = nome.split("__", 1)[1]
    if nome == "tenure":
        return "Pouco tempo de casa" if valor_num < 0 else None
    if nome == "MonthlyCharges":
        return "Mensalidade acima da média" if valor_num > 0 else None
    if nome == "TotalCharges":
        return "Pouco histórico de pagamentos" if valor_num < 0 else None
    return FRASES.get(nome, nome.replace("_", ": "))

nomes = modelo.named_steps["prep"].get_feature_names_out()
coef = modelo.named_steps["clf"].coef_[0]

def fatores_cliente(linha_transf, topo=3):
    contrib = linha_transf * coef
    saida = []
    for i in np.argsort(-contrib):
        if contrib[i] <= 0 or len(saida) == topo:
            break
        txt = frase(nomes[i], linha_transf[i])
        if txt:
            saida.append({"fator": txt, "peso": round(float(contrib[i]), 3)})
    return saida

X_all = df[usadas]
Xt = modelo.named_steps["prep"].transform(X_all)
Xt = Xt.toarray() if hasattr(Xt, "toarray") else Xt
p_all = modelo.predict_proba(X_all)[:, 1]
fatores = [fatores_cliente(Xt[i]) for i in range(len(df))]

# ## 7. Camada de negócio: receita em risco, lucro esperado e filas
# ```
# receita_risco  = P(cancelamento) × margem anual do cliente
# lucro_esperado = P × margem anual × taxa de salvamento − custo de contato − (oferta paga) × custo da oferta
# oferta paga     = P × taxa de salvamento + (1 − P) × aceite indevido   (quem ia ficar também pode aceitar)
# ```
# A oferta só custa para quem aceita, a mesma lógica da simulação financeira da seção 9.
# **Todos os números abaixo são premissas para a equipe revisar.**

MARGEM = 0.60            # margem sobre a mensalidade
MESES_VALOR = 12         # valor de salvar = 12 meses de margem
RISCO_ALTO_FRAC = 0.30   # risco alto = top 30% (fila operacional; a métrica oficial segue no top 10%)
VALOR_BAIXO_PCT = 0.25   # valor baixo = abaixo do 1º quartil de margem anual

ACEITE_INDEVIDO = 0.20   # quem não ia cancelar mas aceita a oferta mesmo assim
# ação -> (custo de contato, custo da oferta, taxa de salvamento). PREMISSAS EDITÁVEIS.
CATALOGO = {
    "Migração para contrato anual com desconto": (6.0, 150.0, 0.15),
    "Ajuste de plano": (6.0, 80.0, 0.15),
    "Oferta de suporte técnico por 3 meses": (6.0, 40.0, 0.15),
    "Mensagem automática": (0.5, 0.0, 0.05),
}
# fator dominante -> ação (usa o primeiro fator, por peso, que tiver regra)
REGRAS_ACAO = [
    ("Contrato mensal", "Migração para contrato anual com desconto"),
    ("Mensalidade acima da média", "Ajuste de plano"),
    ("Sem suporte técnico", "Oferta de suporte técnico por 3 meses"),
]
ACAO_BARATA = "Mensagem automática"

def acao_para(lista):
    for f in lista:
        for trecho, acao in REGRAS_ACAO:
            if trecho in f["fator"]:
                return acao
    return ACAO_BARATA

def lucro(p, margem_anual, acao):
    contato, oferta, taxa = CATALOGO[acao]
    aceite = p * taxa + (1 - p) * ACEITE_INDEVIDO
    return p * margem_anual * taxa - contato - aceite * oferta

base = pd.DataFrame({
    "customer_id": df["customerID"].values,
    "score": np.round(p_all, 4),
    "margem_anual": np.round(df["MonthlyCharges"].values * MESES_VALOR * MARGEM, 2),
    "fatores_lista": fatores,
})
base["fator_dominante"] = [f[0]["fator"] if f else "Sem fator dominante" for f in fatores]
base["receita_risco"] = np.round(base["score"] * base["margem_anual"], 2)
base["posicao"] = base["score"].rank(method="first", ascending=False).astype(int)
base["posicao_receita"] = base["receita_risco"].rank(method="first", ascending=False).astype(int)

n_alto = int(np.ceil(len(base) * RISCO_ALTO_FRAC))
limite_valor = base["margem_anual"].quantile(VALOR_BAIXO_PCT)

acoes, lucros, filas = [], [], []
for r in base.itertuples():
    if r.posicao > n_alto:
        acoes.append("Nenhuma (monitorar)"); lucros.append(0.0); filas.append("Deixar quieto"); continue
    acao = acao_para(r.fatores_lista)
    l = lucro(r.score, r.margem_anual, acao)
    if r.margem_anual < limite_valor or l <= 0:
        acao = ACAO_BARATA
        l = lucro(r.score, r.margem_anual, acao)
        filas.append("Ação barata")
    else:
        filas.append("Agir agora")
    acoes.append(acao); lucros.append(round(float(l), 2))

base["acao_sugerida"] = acoes
base["lucro_esperado"] = lucros
base["fila"] = filas
base["fatores"] = base["fatores_lista"].apply(lambda x: json.dumps(x, ensure_ascii=False))

scores = base.drop(columns=["fatores_lista"]).sort_values("posicao")
print(scores["fila"].value_counts())

# ## 8. Duas listas lado a lado (teste reservado)
# A fila por **risco** deve capturar mais cancelamentos; a fila por **receita em risco** deve capturar mais dinheiro.

teste = base.loc[X_test.index].copy()   # mesma ordem de y_test
teste["cancelou"] = y_test.values
teste["mensalidade"] = df.loc[X_test.index, "MonthlyCharges"].values

def resumo_fila(t, coluna):
    n = int(round(len(t) * TOP_FRAC))
    topo = t.sort_values(coluna, ascending=False).head(n)
    cancel = t[t["cancelou"] == 1]
    return {
        "recall_top10": float(topo["cancelou"].sum() / t["cancelou"].sum()),
        "precisao_top10": float(topo["cancelou"].mean()),
        "mensalidade_media_topo": float(topo["mensalidade"].mean()),
        "margem_capturada_de_quem_cancelou": float(
            topo.loc[topo["cancelou"] == 1, "margem_anual"].sum() / cancel["margem_anual"].sum()),
    }

res["fila_por_risco"] = resumo_fila(teste, "score")
res["fila_por_receita_risco"] = resumo_fila(teste, "receita_risco")
print(json.dumps({k: res[k] for k in ["fila_por_risco", "fila_por_receita_risco"]}, indent=2))

# ## 9. Simulação financeira (mesma lógica do documento da equipe)
# Usa as premissas do documento e a **captura medida no teste**, em vez de captura suposta.

def simular(captura, taxa_churn, mensalidade, salvamento,
            n=10_000, frac=TOP_FRAC, margem=MARGEM, meses=MESES_VALOR,
            custo_contato=6.0, custo_oferta=150.0, aceite_indevido=0.20):
    churners = n * taxa_churn
    contatos = n * frac
    capturados = captura * churners
    salvos = capturados * salvamento
    valor = salvos * mensalidade * meses * margem
    ofertas = salvos + (contatos - capturados) * aceite_indevido
    return valor - contatos * custo_contato - ofertas * custo_oferta

taxa = res["taxa_churn_teste"]
sim = {}
for nome, chave in [("modelo (fila por risco)", "fila_por_risco"),
                    ("modelo (fila por receita)", "fila_por_receita_risco")]:
    r = res[chave]
    sim[nome] = {s: round(simular(r["recall_top10"], taxa, r["mensalidade_media_topo"], s))
                 for s in (0.05, 0.08, 0.15, 0.20)}
sim["regra simples"] = {s: round(simular(res["regra_simples"]["recall_top10"], taxa,
                                          teste["mensalidade"].mean(), s)) for s in (0.05, 0.08, 0.15, 0.20)}
res["simulacao_liquido_10mil_clientes"] = sim

# ## 10. Gravar no banco
# Tabelas: `clientes`, `scores` (com fila, fator dominante, receita em risco, lucro esperado e ação sugerida) e `acao_catalogo` (custo de contato, custo da oferta e taxa de salvamento por ação). A tabela `acoes` (registro de retenção) é da API Java.

import re

def snake(c):
    return re.sub(r'(?<=[a-z])(?=[A-Z])', '_', c).lower()

# "churn" (0/1) e "Churn" (Yes/No) saem: o resultado real fica em "cancelou"
clientes = df.drop(columns=["churn", "Churn"]).rename(columns={"customerID": "customer_id"})
clientes["cancelou"] = df["churn"].values
clientes = clientes.rename(columns=snake)   # nomes em minúsculas com underscore

catalogo = pd.DataFrame([{"acao": a, "custo_contato": c, "custo_oferta": o, "taxa_salvamento": t}
                         for a, (c, o, t) in CATALOGO.items()])

engine = create_engine(DATABASE_URL)
clientes.to_sql("clientes", engine, if_exists="replace", index=False)
scores.to_sql("scores", engine, if_exists="replace", index=False)
catalogo.to_sql("acao_catalogo", engine, if_exists="replace", index=False)

with open(os.getenv("METRICAS_PATH", "metricas_teste.json"), "w", encoding="utf-8") as f:
    json.dump(res, f, indent=2, ensure_ascii=False)
print("OK:", len(clientes), "clientes,", len(scores), "scores,", len(catalogo), "ações no catálogo")

print(json.dumps(res, indent=2, ensure_ascii=False))
