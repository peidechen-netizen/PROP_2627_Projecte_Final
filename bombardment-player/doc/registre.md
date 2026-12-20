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

## 2026-12-10 · tag `v1.1-Implementacio de la heuristica 1.1`

- **Què s'ha fet:** Implementacio de una heuristica en base a les fiches enemiges i propies dins del rang d'explocio y posicio de les fiches fins a la meta
(tant les posicions de les fiches del rival com propies), lo de les rutes es per detectar peces enemiges a prop de la meta i eliminar les, i les peces del jugador evitar que exploti tan a habit si esta aprop de la meta;
- **Proves:** challenge profe1 vs MyPlayer, 20 partides, obertures 10 obertures, prova-10-8x8.txt, 200 ms/jugada. (X4)
- **Resultat:** 20% ± 9,2 · profunditat mitjana 288.61 vs 5.20 · incidències: versio sense rutes.  
    30.0% ± 10.5  · profunditat mitjana 442.75 vs 5.11 · incidències: versio amb doble rutes.  
    30.0% ± 10.5  · profunditat mitjana 726.90 vs 5.24 · incidències: versio amb ruta negativa.  
    25.0% ± 9.9  · profunditat mitjana 1088.28 vs 4.98 · incidències: versio ruta positiva.  
- **Fitxers:** `ruta negativa-20261211-122845.csv ruta`, `negativa-20261211-122845.html`, `ruta positiva-20261211-121947.csv`, `ruta positiva-20261211-121947.html`,
 `sense ruta-20261211-121001.csv`, `sense ruta-20261211-121001.html `, `doble ruta-20261211-121518.html` i `doble ruta-20261211-121518.csv`
- **Conclusió:** sembla que amb la implementacio de les rutes a la heuristica te una mica de efecte favorable als resultat, com podem veure la diferencuia entre la 
heuristica sense rutes, el cual es molt semblant a la heuristica simple (per defecte), i la heuristica amb rutes tots 3 tenen millor rendiment que el de sense rutes.

## 2026-12-20 · tag `v1.2. Millora de la Heuristica`

- **Què s'ha fet:** Implementacio de Zobrist Hashing v1.1 (sin tabla de dispercion) i ordenacio de la llista de moviments per la poda, 
millora de la huristica, implementata la amnaza del radide la explocio, major penalizacio per les amenazas inmediata, 
implementacio de la evaluacion de movimient disponibles i puntuacio adicional si esta mes aprop de la meta
- **Proves:** challenge profe1 vs MyPlayer, 20 partides, obertures 10 obertures, prova-10-8x8.txt, 200 ms/jugada. (X2)
- **Resultat:** 40% ±11,2 · profunditat mitjana 114.68 vs 5.06 · incidències: versio 260.  
    15.0% ± 8.2  · profunditat mitjana 131 vs 4.98 · incidències: versio 100.  
- **Fitxers:** `(260, 35, 220, 95, 45, 30, 30, 8)-20261220-223905.html`, `260, 35, 220, 95, 45, 30, 30, 8)-20261220-223905.csv`,
`(100, 30, 200, 50, 25, 100, 100, 5)-20261220-222839.html` i `(100, 30, 200, 50, 25, 100, 100, 5)-20261220-222839.csv`
- **Conclusió:** En aquesta versio hem implemtat zobrist hash pero sense la tabla de dispercio asi que no lo hem provat, pero hem implemntat una 
funcio que fa la ordenacio de la de la llista de moviments tot i que aumenta el temps de l'execucio pero ha aumentat el % de la poda 
(com no podem veura la profundidtat, no sabem amb claretat si es una millora o un lastre). La millora de la Heuristica si que ha proporcionat una millora notable amb 
  40% ±11,2 pero encara no hem trobat uns parametes que trobi el millor resultat, el millor resultat que tenim fins ara es el de 260. 