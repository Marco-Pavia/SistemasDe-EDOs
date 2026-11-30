# RK4 Vectorial en Java: Circuito RLC Serie (Sistemas de EDOs)

Implementación en Java del método de **Runge-Kutta de 4to orden (RK4) en forma vectorial** para resolver la respuesta libre de un circuito RLC serie. La EDO de segundo orden `q'' + 0.4 q' + q = 0` se reduce a un sistema de dos EDOs de primer orden mediante variables de estado, se integra con RK4 (25 puntos) y se compara contra la solución analítica exacta mediante tablas, error absoluto y gráficas.

**Autor:** Marco Antonio Pavia Flores
**Materia:** SCC-1017 Métodos Numéricos — Actividad Tema 6.3: Sistemas de EDOs y RK4 Vectorial
**Docente:** Víctor Hugo Vásquez Herrera
**Institución:** Instituto Tecnológico Superior de Xalapa — Ingeniería en Sistemas Computacionales

## Lenguaje de programación

**Java** (JDK 8 o superior; se recomienda JDK 17 o superior). No requiere librerías externas: solo clases nativas del lenguaje.

## Estructura del proyecto

```text
SistemaDe-EDOs/
├── src/
│   └── RK4CircuitoRLC.java
├── .gitignore
└── README.md
```

| Archivo | Descripción |
|---|---|
| `RK4CircuitoRLC.java` | Única clase del proyecto. Código base completado: `evaluarSistema` (TODO 1), cálculo de `k4` (TODO 2) y actualización ponderada de `Y` (TODO 3). Incluye `sumaEscalada`, `pasoRK4`, la solución exacta `qExacta` y un `main` que imprime n, t, y1, y2, q_exacta y error absoluto. Acepta `h` y `nPuntos` como argumentos opcionales. |

La clase está en el paquete por defecto (sin `package`), por lo que se compila y ejecuta desde la raíz del proyecto.

# I. Introducción y Objetivo

**Objetivo general.** Plantear el sistema equivalente de primer orden de un circuito RLC serie, implementar RK4 vectorial y contrastar la solución numérica con la analítica.

**Objetivos específicos.**
1. Reducir `q'' + 0.4q' + q = 0` a un sistema de primer orden.
2. Completar los `// TODO` del código base de RK4 vectorial.
3. Construir la tabla comparativa y la gráfica (exacta vs. numérica).
4. Analizar el efecto del paso `h` en el error.

# II. Marco teórico

### 1. Reducción de una EDO de orden superior
Una EDO de orden *m* se convierte en un sistema de *m* ecuaciones de primer orden definiendo variables de estado `y1 = q`, `y2 = q'`. Así se obtiene `Y' = F(t, Y)` con `Y = [y1, y2]ᵀ`.

### 2. Circuito RLC serie
Por la ley de voltajes de Kirchhoff, en respuesta libre:

```text
L q'' + R q' + (1/C) q = 0   →   q'' + 0.4 q' + q = 0   (L = 1 H, R = 0.4 Ω, C = 1 F)
```

Es un sistema **subamortiguado**: `ωd = √0.96 ≈ 0.979796`. La solución exacta para q(0) = 1 C y q'(0) = 0 A es:

```text
q_exacta(t) = e^(-0.2 t) · [ cos(ωd t) + (0.2/ωd) · sin(ωd t) ]
```

### 3. Método RK4 en forma vectorial
Para `Y' = F(t, Y)` con paso `h`:

```text
k1 = F(t, Y)
k2 = F(t + h/2, Y + (h/2) k1)
k3 = F(t + h/2, Y + (h/2) k2)
k4 = F(t + h,   Y + h k3)
Y_(n+1) = Y_n + (h/6) (k1 + 2 k2 + 2 k3 + k4)
```

Cada `k` es un vector de dos componentes. El error global es O(h⁴).

# III. Desarrollo

### Actividad 1: Sistema equivalente de primer orden

