# NegativeUtils

**NegativeUtils** es un mod de utilidades para **Minecraft 1.20.1 con Forge**, pensado principalmente para servidores, eventos, mapas personalizados y proyectos de **Negative Studios**.

El mod reúne herramientas de administración, creación de recorridos, puntos de referencia, automatización mediante redstone, cuentas regresivas y funciones relacionadas con Discord.

## Características

### Waypoints

Permite crear puntos de referencia personalizados dentro del mundo.

Con la **Varita de Waypoints**:

- Clic derecho sobre un bloque: crea un waypoint y abre su configuración.
- Puedes asignarle nombre y color.
- Clic izquierdo sobre un waypoint: lo elimina.
- Los waypoints se guardan en el servidor y se sincronizan con los jugadores.
- Cada waypoint puede mostrarse u ocultarse individualmente.

Comandos:

```text
/negativeutils waypoints lista
/negativeutils waypoints mostrar "<nombre>"
/negativeutils waypoints ocultar "<nombre>"
/negativeutils waypoints clear
```

### Senderos

El sistema de senderos permite crear recorridos formados por puntos consecutivos, siguiendo el funcionamiento de una polilínea.

Primero puedes crear un sendero:

```text
/negativeutils senderos crear "<nombre>"
```

Después utiliza la **Varita de Senderos**:

- Clic izquierdo: marca o reinicia el punto A.
- Clic derecho: añade B, C, D y los siguientes puntos.
- Si no hay un sendero seleccionado, el primer clic izquierdo crea automáticamente uno con un nombre disponible.

Los senderos son independientes entre sí y pueden mostrarse u ocultarse individualmente.

Comandos principales:

```text
/negativeutils senderos crear "<nombre>"
/negativeutils senderos select "<nombre>"
/negativeutils senderos mostrar "<nombre>"
/negativeutils senderos ocultar "<nombre>"
/negativeutils senderos eliminar "<nombre>"
/negativeutils senderos lista
/negativeutils senderos deseleccionar
```

El comando `select` selecciona el sendero y abre su pantalla de configuración.

Desde la pantalla puedes personalizar:

- Color.
- Opacidad.

Cada sendero conserva su propia configuración y sus propios puntos.

### Rift

Rift es una entidad estática sin IA que utiliza el modelo 3D y el bucle de animación `idle` del proyecto de Blockbench.

Se puede invocar mediante:

```mcfunction
/summon negativeutils:rift
```

También está disponible el huevo generador de Rift en la pestaña creativa de NegativeUtils.

- Al tocar el hitbox del Rift, el jugador se teletransporta 100 bloques hacia arriba, tomando como referencia la posición del Rift.
- En el punto de salida aparece un segundo Rift visual, acostado y orientado hacia el suelo.
- El Rift de salida solo es decorativo y no teletransporta jugadores.
- Cada Rift funcional conserva un único Rift visual de salida, compartido entre los jugadores que utilicen ese portal.
- La variante decorativa **rift_event** utiliza el mismo modelo gigante acostado que el Rift de salida, pero es una entidad independiente y no tiene hitbox funcional, teletransporte ni efectos.
- Cada entidad `rift_event` desaparece automáticamente después de 3 minutos desde que aparece. Su temporizador se conserva al guardar y volver a cargar el mundo.

Puedes invocarla con el comando vanilla `/summon`:

```mcfunction
/summon negativeutils:rift_event ~ ~ ~
```

El ID de la entidad es `negativeutils:rift_event` y su nombre visible es `rift_event`. No tiene huevo generador; se crea mediante comandos.

La entidad no utiliza GeckoLib ni bibliotecas externas.

### Cuenta regresiva

El mod incorpora un sistema de cuenta regresiva para eventos.

El panel se abre con:

```text
/negativeutils contador
```

Solo los operadores pueden utilizarlo.

Permite establecer:

- Fecha final.
- Hora exacta.
- Texto.
- Color.
- Posición.

La cuenta puede mostrarse como:

- Bossbar.
- Actionbar.
- Scoreboard.
- Title.

