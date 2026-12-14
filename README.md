# PokéDex

Práctica de interfaces móviles: consulta los primeros 151 Pokémon.

## Investigación
- **Fuente de datos:** [PokeAPI](https://pokeapi.co), API REST pública que responde en JSON.
- **Jetpack Compose:** interfaz declarativa; la pantalla se redibuja cuando cambia el estado.
- **Material 3 y Material You:** componentes actuales y color dinámico según el fondo de pantalla (Android 12+).

## Arquitectura (MVVM)
```mermaid
flowchart LR
  UI[Compose] -->|eventos| VM[PokeViewModel]
  VM -->|estado| UI
  VM --> R[PokeRepository]
  R --> C[(Caché JSON)]
  R --> API[PokeAPI]
```

## Bocetos
Idea inicial: buscador y filtro arriba, Pokémon en cuadrícula y detalle en un panel inferior.

![Bocetos](docs/bocetos.svg)

## Wireframes
```
 Lista                      Detalle
+----------------------+   +----------------------+
| PokéDex              |   |   (lista atenuada)   |
| [ Nombre o número  ] |   +----------------------+
| [ Tipo           v ] |   |       [imagen]       |
| +--------+ +-------+ |   |      #N nombre       |
| | imagen | | imagen| |   |      Tipo: ...       |
| | #N nom | | #N nom| |   |  Altura y peso       |
| +--------+ +-------+ |   +----------------------+
+----------------------+
```

## Mockups
![Mockups](docs/mockups.svg)

## Capturas de la implementación
_Pendiente: claro, oscuro, color dinámico, búsqueda, filtro y detalle._

## Propuestas de mejora implementadas
1. **Interfaz:** cuadrícula adaptable, modo oscuro y color dinámico.
2. **Búsqueda y spinner:** filtra por nombre o número y por tipo; los tipos se obtienen de la API.
3. **Caché y actualización:** datos guardados 24 h, uso sin conexión de lo ya consultado y actualización de la lista al deslizar.

## Cómo ejecutar
Abrir en Android Studio, sincronizar Gradle y ejecutar (Android 7.0 o superior).
