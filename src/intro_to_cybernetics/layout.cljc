(ns intro-to-cybernetics.layout
  "Pure geometry for drawing kinematic graphs as SVG.

  A kinematic graph from a closed transformation on a finite set always
  has the same shape: each basin is a single cycle with trees of states
  flowing into it. So we lay out every basin as a ring (the cycle) with
  its trees fanning out around it, and place the basins side by side."
  (:require [intro-to-cybernetics.core :as core]))

(def ^:private tau (* 2 Math/PI))

(defn- round1 [x]
  (/ (Math/round (* 10.0 x)) 10.0))

(defn- predecessors
  "Inverts a kinematic graph: `{state [states that move to it]}`."
  [graph]
  (reduce-kv (fn [m from to] (update m to (fnil conj []) from)) {} graph))

(defn- tree-children [preds cycle-set node]
  (->> (preds node) (remove cycle-set) (sort-by str)))

(defn- leaf-count [preds cycle-set node]
  (let [kids (tree-children preds cycle-set node)]
    (if (empty? kids)
      1
      (reduce + (map #(leaf-count preds cycle-set %) kids)))))

(defn- polar [r angle]
  [(* r (Math/cos angle)) (* r (Math/sin angle))])

(defn- place-tree
  "Places the tree that flows into `node`, spreading its branches over the
  angles `a0`..`a1`, one ring further out per step away from the cycle."
  [positions preds cycle-set node depth a0 a1 {:keys [cycle-radius level-step]}]
  (let [kids (tree-children preds cycle-set node)
        weights (map #(leaf-count preds cycle-set %) kids)
        total (reduce + 0 weights)
        r (+ cycle-radius (* depth level-step))]
    (loop [positions positions
           [kid & more-kids] kids
           [w & more-weights] weights
           start a0]
      (if-not kid
        positions
        (let [end (+ start (* (- a1 a0) (/ w total)))
              mid (/ (+ start end) 2)]
          (recur (-> positions
                     (assoc kid (polar r mid))
                     (place-tree preds cycle-set kid (inc depth) start end
                                 {:cycle-radius cycle-radius :level-step level-step}))
                 more-kids
                 more-weights
                 end))))))

(defn- layout-basin
  "Positions (relative to the basin's centre) for one basin."
  [preds {:keys [cycle]} {:keys [cycle-radius] :as opts}]
  (let [n (count cycle)
        cycle-set (set cycle)
        ring-radius (if (= n 1) 0 cycle-radius)
        opts (assoc opts :cycle-radius ring-radius)
        ;; Cycle states go round the ring; for a 2-cycle that's left and right.
        angle-of (fn [i] (+ Math/PI (* tau (/ i n))))
        sector (if (= n 1) tau (/ tau n))]
    (reduce (fn [positions [i state]]
              (let [angle (angle-of i)
                    ;; A state that goes to itself has its loop drawn above
                    ;; it, so its trees fan out over the other three
                    ;; quarters (SVG's y axis points down, so up is -π/2).
                    [a0 a1] (if (= n 1)
                              [(- (/ Math/PI 4)) (* 5 (/ Math/PI 4))]
                              [(- angle (/ sector 2)) (+ angle (/ sector 2))])]
                (place-tree (assoc positions state (polar ring-radius angle))
                            preds cycle-set state 1 a0 a1 opts)))
            {}
            (map-indexed vector cycle))))

(defn- bounds [points]
  (let [xs (map first points), ys (map second points)]
    [(apply min xs) (apply min ys) (apply max xs) (apply max ys)]))

(defn layout
  "Lays out a kinematic graph `{state next-state}`.

  Options: `:cycle-radius` (ring size), `:level-step` (distance between
  rings of the trees), `:margin` (space around each basin, enough for the
  labels), `:gap` (space between basins) and `:columns` (how many basins
  per row; all in one row by default).

  Returns `{:positions {state [x y]}, :width w, :height h, :basins [...]}`."
  [graph & [{:keys [cycle-radius level-step margin gap columns]
             :or {cycle-radius 40 level-step 60 margin 30 gap 30}}]]
  (let [preds (predecessors graph)
        basins (core/basins graph)
        opts {:cycle-radius cycle-radius :level-step level-step}
        ;; Each basin laid out around (0, 0), then normalised so its
        ;; top-left corner (plus margin) is at the origin of its own box.
        boxes (for [basin basins]
                (let [ps (layout-basin preds basin opts)
                      [x0 y0 x1 y1] (bounds (vals ps))]
                  {:positions (into {} (map (fn [[k [x y]]]
                                              [k [(+ margin (- x x0))
                                                  (+ margin (- y y0))]]))
                                    ps)
                   :w (+ (- x1 x0) (* 2 margin))
                   :h (+ (- y1 y0) (* 2 margin))}))
        rows (partition-all (or columns (max 1 (count boxes))) boxes)
        ;; Basins in a row share a cell width so the columns line up.
        cell-w (if (seq boxes) (apply max (map :w boxes)) 0)
        [positions width height]
        (reduce (fn [[acc width y-offset] row]
                  (let [row-h (apply max (map :h row))
                        placed (map-indexed
                                (fn [i {:keys [positions w h]}]
                                  ;; centre each basin in its cell
                                  (let [dx (+ (* i (+ cell-w gap)) (/ (- cell-w w) 2))
                                        dy (+ y-offset (/ (- row-h h) 2))]
                                    (into {} (map (fn [[k [x y]]]
                                                    [k [(round1 (+ x dx)) (round1 (+ y dy))]]))
                                          positions)))
                                row)
                        row-w (- (* (count row) (+ cell-w gap)) gap)]
                    [(apply merge acc placed)
                     (max width row-w)
                     (+ y-offset row-h gap)]))
                [{} 0 0]
                rows)]
    {:positions positions
     :width     (round1 width)
     :height    (round1 (max 0 (- height gap)))
     :basins    basins}))

(defn arrow-path
  "SVG path data for an arrow from `p` to `q`, trimmed by `gap` at both
  ends so it stops short of the labels. `bend` curves it to the right of
  its direction of travel, which keeps the two arrows of a 2-cycle apart."
  [[x1 y1] [x2 y2] {:keys [gap bend] :or {gap 14 bend 0}}]
  (let [dx (- x2 x1), dy (- y2 y1)
        len (Math/sqrt (+ (* dx dx) (* dy dy)))]
    (if (< len (* 2 gap))
      nil
      (let [ux (/ dx len), uy (/ dy len)
            ;; right-hand normal (y grows downwards in SVG)
            nx (- uy), ny ux
            sx (+ x1 (* ux gap)), sy (+ y1 (* uy gap))
            ex (- x2 (* ux gap)), ey (- y2 (* uy gap))
            cx (+ (/ (+ sx ex) 2) (* nx bend))
            cy (+ (/ (+ sy ey) 2) (* ny bend))]
        (str "M" (round1 sx) " " (round1 sy)
             " Q" (round1 cx) " " (round1 cy)
             " " (round1 ex) " " (round1 ey))))))

(defn self-loop-path
  "SVG path data for the little loop of a state that maps to itself."
  [[x y] {:keys [gap] :or {gap 14}}]
  (let [top (- y gap)]
    (str "M" (round1 (- x 6)) " " (round1 top)
         " C" (round1 (- x 22)) " " (round1 (- top 30))
         " " (round1 (+ x 22)) " " (round1 (- top 30))
         " " (round1 (+ x 6)) " " (round1 top))))