Puedes controlar por comando si una cuenta regresiva aparece en pantalla sin pausarla ni reiniciar su tiempo. Usa el nombre con comillas si contiene espacios:

```text
/negativeutils contador mostrar "Nombre del contador"
/negativeutils contador ocultar "Nombre del contador"
```

También están disponibles los alias `activar` y `desactivar`:

```text
/negativeutils contador activar "Nombre del contador"
/negativeutils contador desactivar "Nombre del contador"
```

- **Mostrar / activar:** vuelve a mostrar esa cuenta regresiva a los jugadores.
- **Ocultar / desactivar:** deja de mostrarla, pero el tiempo sigue avanzando normalmente.
- Estos comandos requieren permisos de operador y no eliminan ni modifican la configuración del contador.

La cuenta utiliza una **fecha y hora final absoluta**, por lo que el tiempo continúa transcurriendo aunque el servidor permanezca apagado. Al volver a encenderlo, el mod calcula el tiempo restante usando la hora actual.

También puedes colocar una cuenta regresiva dentro del mundo como un **holograma 3D gigante**, visible para los jugadores que estén en la misma dimensión y a menos de 50 bloques de distancia. Al llegar a 50 bloques o más, deja de renderizarse. El holograma sigue la orientación de los jugadores y su posición queda guardada en los datos del mundo, por lo que se conserva al reiniciar el servidor.

Comandos:

```text
/negativeutils contador pocisionar "Nombre del contador" <x> <y> <z>
/negativeutils contador pocisionar "Nombre del contador" <x> <y> <z> "hola.png"
/negativeutils contador desposicionar "Nombre del contador"
```

- El comando se utiliza como `pocisionar`; escribe el nombre del contador entre comillas para admitir espacios.
- Puedes utilizar coordenadas absolutas o relativas con `~`.
- Si omites el nombre de imagen, se conserva la imagen que ya tenga asignada el holograma.
- `desposicionar` retira el holograma, pero no elimina ni modifica la cuenta regresiva.

#### Imagen personalizada

Puedes añadir al holograma una imagen PNG del paquete de recursos. La imagen aparece grande, con su proporción original, y la cuenta regresiva se muestra debajo. El texto personalizado del contador aparece debajo del tiempo; el nombre interno solo identifica el contador y no se dibuja en el holograma.

Cuando la cuenta regresiva llega a cero, desaparece el holograma completo, incluida la imagen. También desaparece mientras el contador esté oculto mediante los comandos `ocultar` o `desactivar`.

Coloca los archivos directamente en la carpeta `assets/contadores` del paquete de recursos. El nombre de esa carpeta es el namespace de las imágenes; no necesitas crear una carpeta `textures` ni otra subcarpeta.

Estructura de ejemplo:

```text
MiPaquete/
├── pack.mcmeta
└── assets/
    └── contadores/
        ├── hola.png
        ├── evento.png
        └── logo.png
```

Activa el paquete de recursos en cada cliente que deba visualizar el holograma. El servidor sincroniza el nombre del archivo, pero cada cliente carga la imagen desde sus propios paquetes de recursos activos.

Ejemplos:

```mcfunction
/negativeutils contador pocisionar "Evento1" 0 60 0
/negativeutils contador pocisionar "Inicio del evento" 100 70 200 "hola.png"
```

El nombre de archivo debe terminar en `.png`, utilizar minúsculas y no incluir rutas ni subcarpetas. Por ejemplo, escribe `"hola.png"`, no `"contadores/hola.png"`. Se admiten imágenes de hasta 4096 × 4096 píxeles.

Los comandos existentes `mostrar` y `ocultar` controlan también la visibilidad del holograma.

### Contadores rápidos: `contadorminus`

Este sistema crea contadores independientes sin abrir una interfaz. Solo se muestran en la bossbar y sus IDs no llevan espacios.

```text
/negativeutils contadorminus crear <id> <minutos> [comando al terminar]
/negativeutils contadorminus mostrar <id>
/negativeutils contadorminus ocultar <id>
/negativeutils contadorminus borrar <id>
```

