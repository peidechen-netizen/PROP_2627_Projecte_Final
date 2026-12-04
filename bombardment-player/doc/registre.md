# Registre d'experiments

Una entrada per etapa, en ordre cronològic. Cada entrada té data, tag de GitHub, què s'ha fet,
quines proves s'han fet i amb quin resultat, i els fitxers que ho avalen (a `../experiments/`).
Vegeu el README del projecte (apartat "Registre d'experiments") per al detall.

## 2026-12-04 · tag `v0.1-Implementacio MiniMax-IDS amb Heuristica simple (Per defecte)`

- **Què s'ha fet:** Implementacio de la mimimax-IDS amb poda alfa beta amb la heuristica simple (per defecte), el que connta peces de la taula.
- **Proves:** challenge profe1 vs MyPlayer, 20 partides, obertures 10 obertures, prova-10-8x8.txt, 200 ms/jugada.
- **Resultat:** 20% ± 9,2 · profunditat mitjana 335,5 vs 5.21 · incidències: cap.
- **Fitxers:** `minimax-20261204-121608.htlm` i `minimax-20261204-121608.csv`.
- **Conclusió:** tot i que les proditat siguin molt altes aparentment son correctes i no representen ningun error, 
son acausa de: no posar un limit de profunditat maxima, cada iteracio completat incrementa la profunditat i deixem que el minimax continui corrent fins 
que acabi el temporitzador (200ms). Pero per els altres aspectes el minimax no hi ha problemes, pero per fer prova de la poda caldria ordenar la list de moviments.

