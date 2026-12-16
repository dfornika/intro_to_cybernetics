(ns intro-to-cybernetics.site.format)

(defn number
  "Whole numbers as they are, others to at most three decimal places."
  [x]
  (cond
    (not (number? x)) (str x)
    (js/Number.isInteger x) (str x)
    :else (-> (.toFixed x 3)
              (.replace #"0+$" "")
              (.replace #"\.$" ""))))

(defn vector-state
  "[2 1 0 2 2] => \"[2, 1, 0, 2, 2]\""
  [v]
  (str "[" (.join (into-array (map number v)) ", ") "]"))

(defn machine-state
  "[:a :i] => \"(a, i)\""
  [[r p]]
  (str "(" (name r) ", " (name p) ")"))