1. Se despeja la derivada mayor: `q'' = -0.4 q' - q`.
2. Variables de estado: `y1(t) = q(t)` (carga) e `y2(t) = q'(t)` (corriente).
3. Sistema resultante:

```text
y1' = y2
y2' = -0.4 y2 - y1

Y(0) = [ y1(0), y2(0) ]ᵀ = [ 1.0, 0.0 ]ᵀ
```

### Actividad 2: Código completado (fragmentos clave)

```java
// TODO 1
double dy1 = y2;
double dy2 = -(R / L) * y2 - y1 / (L * C);   // = -0.4*y2 - y1

// TODO 2
double[] k4 = evaluarSistema(t + h, sumaEscalada(Y, h, k3));

// TODO 3
Ynuevo[j] = Y[j] + (h / 6.0) * (k1[j] + 2.0 * k2[j] + 2.0 * k3[j] + k4[j]);
```

Detalles de implementación:
1. `t` se calcula como `t0 + (i + 1) * h` en lugar de `t += h`, para no acumular error de redondeo.
2. La actualización de `Y` usa una copia (`Ynuevo`) y se lee siempre de los `k` ya calculados, de modo que ninguna componente se actualiza con valores a medio modificar.
3. `L`, `R` y `C` son constantes; si cambian los parámetros, el sistema se actualiza solo.

# Cómo clonar, compilar y ejecutar

### Desde la terminal

1. Clona el repositorio y entra a la carpeta:
   ```bash
   git clone https://github.com/<tu-usuario>/RK4-Circuito-RLC.git
   cd RK4-Circuito-RLC
   ```
2. Compila desde la raíz del proyecto:
   ```bash
   javac -d out src/RK4CircuitoRLC.java
   ```
3. Ejecuta el programa (argumentos opcionales: `h` y `nPuntos`; por defecto 0.2 y 25):
   ```bash
   java -cp out RK4CircuitoRLC
   java -cp out RK4CircuitoRLC 0.1 50
   java -cp out RK4CircuitoRLC 0.05 100
   ```

En Windows (CMD o PowerShell) los mismos comandos funcionan sin cambios.

### Desde IntelliJ IDEA
1. Abre la carpeta con *File → Open* y marca `src` como *Sources Root*.
2. Abre `RK4CircuitoRLC.java` y presiona ▶ junto a `main`. Para cambiar `h` o `nPuntos` usa *Run → Edit Configurations → Program arguments* (por ejemplo `0.1 50`).

# IV. Evidencias en consola

### 1. Salida en consola (h = 0.2, 25 puntos)

```text
h = 0.2   nPuntos = 25
n	 t_n	 y1 (Carga)	 y2 (Corr)	 q_exacta	 Error abs
-----------------------------------------------------------------------
0	 0.00	 1.000000	 0.000000	 1.000000	 0.00e+00
1	 0.20	 0.980589	 -0.190929	 0.980587	 2.01e-06
2	 0.40	 0.925102	 -0.359864	 0.925097	 4.46e-06
3	 0.60	 0.838436	 -0.502025	 0.838429	 7.05e-06
4	 0.80	 0.726310	 -0.614021	 0.726301	 9.49e-06
5	 1.00	 0.594978	 -0.693883	 0.594966	 1.15e-05
6	 1.20	 0.450946	 -0.741020	 0.450934	 1.29e-05
7	 1.40	 0.300711	 -0.756142	 0.300698	 1.34e-05
8	 1.60	 0.150505	 -0.741131	 0.150492	 1.31e-05
9	 1.80	 0.006080	 -0.698880	 0.006068	 1.19e-05
10	 2.00	 -0.127475	 -0.633100	 -0.127484	 9.69e-06
11	 2.20	 -0.245878	 -0.548122	 -0.245884	 6.72e-06
12	 2.40	 -0.345757	 -0.448676	 -0.345760	 3.08e-06
13	 2.60	 -0.424711	 -0.339686	 -0.424710	 1.04e-06
14	 2.80	 -0.481323	 -0.226060	 -0.481318	 5.43e-06
15	 3.00	 -0.515142	 -0.112509	 -0.515132	 9.86e-06
16	 3.20	 -0.526624	 -0.003377	 -0.526610	 1.41e-05
17	 3.40	 -0.517047	 0.097494	 -0.517029	 1.79e-05
18	 3.60	 -0.488396	 0.186875	 -0.488375	 2.11e-05
19	 3.80	 -0.443236	 0.262225	 -0.443212	 2.35e-05
20	 4.00	 -0.384566	 0.321735	 -0.384541	 2.50e-05
21	 4.20	 -0.315673	 0.364343	 -0.315647	 2.55e-05
22	 4.40	 -0.239982	 0.389717	 -0.239957	 2.49e-05
23	 4.60	 -0.160915	 0.398208	 -0.160892	 2.34e-05
24	 4.80	 -0.081762	 0.390790	 -0.081741	 2.08e-05
25	 5.00	 -0.005562	 0.368970	 -0.005544	 1.75e-05
```

