# Intro to Cybernetics

A computational scratchpad and companion site for working through
[An Introduction to Cybernetics](https://en.wikipedia.org/wiki/An_Introduction_to_Cybernetics)
by W. Ross Ashby.

The exercise code lives in `.cljc` files, so the same functions run at a
Clojure REPL and in the browser. The site presents them as interactive pages
with diagrams and typeset math.

## Layout

```
src/intro_to_cybernetics/
  core.cljc          trajectories, kinematic graphs, orbits, basins
  layout.cljc        geometry for drawing kinematic graphs (pure, testable)
  chapter_02.cljc    transformations: closure, powers, products, kinematic graphs
  chapter_03.cljc    vector exercises, plus their descriptions for the site
  chapter_04.cljc    machines with input (S.4/1), coupling two machines (S.4/7)
  site/              the ClojureScript front end
    core.cljs        start-up and hash routing
    db.cljs          shape of re-frame's app-db
    events.cljs      event handlers (the only place app-db changes)
    subs.cljs        subscriptions (everything the views read)
    views.cljs       top-level view
    pages/           one namespace per page
    components/      KaTeX math, Tufte sidenotes, SVG diagrams
test/                clojure.test tests, run on both the JVM and Node
public/              index.html and site.css (the build adds js/ and vendor/)
```

The front end uses [Reagent](https://reagent-project.github.io/) and
[re-frame](https://day8.github.io/re-frame/), styled with
[Tufte CSS](https://edwardtufte.github.io/tufte-css/). Math is typeset with
[KaTeX](https://katex.org/) and the diagrams are hand-drawn SVG.

## Running it

You need Node (22 or newer) and Java (21 or newer). The Clojure CLI is
only needed for the JVM REPL and tests.

```bash
npm install
npm run dev        # copies CSS and fonts into public/vendor, then shadow-cljs watch
```

Open http://localhost:8280. shadow-cljs reloads the code as you save, and
you can connect an editor to its nREPL (the port is in `.shadow-cljs/nrepl.port`)
and switch to the `:app` build with `(shadow/repl :app)`.

### Tests

```bash
clojure -M:test    # the .cljc code on the JVM
npm test           # the same tests compiled to JavaScript and run in Node
```

### REPL on the JVM

```bash
clj
```

```clojure
(require '[intro-to-cybernetics.core :as core]
         '[intro-to-cybernetics.chapter-03 :as c3])
(core/trajectory c3/ex-08-transform [30 34] 5)
```

Numbers stay exact on the JVM (`1/2`) and become doubles in the browser.

### Release build

```bash
npm run release    # writes public/js/main.js
```

GitHub Actions runs both test suites and the release build on every pull
request, checks each page in headless Chrome, and deploys `public/` to
GitHub Pages on every push to `master`. Pages has to be set to deploy from
GitHub Actions (Settings > Pages > Source) for the deploy step to work.
