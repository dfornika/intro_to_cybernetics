(ns intro-to-cybernetics.chapter-04
  "Chapter 4, The Machine with Input: coupling two machines (S.4/7)."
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

(defn transducer-Q
  "One step of the whole machine. Both parts move at the same moment, so
  R's parameter comes from P's state *before* the step.

  (The scratchpad version took alpha from P's next state. That gives the
  same answer from (a, i) by coincidence, since Z(i) = Z(k), but sends
  (a, j) to (b, i) instead of Ashby's (d, i).)"
  [[r-state p-state]]
  (let [alpha (transducer-Z p-state)]
    [(transducer-R r-state alpha)
     (transducer-P p-state)]))

(def whole-machine-states
  "All twelve states of the coupled machine, as [r-state p-state]."
  (vec (for [p p-states, r r-states] [r p])))

(def kinematic-graph
  (core/kinematic-graph transducer-Q whole-machine-states))

(comment
  (core/orbit transducer-Q [:a :i])
  ;; => {:transient [], :cycle [[:a :i] [:b :k]]}
  (core/orbit transducer-Q [:a :j])
  ;; => {:transient [[:a :j]], :cycle [[:d :i] [:c :k]]}
  (core/basins kinematic-graph)
  ;; => four basins, each ending in a cycle of two states
  )
