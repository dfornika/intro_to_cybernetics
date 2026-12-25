(ns intro-to-cybernetics.chapter-04
  "Chapter 4, The Machine with Input: a machine whose transformation is
  set by a parameter (S.4/1), and two machines coupled so that one drives
  the other (S.4/7)."
  (:require [intro-to-cybernetics.core :as core]))

;; Suppose a machine (transducer) P is to be joined to another, R such that P affects R, but not the inverse.
;; R has three transformations:
;;
;;   |
;; | v  | a | b | c | d |
;; |----|---|---|---|---|
;; | R1 | c | d | d | b |
;; | R2 | b | a | d | c |
;; | R3 | d | c | d | b |
;;
;; P has the following transformation on three states i, j, k:
;;
;;   |
;; | v | i | j | k |
;; |---|---|---|---|
;; | P | k | i | i |
;;
;; P and R are joined such that P's state determines which of R's transformations is active:
;;
;; Z: { state of P:     (i j k)
;;      value of alpha: (2 3 2)
;;
;; Note that the state of the whole machine is simply a vector with two components [x y]
;; where x is one of a, b, c, d and y is one of i, j, k. The whole machine thus has twelve
;; states, and it can be shown that the state (a, i) undergoes the transitions:
;; (a, i) -> (b, k) -> (a, i)

;; (a, j) -> (d, i) ->

(def r-transformations
  "R's three transformations, indexed by the parameter alpha (1, 2, 3)."
  {1 {:a :c, :b :d, :c :d, :d :b}
   2 {:a :b, :b :a, :c :d, :d :c}
   3 {:a :d, :b :c, :c :d, :d :b}})

(def p-transformation {:i :k, :j :i, :k :i})

(def z-coupling
  "Z: which value of R's parameter each state of P selects."
  {:i 2, :j 3, :k 2})

(def r-states [:a :b :c :d])
(def p-states [:i :j :k])

(defn transducer-R [input alpha]
  ((get r-transformations alpha) input))

(defn transducer-P [input]
  (p-transformation input))

(defn transducer-Z [input]
  (z-coupling input))

(defn coupled-step
  "One step of the whole machine when P drives R through the coupling `z`,
  a map from P's states to values of R's parameter. Both parts move at the
  same moment, so R's parameter comes from P's state *before* the step."
  [z [r-state p-state]]
  [(transducer-R r-state (z p-state))
   (transducer-P p-state)])

(defn transducer-Q
  "One step of the whole machine with Ashby's coupling Z.

  (The scratchpad version took alpha from P's next state. That gives the
  same answer from (a, i) by coincidence, since Z(i) = Z(k), but sends
  (a, j) to (b, i) instead of Ashby's (d, i).)"
  [state]
  (coupled-step z-coupling state))

(def whole-machine-states
  "All twelve states of the coupled machine, as [r-state p-state]."
  (vec (for [p p-states, r r-states] [r p])))

(defn whole-machine-graph
  "The kinematic graph of the whole machine for a coupling `z` (Ex. 4/7/2)."
  [z]
  (core/kinematic-graph (partial coupled-step z) whole-machine-states))

(def kinematic-graph
  (whole-machine-graph z-coupling))

;; ---------------------------------------------------------------------
;; R on its own, with its parameter as a switch (S.4/1)

(defn r-graph
  "The kinematic graph of R with its parameter held at `alpha`."
  [alpha]
  (core/kinematic-graph (r-transformations alpha) r-states))

(defn run-inputs
  "Starts R at `start` and applies one transformation per value in
  `alphas`, in order. Returns every state visited, start included."
  [start alphas]
  (reduce (fn [states alpha] (conj states (transducer-R (peek states) alpha)))
          [start]
          alphas))

(defn shortest-inputs
  "The shortest sequence of parameter values that takes R from `from` to
  `to` (Ex. 4/1/4), trying the values in order 1, 2, 3 at each step.
  Returns nil when no sequence does it."
  [from to]
  (loop [frontier [[from []]]
         seen #{from}]
    (when-let [[[state alphas] & more] (seq frontier)]
      (if (= state to)
        alphas
        ;; Each new state is queued once, with the first value that
        ;; reaches it.
        (let [nexts (vals (reduce (fn [found alpha]
                                    (let [s (transducer-R state alpha)]
                                      (if (or (seen s) (contains? found s))
                                        found
                                        (assoc found s [s (conj alphas alpha)]))))
                                  (sorted-map-by #(compare (str %1) (str %2)))
                                  (sort (keys r-transformations))))]
          (recur (into (vec more) nexts)
                 (into seen (map first nexts))))))))

(defn indifferent-states
  "The states of R where it makes no difference how the parameter is set:
  every transformation sends them to the same place (compare Ex. 4/1/6)."
  []
  (filterv (fn [state]
             (apply = (map #(% state) (vals r-transformations))))
           r-states))

;; ---------------------------------------------------------------------
;; Transients (S.4/5)

(defn transient-length
  "How many different states a machine passes through from `state` before
  one repeats. This is Ashby's transient in S.4/5, which counts the states
  up to the first repetition, so it can never be more than the number of
  states."
  [transform state]
  (let [{:keys [transient cycle]} (core/orbit transform state)]
    (+ (count transient) (count cycle))))

(defn longest-transient
  "The longest transient of a finite kinematic graph, over all its states."
  [graph]
  (apply max (map #(transient-length graph %) (keys graph))))

(comment
  (core/orbit transducer-Q [:a :i])
  ;; => {:transient [], :cycle [[:a :i] [:b :k]]}
  (core/orbit transducer-Q [:a :j])
  ;; => {:transient [[:a :j]], :cycle [[:d :i] [:c :k]]}
  (core/basins kinematic-graph)
  ;; => four basins, each ending in a cycle of two states
  (longest-transient kinematic-graph)
  ;; => 3
  (run-inputs :c [1 1 2 2])
  ;; => [:c :d :b :a :b]   Ex. 4/1/3
  (shortest-inputs :c :a)
  ;; => [1 1 2]            Ex. 4/1/4
  (core/basins (whole-machine-graph {:i 2, :j 3, :k 1}))
  ;; => two basins: Ex. 4/7/4, the coupling matters
  )
