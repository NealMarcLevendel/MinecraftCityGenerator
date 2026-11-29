# CLAUDE.md — io.levendel.Visualizer

Guidance for AI assistants working in this package.

## Scope rule

- **Only edit files inside `src/main/java/io/levendel/Visualizer/`.** Anything in this package may be changed freely.
- **Do not edit anything outside it** (`io.levendel.Core`, `io.levendel.Minecraft`, `build.gradle`, `gradle.properties`, …) unless the user explicitly asks. When something outside is broken or missing, explain the fix and let the user make it.
- When you add, rewrite or substantially change a file here, update the AI-usage table in `README.md`.

## What this package is

A standalone Swing tool (no Minecraft needed) for looking at the city generator's output on sample terrain. Originally it stepped the street-growing simulation (agents, street nodes, connections); Core has since moved to a lattice design (see below), so the street-growing parts are currently parked.

### Status (as of 2026-11-29)

The Visualizer is retargeted at Core's lattice design and builds against `Core` + this package. `Core.Node` was made `public` (at the author's request) so the Visualizer can read the lattice.

| File | Role |
|---|---|
| `CityVisualizer.java` | Entry point (`main`). Window, toolbar (simulation dropdown, Step, Step ×10, Play/Pause, Reset, Nodes/Contours toggles), status bar. Also `--snapshot` headless mode (`lattice` or `sample`). |
| `CityPanel.java` | Rendering: cached terrain image (colour by height + hillshade + contours), edges, nodes (junctions = degree ≥ 3 in red), agents (blue), last step's edges (orange), mouse-hover readout. |
| `StreetSimulation.java` | Interface the panel draws from: `step()`, `getElevation()`, `getConnections()`, `getAgentHeads()`, `getLastStepEdges()`, `getStepCount()`, `getLastError()` (default null). Uses `Core.Node`. |
| `LatticeSimulation.java` | Adapter for Core: creates a `Lattice`, a `LatticeProvider` (over the given `Elevation`, `minBlockSize` 6.0), calls `build()` once, and snapshots the lattice's nodes and connections. `step()` does nothing; no agents. Exceptions from `build()` go to `getLastError()`. |
| `SampleStreetSimulation.java` | Self-contained step-by-step reference simulation (relative-angle proposals, slope/straightness/spacing/bounds attractors, snapping to junctions, branching), now on `Core.Node`. It no longer mirrors anything in Core. |
| `SampleElevationProvider.java` | Perlin-noise terrain for testing. |
| `ElevationPanel.java` | Older terrain-only panel. Not used by `CityVisualizer`. |
| `StreetGrowerSimulation.java`, `ConstantStreetAttractor.java` | Entirely commented out; they adapted the removed `StreetGrower`. Safe to delete. |

**`LatticeProvider.build()` is currently an empty stub in Core**, so the Lattice mode shows terrain only and "0 nodes". It will fill in once `build()` adds nodes and connections.

## Core's current design (as of 2026-11-29)

All in `io.levendel.Core`:

- **`Elevation`** — unchanged. Height grid `int[][]` with `offsetX/offsetZ`. `get/set(x, z)` use array-relative coordinates; `getWithOffset/setWithOffset` use world coordinates. Out-of-range access throws `IndexOutOfBoundsException`. `getWidth()`, `getHeight()`, `getData()`.
- **`ElevationProvider`** — unchanged. `Elevation provide()`. Implemented by `Minecraft.MinecraftElevationProvider` and `Visualizer.SampleElevationProvider`.
- **`Node`** — `record Node(double x, double z)`. **Package-private** (no `public`), so nothing outside `io.levendel.Core` can name it. Replaces `StreetNode`.
- **`Lattice`** — an undirected graph of `Node`s: `Map<Node, Set<Node>>`. `getConnections(node)` (creates an empty set if the node is new, so reading mutates), `setConnection(a, b)` (symmetric; ignores `a == b`), `getNodes()` (the live key set). The map field is package-private. Replaces `StreetMap`.
- **`LatticeProvider`** — holds a `Lattice`, the `Elevation` (obtained from an `ElevationProvider` in the constructor), `minBlockSize`, and the elevation's `width`/`height`. `build()` is an **empty stub**: nothing populates the lattice yet. Note the constructor takes a `Lattice` instance rather than creating one.
- **`Color`** — unchanged utility class (not used by the Visualizer).

So the move is from "agents grow streets step by step" to "a provider builds a lattice over the terrain". There is no step-by-step process, agents, attractors or cullers in Core any more, and no public node type.

### Consequences for this package

- `Node` is public now. `Lattice`'s `nodes` map is still package-private; use `getNodes()` / `getConnections()`.
- `Lattice.getConnections` creates an empty entry for unknown nodes, so `LatticeSimulation` copies the data once after `build()`.
- Core builds in one go, so Step/Play only affect the sample simulation. If the toolbar should change for lattice mode (e.g. Build instead of Step), that is a future change.

## Conventions

- Node coordinates are **array-relative** (0..width-1, 0..height-1), matching `Elevation.get(x, z)`. Use `elevation.offsetX/offsetZ` only for world coordinates.
- Node coordinates are `double`s; round and clamp before calling `Elevation.get` (see `SampleStreetSimulation.heightAt`).
- The panel must only depend on `StreetSimulation`, never on Core's builders directly. New data sources go behind that interface and get an entry in `CityVisualizer.Mode`.
- Keep drawing code from mutating state. `Lattice.getConnections` creates entries when asked about an unknown node, so copy the data out before drawing instead of calling it from the paint code.
- The project targets Java 17 (`--release 17`). Records, switch expressions and `instanceof` patterns are fine.

## Running



```bash
./gradlew runVis
```

Without Gradle (only needs Core + this package):

```bash
javac --release 17 -d build/vis $(find src/main/java/io/levendel/Core src/main/java/io/levendel/Visualizer -name '*.java')
java -cp build/vis io.levendel.Visualizer.CityVisualizer
```

Headless check, for verifying changes without a display:

```bash
java -Djava.awt.headless=true -cp build/vis io.levendel.Visualizer.CityVisualizer --snapshot out.png 80 lattice   # or: sample
```

It prints a status line and writes the PNG. Look at the image after changes to rendering or simulation code.

## History: the old Core (until about 2026-11-14)

For context when reading older code or comments: Core used to contain `StreetGrower(Elevation, WeightedStreetAttractorProvider, StreetCullerProvider, List<Proposal>, int, StreetMap, int)`, `StreetMap`, `StreetNode`, `Proposal`, `StreetAttractor` / `StreetCuller` interfaces with Hardcoded providers, and `AngleStreetAttractor`. `SampleStreetSimulation` mirrors that design (relative-angle proposals, slope/straightness/spacing/bounds attractors, snapping to junctions, branching). The old `StreetGrower.cull` had swapped arguments and an inverted test; that is moot now that the class is gone.
