(ns intro-to-cybernetics.core
  "Small, general tools shared by every chapter.

  Ashby's book is built on one idea: a *transformation* maps each operand
  to a transform. Everything here treats a transformation as a plain
  Clojure function (or a map, which is also a function), so the same code
  runs on the JVM and in the browser.")

(defn trajectory
  "Returns the vector `[x0, T(x0), T²(x0), ... Tⁿ(x0)]`: the line of
  behaviour that starts at `initial-state` and applies `transform` n times."
  [transform initial-state n]
  (into [] (take (inc n)) (iterate transform initial-state)))

(def ^{:doc "The original scratchpad name for [[trajectory]]."}
  recursive-transform
  trajectory)

(defn kinematic-graph
  "For a transformation on a finite set of `operands`, returns a map
  `{operand transform}`: one arrow per operand, as in Ashby's kinematic
  graphs."
  [transform operands]
  (into {} (map (juxt identity transform)) operands))

(defn closed?
  "A transformation is closed over a set of operands when every transform
  is itself one of the operands."
  [transform operands]
  (let [operand-set (set operands)]
    (every? (comp operand-set transform) operands)))

(defn orbit
  "Follows `transform` from `initial-state` until a state repeats. Only
  terminates for transformations on a finite set.

  Returns `{:transient [...] :cycle [...]}`: the states visited before the
  cycle is reached, and the cycle itself, in order."
  [transform initial-state]
  (loop [path []
         seen {}
         state initial-state]
    (if-let [i (seen state)]
      {:transient (subvec path 0 i)
       :cycle     (subvec path i)}
      (recur (conj path state)
             (assoc seen state (count path))
             (transform state)))))

(defn- canonical-cycle
  "Rotates a cycle so it starts at its smallest state (compared as
  strings), so the same cycle always reads the same way."
  [cycle]
  (let [cycle (vec cycle)
        start (first (sort-by str cycle))
        i (first (keep-indexed (fn [i x] (when (= x start) i)) cycle))]
    (into (subvec cycle i) (subvec cycle 0 i))))

(defn basins
  "Splits a finite kinematic graph (a map `{state next-state}`) into its
  basins: the connected pieces, each holding exactly one cycle.

  Returns a vector of `{:cycle [...] :states #{...}}`, largest first."
  [graph]
  (let [cycle-of (fn [state] (canonical-cycle (:cycle (orbit graph state))))
        ;; Every state's orbit ends in the cycle of its basin, so states
        ;; that share a cycle share a basin.
        groups (group-by cycle-of (keys graph))]
    (->> groups
         (map (fn [[cycle states]]
                {:cycle  cycle
                 :states (set states)}))
         (sort-by (juxt (comp - count :states) (comp str first :cycle)))
         vec)))
