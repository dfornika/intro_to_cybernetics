(ns intro-to-cybernetics.test-helpers
  "Numbers come out as ratios on the JVM and as doubles in JavaScript, so
  compare them by value.")

(defn close? [a b]
  (< (Math/abs (double (- a b))) 1e-9))

(defn same-numbers?
  "True when two (possibly nested) vectors hold the same numbers."
  [a b]
  (if (and (sequential? a) (sequential? b))
    (and (= (count a) (count b))
         (every? true? (map same-numbers? a b)))
    (close? a b)))