### Tabla comparativa (Actividad 3)

| n | t_n | y1 (carga) | y2 (corriente) | q_exacta(t_n) | Error absoluto |
|---|---|---|---|---|---|
| 0 | 0.00 | 1.000000 | 0.000000 | 1.000000 | 0.00e+00 |
| 1 | 0.20 | 0.980589 | -0.190929 | 0.980587 | 2.01e-06 |
| 2 | 0.40 | 0.925102 | -0.359864 | 0.925097 | 4.46e-06 |
| 3 | 0.60 | 0.838436 | -0.502025 | 0.838429 | 7.05e-06 |
| 4 | 0.80 | 0.726310 | -0.614021 | 0.726301 | 9.49e-06 |
| 5 | 1.00 | 0.594978 | -0.693883 | 0.594966 | 1.15e-05 |
| 6 | 1.20 | 0.450946 | -0.741020 | 0.450934 | 1.29e-05 |
| 7 | 1.40 | 0.300711 | -0.756142 | 0.300698 | 1.34e-05 |
| 8 | 1.60 | 0.150505 | -0.741131 | 0.150492 | 1.31e-05 |
| 9 | 1.80 | 0.006080 | -0.698880 | 0.006068 | 1.19e-05 |
| 10 | 2.00 | -0.127475 | -0.633100 | -0.127484 | 9.69e-06 |
| 11 | 2.20 | -0.245878 | -0.548122 | -0.245884 | 6.72e-06 |
| 12 | 2.40 | -0.345757 | -0.448676 | -0.345760 | 3.08e-06 |
| 13 | 2.60 | -0.424711 | -0.339686 | -0.424710 | 1.04e-06 |
| 14 | 2.80 | -0.481323 | -0.226060 | -0.481318 | 5.43e-06 |
| 15 | 3.00 | -0.515142 | -0.112509 | -0.515132 | 9.86e-06 |
| 16 | 3.20 | -0.526624 | -0.003377 | -0.526610 | 1.41e-05 |
| 17 | 3.40 | -0.517047 | 0.097494 | -0.517029 | 1.79e-05 |
| 18 | 3.60 | -0.488396 | 0.186875 | -0.488375 | 2.11e-05 |
| 19 | 3.80 | -0.443236 | 0.262225 | -0.443212 | 2.35e-05 |
| 20 | 4.00 | -0.384566 | 0.321735 | -0.384541 | 2.50e-05 |
| 21 | 4.20 | -0.315673 | 0.364343 | -0.315647 | 2.55e-05 |
| 22 | 4.40 | -0.239982 | 0.389717 | -0.239957 | 2.49e-05 |
| 23 | 4.60 | -0.160915 | 0.398208 | -0.160892 | 2.34e-05 |
| 24 | 4.80 | -0.081762 | 0.390790 | -0.081741 | 2.08e-05 |
| 25 | 5.00 | -0.005562 | 0.368970 | -0.005544 | 1.75e-05 |