Ejemplos:

```mcfunction
/negativeutils contadorminus crear inicio 2
/negativeutils contadorminus crear inicio 2 say El evento ha comenzado
/negativeutils contadorminus crear aviso 1 tellraw @a "Evento iniciado"
```

El último argumento es opcional. Escribe el comando directamente después de los minutos, sin envolverlo completo entre comillas. El argumento captura todo el texto restante y conserva las comillas que formen parte del comando, por lo que funciona con comandos como `tellraw` y sus mensajes JSON. También se admite el formato anterior con comillas exteriores, por ejemplo `"say El evento ha comenzado"`.

El comando se ejecuta como consola con permisos de operador, una sola vez por cada activación. Si el servidor se reinicia cuando el tiempo ya venció, el comando pendiente se ejecuta al iniciar el servidor.

- **Mostrar:** inicia o reinicia el contador desde la duración completa.
- **Ocultar:** lo oculta y reinicia su duración completa.
- **Al llegar a cero:** se oculta automáticamente y queda reiniciado para la siguiente activación. Si configuraste un comando, también se ejecuta en ese momento.
- Los contadores rápidos no abren el panel y no permiten configurar otra posición que no sea la bossbar.
- El ID debe ser único entre los contadores existentes. El tiempo permitido es de 1 a 525600 minutos.

### Bloque de tiempo

Permite retrasar una señal de redstone.

Configuración:

- Coloca el bloque.
- Haz clic derecho.
- Define el tiempo de espera.
- Conecta una señal de redstone.

Cuando recibe una activación, espera el tiempo configurado y genera el pulso de salida.

El rango permite establecer desde **0.05 segundos hasta 24 horas**. Admite valores decimales, por ejemplo `10.5` segundos. La precisión es de un tick de Minecraft (0.05 segundos); si se introduce un valor que no coincide exactamente con un tick, se redondea al tick más cercano. También se aceptan coma o punto como separador decimal.

### Bloque de secuencias

Permite ejecutar una secuencia de comandos mediante redstone.

Ejemplo:

```text
say Comienza el evento
wait 5
say Han pasado cinco segundos
```

Las líneas de comandos se ejecutan en orden y `wait` permite introducir pausas entre ellas.

Esto resulta útil para:

- Eventos.
- Cinemáticas.
- Mapas personalizados.
- Mensajes automáticos.
- Teletransportes.
- Activación de mecanismos.

### Comunicador

El **Comunicador** es un botón físico que almacena y ejecuta una secuencia de comandos. Utiliza la misma interfaz del Bloque de Secuencias, incluyendo el editor multilínea y las pausas `wait <segundos>`.

- Colócalo en una superficie como un botón de piedra. La textura de piedra es provisional.
- Un clic derecho normal ejecuta la secuencia guardada.
- Si un operador se agacha y hace clic derecho, abre el editor para modificar la secuencia.
- Los jugadores sin permisos de operador no pueden abrir el editor.
- El Comunicador no se aplasta, no cambia de estado al pulsarlo y no emite señales de redstone.
- Las secuencias se guardan en el mundo y se conservan al reiniciar el servidor.
- Puedes usar comandos normales y `wait <segundos>` para introducir pausas entre ellos.

### Bloqueo de perspectiva (F5)

Permite impedir que un jugador cambie de perspectiva y mantenerlo en primera persona.

Comandos:

```text
/negativeutils f5 disable
/negativeutils f5 enable
```

También puedes indicar jugadores con un selector:

```text
/negativeutils f5 disable <jugadores>
/negativeutils f5 enable <jugadores>
```

- **disable:** mantiene al jugador en primera persona. La tecla F5 no se bloquea ni se intercepta; si intenta cambiar la perspectiva, el mod la devuelve a primera persona.
- **enable:** vuelve a permitir el cambio de perspectiva y coloca al jugador en primera persona al aplicar el cambio.
- El estado se guarda por UUID en los datos del mundo y se restaura cuando el jugador vuelve a entrar.
- Si VFXShaderMod está controlando una cámara de hombro o una cámara fija, NegativeUtils respeta temporalmente esa cámara. El bloqueo normal vuelve a aplicarse cuando VFXShaderMod devuelve el control al jugador.

