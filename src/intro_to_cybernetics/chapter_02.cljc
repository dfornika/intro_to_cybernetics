(ns intro-to-cybernetics.chapter-02
  "Chapter 2, Change: transformations, closure, powers, products and
  kinematic graphs.

  A transformation on a finite set is just a map from each operand to its
  transform, so a Clojure map is the natural representation: it is data,
  and it is also a function. Section numbers (S.2/n) follow the book."
  (:require [clojure.string :as str]
            [intro-to-cybernetics.core :as core]))

;; ---------------------------------------------------------------------
;; S.2/3 to S.2/9: kinds of transformation

(defn operands
  "The operands of a transformation given as a map, in sorted order."
  [t]
  (vec (sort-by str (keys t))))

(defn transforms
  "The set of transforms a transformation produces."
  [t]
  (set (vals t)))

(defn closed?
  "S.2/4: closed when no transform falls outside the set of operands."
  [t]
  (core/closed? t (keys t)))

(defn strays
  "The transforms that are not operands: what stops `t` being closed."
  [t]
  (let [ops (set (keys t))]
    (into (sorted-set-by #(compare (str %1) (str %2))) (remove ops (vals t)))))

(defn one-one?
  "S.2/8: one-one when no two operands share a transform."
  [t]
  (= (count (keys t)) (count (transforms t))))

(defn many-one?
  "S.2/8: single-valued but not one-one. (A map is always single-valued,
  S.2/7, since each key has exactly one value.)"
  [t]
  (not (one-one? t)))

(defn identity?
  "S.2/9: every operand is its own transform."
  [t]
  (every? (fn [[k v]] (= k v)) t))

(defn matrix
  "S.2/10: Ashby's matrix form. Operands run along the top, possible
  transforms down the side, and a cell holds true where the column's
  operand goes to the row's transform.

  Returns `{:columns [...] :rows [[transform [bool ...]] ...]}`."
  [t]
  (let [columns (operands t)
        row-labels (vec (sort-by str (into (set columns) (vals t))))]
    {:columns columns
     :rows    (vec (for [r row-labels]
                     [r (mapv #(= r (t %)) columns)]))}))

;; ---------------------------------------------------------------------
;; S.2/11, S.2/12 and S.2/16: powers and products

(defn product
  "S.2/16: the product UT, meaning *first T, then U*. An operand whose
  T-transform is not an operand of U has no transform in UT, so it is
  left out; `product-defined?` says whether that happened."
  [u t]
  (into {}
        (keep (fn [[x tx]]
                (when (contains? u tx) [x (u tx)])))
        t))

(defn product-defined?
  "True when UT gives every operand of T a transform."
  [u t]
  (= (count t) (count (product u t))))

(defn power
  "S.2/11: Tⁿ, T applied n times. T⁰ is the identity. Returns nil when
  T is not closed, because an unclosed transformation can't be applied
  twice (S.2/12)."
  [t n]
  (cond
    (zero? n) (into {} (map (juxt identity identity)) (keys t))
    (= n 1) t
    (closed? t) (nth (iterate #(product t %) t) (dec n))
    :else nil))

(defn period
  "The smallest n ≥ 1 with Tⁿ = the identity, for a closed one-one T.
  (A many-one transformation never gets back to the identity.)"
  [t]
  (when (and (closed? t) (one-one? t) (seq t))
    (->> (iterate #(product t %) t)
         (map-indexed (fn [i p] [(inc i) p]))
         (some (fn [[n p]] (when (identity? p) n))))))

(defn count-closed
  "How many closed (single-valued) transformations there are on n
  operands: each operand can go to any of the n, so nⁿ."
  [n]
  (reduce * 1 (repeat n n)))

;; ---------------------------------------------------------------------
;; S.2/3 and S.2/11: the alphabet code
;;
;; Ashby's coding example shifts every letter one place along, with Z
;; going round to A. Its square shifts two places.

(def ^:private letters "ABCDEFGHIJKLMNOPQRSTUVWXYZ")

(def alpha
  "The one-place letter shift as a transformation: {\\A \\B, ... \\Z \\A}."
  (zipmap letters (concat (rest letters) [(first letters)])))

(defn encode
  "Applies alphaⁿ to every letter of `s`; anything else passes through.
  Negative n decodes."
  [n s]
  (let [shift (mod n 26)]
    (apply str
           (for [ch (str/upper-case s)]
             (let [i (str/index-of letters (str ch))]
               (if (and i (= 1 (count (str ch))))
                 (nth letters (mod (+ i shift) 26))
                 ch))))))

;; ---------------------------------------------------------------------
;; S.2/13 and S.2/14: powers of a rule by elimination
;;
;; For n' = a·n + b, eliminating n' from n'' = a·n' + b gives
;; n'' = a²·n + (a·b + b), and in general
;;   Tᵏ: m' = aᵏ·m + b·(aᵏ⁻¹ + ... + a + 1).
;; Ashby's example n' = 2n − 3 gives m' = 4m − 9, then m' = 8m − 21.

(defn linear-rule
  "The transformation n' = a·n + b as a function."
  [a b]
  (fn [n] (+ (* a n) b)))

(defn linear-power
  "Coefficients [aᵏ, b·(aᵏ⁻¹ + ... + 1)] of the k-th power of
  n' = a·n + b, found by elimination."
  [a b k]
  (reduce (fn [[ak bk] _] [(* a ak) (+ (* a bk) b)])
          [1 0]
          (range k)))

;; ---------------------------------------------------------------------
;; S.2/17: kinematic graphs
;;
;; The transformation Ashby draws in S.2/17 is U: A→D, B→A, C→E, D→D,
;; E→D, whose graph reads B → A → D ← E ← C, with D going to itself.

(def ex-2-17-U {:A :D, :B :A, :C :E, :D :D, :E :D})

(defn kinematic-graph
  "The kinematic graph of a closed transformation (a map), or nil."
  [t]
  (when (and (seq t) (closed? t))
    (core/kinematic-graph t (keys t))))

(comment
  (encode 1 "HAL")              ; => "IBM"
  (linear-power 2 -3 2)         ; => [4 -9]
  (linear-power 2 -3 3)         ; => [8 -21]
  (core/basins ex-2-17-U)       ; => one basin, ending at :D
  (count-closed 2)              ; => 4
  )