### Gráfica comparativa

![Gráfica comparativa](resultados/grafica_comparativa.png)

*Izquierda: q(t) exacta contra RK4 con h = 0.2, 0.1 y 0.05. Derecha: error absoluto en escala logarítmica.*

### 2. Análisis de la ejecución

Efecto de `h` en el intervalo común [0, 5] s (`java -cp out RK4CircuitoRLC <h> <nPuntos>`):

| h | Pasos | Error máximo | Error en t = 5 |
|---|---|---|---|
| 0.2 | 25 | 2.55e-05 | 1.75e-05 |
| 0.1 | 50 | 1.56e-06 | 9.76e-07 |
| 0.05 | 100 | 9.66e-08 | 5.73e-08 |

- La carga arranca en 1 C, cruza por cero cerca de t ≈ 1.8 s y alcanza un mínimo cercano a −0.527 C hacia t ≈ 3.2 s: oscila con amplitud decreciente (subamortiguado).
- Con h = 0.2 el error absoluto máximo es del orden de 10⁻⁵; con h = 0.1 baja a ≈ 1.6×10⁻⁶ y con h = 0.05 a ≈ 9.7×10⁻⁸.
- Al reducir `h` a la mitad el error máximo se divide entre ≈ 16 (2⁴), lo que confirma el orden 4 del método.
- Con 25 puntos, cada `h` cubre un intervalo distinto (5.0, 2.5 y 1.25 s), por eso la comparación se hizo con 25, 50 y 100 puntos sobre el mismo intervalo [0, 5].

# V. Preguntas breves de análisis (guía para el reporte)

1. **¿Qué representan y1 y y2?** `y1` es la carga en el capacitor (C) y `y2` es la corriente del circuito (A), `i = dq/dt`.
2. **¿Qué pasa al variar h?** El error disminuye con ≈ h⁴; a costa de más pasos (más cómputo) por unidad de tiempo.
3. **Ventajas y retos de la forma vectorial:** un mismo código sirve para cualquier sistema de *m* ecuaciones (solo cambia `evaluarSistema`); el reto es manejar bien los vectores intermedios (`Y + h/2·k`) y no mezclar componentes ya actualizadas.

# VI. Consideraciones sobre los datos

- Condiciones iniciales fijas: `q(0) = 1.0 C`, `q'(0) = 0.0 A`.
- La salida es determinista: no hay aleatoriedad, por lo que los números son idénticos en cualquier equipo.
- El formato decimal se fija con `Locale.US` (punto decimal), aunque el sistema esté en español.
- Para cambiar el problema modifica `L`, `R`, `C` y las condiciones iniciales en `RK4CircuitoRLC.java` (y la fórmula de `qExacta`, que depende de esos parámetros).

# VII. Conclusiones

RK4 vectorial resuelve con alta precisión la respuesta subamortiguada del circuito RLC: con solo 25 puntos y h = 0.2 el error máximo es ≈ 2.5×10⁻⁵. El error cae con la cuarta potencia de `h`, y la reducción a variables de estado permite aplicar el método a EDOs de cualquier orden con el mismo código.

# VIII. Reporte

El reporte formal está en `Reporte_Actividad_RK4_RLC.docx` (Times New Roman), con marco teórico, deducción del sistema, código, tabla comparativa, gráficas y conclusiones.

# IX. Repositorio

GitHub: `https://github.com/<tu-usuario>/RK4-Circuito-RLC`

# X. Fuentes consultadas

- Material de clase: *Actividad Tema 6.3 — Sistemas de EDOs y RK4 Vectorial*, SCC-1017 Métodos Numéricos, ITSX.
- Burden, R. L. y Faires, J. D. *Análisis numérico* (capítulo de problemas de valor inicial).
- Documentación de Java SE: `Math`, `System.out.printf`.