Los comandos requieren permisos de operador.

### Campo de fuerza EventOnPC

Permite asignar a uno o varios jugadores un pequeño campo de fuerza invisible de 2 bloques de radio horizontal.

Comandos:

```text
/negativeutils eventonpc <jugadores>
/negativeutils eventonpc lista
/negativeutils eventonpc quitar <jugadores>
```

- **Añadir:** incorpora los jugadores seleccionados a la lista protegida. Puedes indicar un nombre de jugador o utilizar selectores como `@a`.
- **Lista:** muestra todos los jugadores protegidos e indica si están conectados.
- **Quitar:** retira a los jugadores seleccionados de la lista.
- Los jugadores de la lista no se empujan entre sí, incluso cuando sus campos se superponen.
- Los demás jugadores reciben un empuje horizontal suave al entrar en el radio de 2 bloques. El campo también elimina la velocidad que los llevaría directamente hacia el jugador protegido, para impedir que atraviesen el límite caminando o corriendo.
- La lista se guarda por UUID en los datos del mundo y se conserva al reiniciar el servidor. Los jugadores desconectados siguen apareciendo en la lista, pero el campo solo actúa cuando están conectados.
- Los comandos requieren permisos de operador.

### Control del minimapa de Xaero

Permite ocultar o volver a mostrar el minimapa en pantalla de **Xaero's Minimap** mediante comandos. Requiere permisos de operador.

```text
/negativeutils minimap disable
/negativeutils minimap enable
```

También puedes indicar uno o varios jugadores:

```text
/negativeutils minimap disable <jugadores>
/negativeutils minimap enable <jugadores>
```

- **disable:** oculta el minimapa.
- **enable:** vuelve a mostrarlo.
- Si Xaero registra el efecto `xaerominimap:no_minimap` en el servidor, NegativeUtils lo utiliza y lo retira al habilitar el mapa.
- Si el efecto no está disponible en el servidor, NegativeUtils recurre a los códigos de control que Xaero reconoce en mensajes del servidor. En ese modo, `enable` envía el restablecimiento general de indicadores de mensajes de Xaero, por lo que también puede restablecer otras restricciones aplicadas mediante esos códigos.
- No se añade una dependencia obligatoria de Xaero: los demás sistemas de NegativeUtils siguen funcionando si el minimapa no está instalado.

La compatibilidad se ha orientado a **Xaero's Minimap 1.26.5.0 para Minecraft 1.20.1**.

### Fade out de sonidos: `/stopsoundfade`

Detiene sonidos con una atenuación lineal de **1 segundo**, en lugar de cortarlos inmediatamente como `/stopsound`. Requiere permisos de operador y admite selectores de jugadores.

```text
/stopsoundfade <jugadores>
/stopsoundfade <jugadores> *
/stopsoundfade <jugadores> <categoría>
/stopsoundfade <jugadores> <categoría> <sonido>
```

Ejemplos:

```text
/stopsoundfade @a *
/stopsoundfade @a ambient
/stopsoundfade @a block
/stopsoundfade @a * minecraft:music_disc.cat
```

- `*`: incluye todas las categorías de sonido.
- Las categorías disponibles son las de Minecraft, como `ambient`, `block`, `hostile`, `music`, `player`, `record`, `voice` y `weather`.
- El identificador de sonido es opcional y permite limitar el fade a un sonido concreto.
- La duración es fija: **1 segundo**, sin configuración adicional.

### Emotes de Discord

NegativeUtils incluye un sistema para utilizar emotes de Discord dentro del chat de Minecraft.

Comandos:

```text
/negativeutils discord token
/negativeutils discord sync
/negativeutils discord status
```

### Varita de Respawn

La **Varita de Respawn** permite enviar a un jugador a su punto de reaparición.

