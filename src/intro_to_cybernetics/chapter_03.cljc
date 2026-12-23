(ns intro-to-cybernetics.chapter-03
  "Chapter 3, The Determinate Machine: transformations on vectors.

  The exercise functions are the original scratchpad work. The
  `exercises` vector at the bottom describes them for the website."
  (:require [intro-to-cybernetics.core :as core]))

;; The original helper now lives in `intro-to-cybernetics.core` as
;; `trajectory`. The old name still works.
(def recursive-transform core/recursive-transform)

;; Ex. 1:
;; If the operands are of the form [a, b] and one of them
;; is [1/2, 2], find the vectors produced by repeated application
;; of the transformation T:
;; T:{ a' = b, b' = -a
(defn ex-01-transform
  [[a b]]
  [b (- a)])

(comment
  (recursive-transform ex-01-transform [1/2 2] 3)
  )

;; Ex. 2:
;; If the operands are vectors of the form [v, w, x, y, z] and U is:
;; U: { v' = w, w' = v, x' = x, y' = z, z' = y
;; then find U(a) where a = [2, 1, 0, 2, 2]
(defn ex-02-transform
  [[v w x y z]]
  [w v x z y])

(comment
  (recursive-transform ex-02-transform [2 1 0 2 2] 1)
  )

;; Ex. 4:
;; Draw a kinematic graph of U if its only operands are a, U(a), U^2(a), etc.
;;
;; [2 1 0 2 2] <-> [1 2 0 2 2]
(def ex-04-operands
  (let [{:keys [transient cycle]} (core/orbit ex-02-transform [2 1 0 2 2])]
    (into transient cycle)))

(comment
  (core/kinematic-graph ex-02-transform ex-04-operands)
  ;; => {[2 1 0 2 2] [1 2 0 2 2], [1 2 0 2 2] [2 1 0 2 2]}
  )

;; Ex. 5:
;; Find the transform of [3, -2, 1] by A if the general form is [g, h, j]
;; and the transformation is:
;; A:{ g' = (2g - h), h' = (h - j), j' = (g + h)
(defn ex-05-transform
  [[g h j]]
  [(- (* 2 g) h)
   (- h j)
   (+ g h)])

(comment
  (ex-05-transform [3 -2 1]) ; => [8 -3 1]
  )

;; Ex. 6:
;; Arthur and Bill agree to have a gamble. Each is to divide his money into
;; two equal parts, and at the umpire's signal each is to pass one part over
;; to the other player. Each is then again to divide his new wealth into two
;; equal parts and at a signal to pass a half to the other; and so on.
;; Arthur started with 8/- and Bill with 4/-. Represent the initial operand by
;; the vector [8, 4].
;; Find, in any way you can, all its subsequent transforms.
(defn ex-06-transform
  [[a b]]
  [(+ (/ a 2) (/ b 2))
   (+ (/ b 2) (/ a 2))])

(comment
  (ex-06-transform [8 4]) ; => [6 6]
  )

;; Ex. 8:
;; Charles and david decide to play a similar game except that each will
;; hand over a sum equal to a half of what the *other* posesses.
;; If they start with 30/- and 34/- respectively, what will happen to these
;; quantities?
;;
;; (This was called `ex-07-transform` in the scratchpad.)
(defn ex-08-transform
  [[c d]]
  [(+ (- c (/ d 2))
      (/ c 2))
   (+ (- d (/ c 2))
      (/ d 2))])

(comment
  (ex-08-transform [30 34]) ; => [28 36]
  (recursive-transform ex-08-transform [30 34] 4) ; => [[30 34] [28 36] [24 40] [16 48] [0 64]]
  )

;; Ex. 10:
;; If, in Ex. 8, other sums of money had been started with, who in general would be the winner?
;;
;; The total c + d never changes, and the gap doubles every round:
;; c' - d' = 2(c - d). Whoever starts with more wins; equal sums stay equal.
(comment
  (map #(recursive-transform ex-08-transform % 4) [[28 36] [26 38]])
  )

;; Ex. 11:
;; In an aquarium two species of animacule are prey and predator.
;; In each day, each predator destroys one prey, and also divides to become two predators.
;; If today the aquarium has m prey and n predators, express their changes as a transform
(defn ex-11-transform
  [[m n]]
  [(- m n)
   (* 2 n)])

(comment
  (recursive-transform ex-11-transform [150 10] 4)
  )

;; Ex. 14:
;; (The exercise text wasn't copied into the scratchpad.)
(defn ex-14-transform
  [[x y]]
  [(/ (- x y) 2)
   (/ (+ x y) 2)])

(comment
  (recursive-transform ex-14-transform [10 10] 8))


;; Ex. 16:
;; In a certain economic system a new law enacts that at each yearly
;; readjustment the wages shall be raised by as many shillings as the price index
;; exceeds 100 in points. The economic effect of wages on the price index is such
;; that at the end of any year the price index has become equal to the wage rate
;; at the beginning of the year. Express the changes of wage-level and price-index
;; over the year as a transformation.
(defn ex-16-transform
  [[wages price-index]]
  [(+ wages (- price-index 100))
   wages])

(comment
  (recursive-transform ex-16-transform [110 110] 10))


;; Ex. 19
;; The system described above so that the transformation becomes
;; wages' = 1/2(wages + price-index), price-index' = 1/2(wages - price-index) + 100
(defn ex-19-transform
  [[wages price-index]]
  [(/ (+ wages price-index) 2)
   (+ (/ (- wages price-index) 2) 100)])

(comment
  ;; The scratchpad called ex-16-transform here by mistake.
  (recursive-transform ex-19-transform [110 110] 10)
  (recursive-transform ex-19-transform [80 120] 10)
  )


;; ---------------------------------------------------------------------
;; Exercise descriptions for the website.
;;
;; `:summary` is a paraphrase of the exercise, `:tex` is the transformation
;; in LaTeX (rendered with KaTeX), and `:notes` are short observations,
;; written as plain strings with $...$ for inline math.

(def exercises
  [{:id        :ex-08
    :number    "8 and 10"
    :title     "Charles and David's game"
    :summary   "Each player hands over half of what the other one holds. Start with 30 and 34 shillings. What happens, and who wins in general?"
    :labels    ["Charles" "David"]
    :symbols   ["c" "d"]
    :tex       "\\begin{aligned} c' &= c - \\tfrac{1}{2}d + \\tfrac{1}{2}c \\\\ d' &= d - \\tfrac{1}{2}c + \\tfrac{1}{2}d \\end{aligned}"
    :transform ex-08-transform
    :initial   [30 34]
    :steps     5
    :notes     ["The total never changes: $c' + d' = c + d$."
                "The gap doubles every round: $c' - d' = 2(c - d)$. So whoever starts with more takes everything, and equal sums stay equal (Ex. 10)."
                "After the money runs out the arithmetic carries on into debt. The transformation knows nothing about empty pockets."]}

   {:id        :ex-06
    :number    "6"
    :title     "Arthur and Bill's game"
    :summary   "Each player splits his money in half and passes one half to the other, again and again. Arthur starts with 8 shillings and Bill with 4."
    :labels    ["Arthur" "Bill"]
    :symbols   ["a" "b"]
    :tex       "\\begin{aligned} a' &= \\tfrac{1}{2}a + \\tfrac{1}{2}b \\\\ b' &= \\tfrac{1}{2}b + \\tfrac{1}{2}a \\end{aligned}"
    :transform ex-06-transform
    :initial   [8 4]
    :steps     4
    :notes     ["After one exchange both hold the average, $\\tfrac{1}{2}(a + b)$, and nothing changes after that: $[6, 6]$ is a state of equilibrium."]}

   {:id        :ex-01
    :number    "1"
    :title     "A quarter turn"
    :summary   "Apply T over and over, starting from [1/2, 2]."
    :labels    ["a" "b"]
    :symbols   ["a" "b"]
    :tex       "T: \\begin{cases} a' = b \\\\ b' = -a \\end{cases}"
    :transform ex-01-transform
    :initial   [(/ 1 2) 2]
    :steps     8
    :notes     ["Read $[a, b]$ as a point in the plane and T turns it a quarter turn clockwise, so $T^4$ is the identity and every trajectory is a cycle of four states (or one, at the origin)."]}

   {:id        :ex-14
    :number    "14"
    :title     "A shrinking spiral"
    :summary   "Repeat the transformation from [10, 10]."
    :labels    ["x" "y"]
    :symbols   ["x" "y"]
    :tex       "\\begin{aligned} x' &= \\tfrac{1}{2}(x - y) \\\\ y' &= \\tfrac{1}{2}(x + y) \\end{aligned}"
    :transform ex-14-transform
    :initial   [10 10]
    :steps     8
    :notes     ["As a matrix this is $\\tfrac{1}{\\sqrt{2}}$ times a rotation by $45^\\circ$. Each step turns the point an eighth of a circle and shrinks it, so after 8 steps it is back on the same ray at $\\tfrac{1}{16}$ of the size."]}

   {:id        :ex-11
    :number    "11"
    :title     "Prey and predators"
    :summary   "Each day every predator eats one prey and divides in two. Start with m prey and n predators."
    :labels    ["prey" "predators"]
    :symbols   ["m" "n"]
    :tex       "\\begin{aligned} m' &= m - n \\\\ n' &= 2n \\end{aligned}"
    :transform ex-11-transform
    :initial   [150 10]
    :steps     5
    :notes     ["Predators double every day, so after $k$ days the prey number $m_0 - n_0(2^k - 1)$."
                "Like the money game, the model happily runs into negative prey."]}

   {:id        :ex-16
    :number    "16"
    :title     "Wages and prices"
    :summary   "Wages rise each year by however far the price index sits above 100, and the price index becomes last year's wage rate."
    :labels    ["wages" "price index"]
    :symbols   ["w" "p"]
    :tex       "\\begin{aligned} w' &= w + (p - 100) \\\\ p' &= w \\end{aligned}"
    :transform ex-16-transform
    :initial   [110 110]
    :steps     10
    :notes     ["Measure from 100, with $u = w - 100$ and $v = p - 100$. Then $u' = u + v$ and $v' = u$: the Fibonacci rule. Any start other than exactly $[100, 100]$ runs away, growing by about $\\varphi \\approx 1.618$ a year."]}

   {:id        :ex-19
    :number    "19"
    :title     "Wages and prices, amended"
    :summary   "The law is changed so that wages and prices are adjusted as shown. Does the system settle now?"
    :labels    ["wages" "price index"]
    :symbols   ["w" "p"]
    :tex       "\\begin{aligned} w' &= \\tfrac{1}{2}(w + p) \\\\ p' &= \\tfrac{1}{2}(w - p) + 100 \\end{aligned}"
    :transform ex-19-transform
    :initial   [80 120]
    :steps     10
    :notes     ["With $u = w - 100$ and $v = p - 100$ the matrix is $M = \\tfrac{1}{2}\\begin{pmatrix} 1 & 1 \\\\ 1 & -1 \\end{pmatrix}$, and $M^2 = \\tfrac{1}{2}I$.  Every two years the distance from $[100, 100]$ halves, so the system settles there."]}

   {:id        :ex-05
    :number    "5"
    :title     "Three components"
    :summary   "Find the transform of [3, −2, 1] by A, then keep going."
    :labels    ["g" "h" "j"]
    :symbols   ["g" "h" "j"]
    :tex       "A: \\begin{cases} g' = 2g - h \\\\ h' = h - j \\\\ j' = g + h \\end{cases}"
    :transform ex-05-transform
    :initial   [3 -2 1]
    :steps     4
    :notes     ["$A([3, -2, 1]) = [8, -3, 1]$."]}

   {:id        :ex-02
    :number    "2 and 4"
    :title     "A swap"
    :summary   "U swaps the first two components and the last two. Find U(a) for a = [2, 1, 0, 2, 2], then draw the kinematic graph of a, U(a), U²(a), …"
    :labels    ["v" "w" "x" "y" "z"]
    :symbols   ["v" "w" "x" "y" "z"]
    :tex       "U: \\begin{cases} v' = w, & w' = v, \\quad x' = x \\\\ y' = z, & z' = y \\end{cases}"
    :transform ex-02-transform
    :initial   [2 1 0 2 2]
    :steps     4
    :kinematic? true
    :notes     ["$U^2$ is the identity, so every trajectory is a cycle of length 1 or 2. Starting from $a$ there are only two operands, and the kinematic graph is a single two-way arrow."]}])

(def exercises-by-id
  (into {} (map (juxt :id identity)) exercises))

;; ---------------------------------------------------------------------
;; S.3/11: what is a "system"?
;;
;; Ashby's point with the pendulum: watch its angle alone and the
;; behaviour isn't single-valued, because the same angle is followed by
;; different angles depending on which way it is swinging. Add the
;; velocity to the state and every state has one next state again.
;;
;; This is a toy of our own, not Ashby's numbers: a discrete swing on
;; whole numbers, v' = v - x then x' = x + v', which simplifies to
;;   x' = v,  v' = v - x
;; and goes round a cycle of six steps.

(defn swing
  "One step of the toy pendulum. State is [angle velocity]."
  [[x v]]
  [v (- v x)])

(defn swing-trajectory
  "The pendulum let go at `angle`, at rest, for `steps` steps."
  [angle steps]
  (core/trajectory swing [angle 0] steps))

(defn observed-transitions
  "From a trajectory, every transition seen when only `view` of each state
  is recorded: {seen-state #{next seen-states}}."
  [view trajectory]
  (reduce (fn [m [a b]] (update m (view a) (fnil conj #{}) (view b)))
          (sorted-map)
          (map vector trajectory (rest trajectory))))

(defn single-valued-record?
  "True when every recorded state was always followed by the same one."
  [transitions]
  (every? #(= 1 (count %)) (vals transitions)))
