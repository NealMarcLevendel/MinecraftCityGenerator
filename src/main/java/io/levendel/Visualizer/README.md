# io.levendel.Visualizer

A standalone desktop tool for looking at the city generator's output on sample terrain. It is a development aid and is not part of the Minecraft mod at runtime.

## Status (2026-11-29)

`io.levendel.Core` now builds a lattice (`Lattice`, `LatticeProvider`) instead of running a step-by-step street-growing simulation. The Visualizer creates a lattice and a lattice provider over the sample terrain, calls `build()`, and draws the nodes and connections. `LatticeProvider.build()` is still an empty stub in Core, so the lattice view currently shows terrain only (0 nodes). `Core.Node` was made public so the Visualizer can read the lattice.

## Running

```bash
./gradlew runVis
```

The **Simulation** dropdown switches between:
- **Lattice (Core):** a `Lattice` built once by `LatticeProvider.build()`. Step does nothing here.
- **Sample simulation:** a self-contained step-by-step street-growing reference.

**Controls:**
- **Step** (or Enter) advances one step; **Step ×10** advances ten.
- **Play/Pause** steps continuously.
- **Reset** rebuilds on the same terrain with a new seed.
- **Nodes** and **Contours** toggle those layers.

**What's on screen:**
- **Blue dots:** agents (sample simulation only).
- **Red dots:** junctions (nodes with three or more connections).
- **Orange:** edges added in the most recent step.
- **Hovering** shows the coordinates and height under the mouse.

To render an image without opening a window:

```bash
java -Djava.awt.headless=true -cp <classes> io.levendel.Visualizer.CityVisualizer --snapshot out.png 80 lattice   # or: sample
```

## AI usage disclosure

Most of the code in this package was written with AI assistance. The rest of the project (`io.levendel.Core`, `io.levendel.Minecraft`, and the build files) is not covered by this disclosure.

| File | Authorship |
|---|---|
| `CityVisualizer.java` | Rewritten by Claude (Anthropic, Claude Opus 5.5), Nov 2026. It replaced a smaller human-written version that opened a window showing only the terrain. Replaced 2026-11-29 by Claude (Anthropic, Claude Sonnet 5.5) to drive the Core lattice. |
| `CityPanel.java` | Written by Claude (Anthropic, Claude Opus 5.5), Nov 2026; `StreetNode` renamed to `Node` 2026-11-29. |
| `StreetSimulation.java` | Written by Claude (Anthropic, Claude Opus 5.5), Nov 2026; moved to `Node` and given `getLastError()` 2026-11-29. |
| `LatticeSimulation.java` | Written by Claude (Anthropic, Claude Sonnet 5.5), 2026-11-29. |
| `StreetGrowerSimulation.java` | Written by Claude (Anthropic, Claude Opus 5.5), Nov 2026; updated 2026-11-14 to pass a `StreetCullerProvider`. Currently commented out. |
| `ConstantStreetAttractor.java` | Written by Claude (Anthropic, Claude Opus 5.5), Nov 2026, at the author's request; updated for the elevation argument on 2026-11-14. Currently commented out. |
| `SampleStreetSimulation.java` | Written by Claude (Anthropic, Claude Opus 5.5), Nov 2026. It follows the design of the author's former `StreetGrower`; its attractors were given an elevation argument on 2026-11-14 to mirror Core. |
| `SampleElevationProvider.java` | Generated with ChatGPT (OpenAI), as noted in the file. |
| `ElevationPanel.java` | Predates the Claude work. Its authorship is not recorded here. |
| `CLAUDE.md`, `README.md` | Written by Claude (Anthropic, Claude Opus 5.5), Nov 2026; revised 2026-11-29 by Claude (Anthropic, Claude Sonnet 5.5) to reflect the Core lattice rewrite. |

The human author directed the work: what to build, the limits on what could be changed, and the simulation design these files follow. They reviewed the AI-written code before committing it. Claude worked only inside this package. It explained fixes needed in `io.levendel.Core` but left those changes to the author.