- Haz clic derecho sobre otro jugador.
- El mod busca su punto de reaparición.
- Si existe, lo transporta allí.
- Si no existe, utiliza el spawn principal del Overworld.
- Se genera un efecto de humo durante el transporte.

Visualmente utiliza la textura original del **palo de Minecraft**, pero mantiene un brillo de objeto encantado.

### `/yo`

El comando se mantiene como acceso rápido a una ubicación guardada.

```text
/yo
```

La ubicación se configura mediante:

```text
/momento set ubicacion <coordenadas>
```

La posición y dimensión se guardan en los datos persistentes del servidor.

### Anuncios

NegativeUtils incorpora un sistema de anuncios para comunicar información a los jugadores.

- La tecla **Ñ** abre el menú de anuncios. Puedes cambiarla desde **Opciones > Controles > NegativeUtils**.
- La lista tiene las pestañas **All**, **Sin leer** y **Leídos**. En **All**, los anuncios que todavía no has abierto aparecen primero. Sus títulos se muestran en **rojo**; después de abrir uno, su título cambia a **verde** y queda marcado como visto.
- El estado de lectura se guarda por UUID en los datos del mundo, por lo que permanece al salir y volver a entrar al servidor.
- Al seleccionar un anuncio, se abre una pantalla con su descripción completa. El botón **Volver** queda en la esquina superior izquierda.
- La administración se abre con `/negativeutils anuncios admin` y requiere permisos de operador.
- Desde el menú administrativo puedes crear, editar y eliminar anuncios.
- Cada anuncio permite configurar un título, una descripción corta para la lista y una descripción larga. El texto largo se escribe libremente en un cuadro multilínea amplio, con saltos de línea, selección, copiar/pegar y desplazamiento vertical, como en un bloc de notas.
- Los anuncios se guardan en los datos del mundo y se sincronizan con los jugadores.
- Al crear un anuncio nuevo, los jugadores conectados reciben una notificación compacta en la esquina superior derecha. Entra desde fuera de la pantalla por la derecha, permanece unos segundos alineada a ese borde y sale por la derecha.

### Persistencia y multijugador

Los sistemas importantes utilizan datos guardados del mundo y sincronización cliente-servidor.

Esto permite que:

- Los waypoints sobrevivan a reinicios.
- Los senderos sobrevivan a reinicios.
- La cuenta regresiva conserve su fecha final.
- Los jugadores que entren posteriormente reciban los datos actuales.
- Cada jugador pueda trabajar con su propia selección de sendero sin afectar la selección de los demás.

El mod está diseñado para funcionar como mod de **cliente y servidor** en servidores Forge.

### Portales decorativos

NegativeUtils incorpora cuatro bloques visuales independientes:

- **Gateway decorativo** (`negativeutils:end_gateway_decorativo`): reproduce el cubo tridimensional del End Gateway, renderizando sus caras libres en las seis direcciones. No teletransporta entidades, no genera el rayo morado y no tiene colisión física; puede seleccionarse y romperse a mano, y suelta su propio bloque. Se coloca con `/setblock ~ ~ ~ negativeutils:end_gateway_decorativo`.
- **Portal del Tiempo** (`negativeutils:portal_tiempo`): portal animado verde.
- **Portal del Alma** (`negativeutils:portal_alma`): portal animado amarillo.
- **Portal del Espacio** (`negativeutils:portal_espacio`): portal animado celeste.

Los tres portales de colores tienen su propia textura animada, orientación y modelo. No requieren marco, no producen sonidos ni partículas vanilla, no son sólidos y no teletransportan a otras dimensiones. Están disponibles en la pestaña creativa de NegativeUtils.

Para obtenerlos:

```mcfunction
/give @p negativeutils:portal_tiempo
/give @p negativeutils:portal_alma
/give @p negativeutils:portal_espacio
```

## Compatibilidad

- **Minecraft:** 1.20.1
- **Forge:** 47.4.20
- **Java:** 17

## Desarrollo

NegativeUtils forma parte de los proyectos de **Negative Studios**.

La versión actual está en desarrollo y las funciones pueden seguir ampliándose o modificándose.

**Versión:** 1.0.10
