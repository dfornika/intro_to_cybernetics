(ns intro-to-cybernetics.site.components.diagrams
  "SVG diagrams in a quiet, textbook style: thin lines, labels set in the
  body face, no boxes or gridlines, and colour kept for what matters.
  Colours and fonts come from site.css, so dark mode follows along."
  (:require [intro-to-cybernetics.layout :as layout]
            [intro-to-cybernetics.site.format :as fmt]))

;; ---------------------------------------------------------------------
;; Line chart for trajectories

(defn- spread-labels
  "Nudges label y positions apart so they don't overlap."
  [ys min-gap]
  (let [order (sort-by second (map-indexed vector ys))]
    (->> (reduce (fn [placed [i y]]
                   (let [prev (some-> (peek placed) second)
                         y (if (and prev (< (- y prev) min-gap)) (+ prev min-gap) y)]
                     (conj placed [i y])))
                 []
                 order)
         (sort-by first)
         (mapv second))))

(defn- step-ticks [n]
  (let [every (max 1 (js/Math.ceil (/ n 10)))]
    (filter #(or (zero? (mod % every)) (= % n)) (range (inc n)))))

(defn line-chart
  "Plots each component of a trajectory against the step number.
  `trajectory` is a vector of states, `labels` names the components."
  [{:keys [trajectory labels width height]
    :or {width 620 height 260}}]
  (let [n (dec (count trajectory))
        k (count labels)
        [left right top bottom] [46 110 14 34]
        plot-w (- width left right)
        plot-h (- height top bottom)
        values (filter js/isFinite (mapcat identity trajectory))
        lo (if (seq values) (apply min values) 0)
        hi (if (seq values) (apply max values) 1)
        [lo hi] (if (= lo hi) [(dec lo) (inc hi)] [lo hi])
        x (fn [i] (+ left (* plot-w (/ i (max n 1)))))
        y (fn [v] (+ top (* plot-h (- 1 (/ (- v lo) (- hi lo))))))
        y-ticks (distinct (cond-> [lo hi] (< lo 0 hi) (conj 0)))
        last-state (peek trajectory)
        label-ys (spread-labels (map y last-state) 15)]
    [:svg.chart {:viewBox (str "0 0 " width " " height)
                 :role "img"
                 :aria-label (str "Line chart of " (count labels) " components over " n " steps")}
     ;; Range frame: the axes run only as far as the data does.
     [:line.axis {:x1 (x 0) :x2 (x n) :y1 (+ top plot-h 8) :y2 (+ top plot-h 8)}]
     (for [i (step-ticks n)]
       ^{:key (str "xt" i)}
       [:text.tick {:x (x i) :y (+ top plot-h 26) :text-anchor "middle"} i])
     [:text.tick.axis-name {:x (+ (x n) 8) :y (+ top plot-h 26)} "step"]
     [:line.axis {:x1 (- left 8) :x2 (- left 8) :y1 (y lo) :y2 (y hi)}]
     (for [v y-ticks]
       ^{:key (str "yt" v)}
       [:text.tick {:x (- left 14) :y (y v) :dy "0.32em" :text-anchor "end"} (fmt/number v)])
     (when (< lo 0 hi)
       [:line.zero {:x1 left :x2 (x n) :y1 (y 0) :y2 (y 0)}])
     ;; One line per component, labelled directly at its end.
     (for [c (range k)]
       (let [pts (map-indexed (fn [i state] [(x i) (y (nth state c))]) trajectory)]
         ^{:key (str "s" c)}
         [:g {:class (str "series s" c)}
          [:polyline {:points (apply str (interpose " " (map (fn [[px py]] (str px "," py)) pts)))}]
          (for [[i [px py]] (map-indexed vector pts)]
            ^{:key i} [:circle.dot {:cx px :cy py :r 2.6}])
          [:text.series-label {:x (+ (x n) 8) :y (nth label-ys c) :dy "0.32em"}
           (str (nth labels c) " " (fmt/number (nth last-state c)))]]))]))

;; ---------------------------------------------------------------------
;; Kinematic graph

(defn kinematic-graph
  "Draws a laid-out kinematic graph (see `intro-to-cybernetics.layout`).

  Options: `:id` (unique per page, for the arrowhead markers), `:label`
  (state -> string), `:gap` (how far arrows stop short of a label),
  `:active` (the current state), `:path-edges` (a set of [from to] arrows
  to highlight) and `:on-select` (called with a state when it's clicked)."
  [{:keys [id graph positions width height label gap active path-edges on-select]
    :or {label str gap 16 path-edges #{}}}]
  (let [marker (fn [kind] (str id "-" kind))]
    [:svg.kinematic {:viewBox (str "0 0 " width " " height)
                     :width width
                     :role "img"
                     :aria-label "Kinematic graph"}
     [:defs
      (for [kind ["arrow" "arrow-on"]]
        ^{:key kind}
        [:marker {:id (marker kind) :viewBox "0 0 10 10" :refX 8 :refY 5
                  :markerWidth 7 :markerHeight 7 :orient "auto"}
         [:path {:class kind :d "M1,1.5 L8.5,5 L1,8.5"}]])]
     (for [[from to] graph]
       (let [on? (contains? path-edges [from to])
             two-way? (and (not= from to) (= from (get graph to)))
             d (if (= from to)
                 (layout/self-loop-path (positions from) {:gap gap})
                 (layout/arrow-path (positions from) (positions to)
                                    {:gap gap :bend (if two-way? 18 0)}))]
         (when d
           ^{:key (str (label from) "->" (label to))}
           [:path {:class (if on? "edge on" "edge")
                   :d d
                   :marker-end (str "url(#" (marker (if on? "arrow-on" "arrow")) ")")}])))
     (for [[state [x y]] positions]
       ^{:key (label state)}
       [:g {:class (str "state" (when (= state active) " active") (when on-select " clickable"))
            :transform (str "translate(" x "," y ")")
            :on-click (when on-select #(on-select state))}
        [:circle.hit {:r gap}]
        [:text.state-label {:text-anchor "middle" :dy "0.35em"} (label state)]])]))
