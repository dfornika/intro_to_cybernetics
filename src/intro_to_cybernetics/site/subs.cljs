(ns intro-to-cybernetics.site.subs
  "Subscriptions: named, cached queries on app-db.

  They come in layers:
    - layer 2 subs read straight out of app-db and should stay trivial
      (`(get-in db [...])`). They rerun on every app-db change, so they
      must be cheap.
    - layer 3 subs are built from other subs (the `:<-` lines) and do the
      real work, like running a transformation. They only rerun when their
      inputs change, so an expensive computation here is fine.
  Views use `@(rf/subscribe [::name])` and redraw when the value changes."
  (:require [re-frame.core :as rf]
            [intro-to-cybernetics.core :as core]
            [intro-to-cybernetics.layout :as layout]
            [intro-to-cybernetics.chapter-02 :as c2]
            [intro-to-cybernetics.chapter-03 :as c3]
            [intro-to-cybernetics.chapter-04 :as c4]))

;; ---------------------------------------------------------------------
;; Layer 2: straight out of app-db

(rf/reg-sub ::page (fn [db _] (:page db)))

(rf/reg-sub ::chapter-2 (fn [db _] (:chapter-2 db)))

(rf/reg-sub ::chapter-3 (fn [db _] (:chapter-3 db)))

(rf/reg-sub ::chapter-4 (fn [db _] (:chapter-4 db)))

;; ---------------------------------------------------------------------
;; Chapter 2

(rf/reg-sub ::c2-t :<- [::chapter-2] (fn [c _] (:t c)))
(rf/reg-sub ::c2-power :<- [::chapter-2] (fn [c _] (:power c)))
(rf/reg-sub ::c2-code :<- [::chapter-2] (fn [c _] (:code c)))
(rf/reg-sub ::c2-linear-inputs :<- [::chapter-2] (fn [c _] (:linear c)))
(rf/reg-sub ::c2-product-inputs :<- [::chapter-2] (fn [c _] (:product c)))

(rf/reg-sub
 ::c2-properties
 :<- [::c2-t]
 (fn [t _]
   {:closed?   (c2/closed? t)
    :strays    (c2/strays t)
    :one-one?  (c2/one-one? t)
    :identity? (c2/identity? t)
    :period    (c2/period t)}))

(rf/reg-sub
 ::c2-matrix
 :<- [::c2-t]
 (fn [t _] (c2/matrix t)))

(rf/reg-sub
 ::c2-powered
 :<- [::c2-t]
 :<- [::c2-power]
 (fn [[t n] _] (c2/power t n)))

(rf/reg-sub
 ::c2-start
 :<- [::chapter-2]
 :<- [::c2-t]
 (fn [[{:keys [start]} t] _]
   (if (contains? t start) start (first (c2/operands t)))))

(rf/reg-sub
 ::c2-graph
 :<- [::c2-t]
 (fn [t _]
   (when-let [graph (c2/kinematic-graph t)]
     (assoc (layout/layout graph {:cycle-radius 70 :level-step 80 :margin 40 :gap 18})
            :graph graph))))

(rf/reg-sub
 ::c2-orbit
 :<- [::c2-t]
 :<- [::c2-start]
 (fn [[t start] _]
   (when (c2/closed? t)
     (let [{:keys [transient cycle]} (core/orbit t start)]
       {:states (concat transient cycle [(first cycle)])
        :edges  (let [path (concat transient cycle [(first cycle)])]
                  (set (map vector path (rest path))))}))))

(defn- parse-int [text]
  (let [x (js/parseInt text 10)]
    (when-not (js/isNaN x) x)))

(rf/reg-sub
 ::c2-linear
 :<- [::c2-linear-inputs]
 (fn [{:keys [a b k]} _]
   (let [a (or (parse-int a) 2)
         b (or (parse-int b) -3)]
     {:a a :b b :k k
      :power (c2/linear-power a b k)
      :check (core/trajectory (c2/linear-rule a b) 5 k)})))

(rf/reg-sub
 ::c2-products
 :<- [::c2-product-inputs]
 (fn [{:keys [t u]} _]
   {:t t :u u
    :ut (c2/product u t)
    :tu (c2/product t u)}))

;; ---------------------------------------------------------------------
;; Chapter 3

(rf/reg-sub
 ::selected-exercise-id
 :<- [::chapter-3]
 (fn [chapter-3 _] (:selected chapter-3)))

(rf/reg-sub
 ::exercise
 :<- [::selected-exercise-id]
 (fn [exercise-id _] (c3/exercises-by-id exercise-id)))

(rf/reg-sub
 ::exercise-inputs
 :<- [::chapter-3]
 :<- [::exercise]
 (fn [[chapter-3 {:keys [id initial steps]}] _]
   (or (get-in chapter-3 [:inputs id])
       {:texts (mapv str initial) :steps steps})))

(defn- parse-number [text]
  (let [x (js/parseFloat text)]
    (when-not (js/isNaN x) x)))

(rf/reg-sub
 ::initial-state
 :<- [::exercise]
 :<- [::exercise-inputs]
 (fn [[{:keys [initial]} {:keys [texts]}] _]
   ;; A box that doesn't hold a number yet falls back to the default.
   (mapv (fn [text default] (or (parse-number text) default))
         texts initial)))

(rf/reg-sub
 ::trajectory
 :<- [::exercise]
 :<- [::initial-state]
 :<- [::exercise-inputs]
 (fn [[{:keys [transform]} initial-state {:keys [steps]}] _]
   (core/trajectory transform initial-state steps)))

(rf/reg-sub
 ::exercise-graph
 :<- [::exercise]
 :<- [::initial-state]
 (fn [[{:keys [transform kinematic?]} initial-state] _]
   ;; Only for exercises on a finite set of states, where the orbit ends.
   (when kinematic?
     (let [{:keys [transient cycle]} (core/orbit transform initial-state)
           operands (into transient cycle)
           graph (core/kinematic-graph transform operands)]
       (assoc (layout/layout graph {:cycle-radius 110 :margin 50})
              :graph graph)))))

(rf/reg-sub
 ::swing
 :<- [::chapter-3]
 (fn [chapter-3 _] (:swing chapter-3)))

(rf/reg-sub
 ::swing-record
 :<- [::swing]
 (fn [{:keys [angle velocity?]} _]
   (let [trajectory (c3/swing-trajectory angle 12)
         transitions (c3/observed-transitions (if velocity? identity first) trajectory)]
     {:trajectory  trajectory
      :transitions transitions
      :single?     (c3/single-valued-record? transitions)})))

;; ---------------------------------------------------------------------
;; Chapter 4: R on its own, with its switch

(rf/reg-sub ::switch :<- [::chapter-4] (fn [c _] (:switch c)))

(rf/reg-sub ::switch-alpha :<- [::switch] (fn [s _] (:alpha s)))

(rf/reg-sub
 ::switch-run
 :<- [::switch]
 (fn [{:keys [start inputs alpha]} _]
   (let [states (c4/run-inputs start inputs)
         steps (map vector states (rest states) inputs)]
     {:states     states
      :inputs     inputs
      :state      (peek states)
      ;; Only the arrows of the graph on show: those taken with the
      ;; switch where it is now.
      :path-edges (set (keep (fn [[from to a]] (when (= a alpha) [from to])) steps))})))

(rf/reg-sub
 ::switch-graph
 :<- [::switch-alpha]
 (fn [alpha _]
   (let [graph (c4/r-graph alpha)]
     (assoc (layout/layout graph {:cycle-radius 50 :level-step 70 :margin 34 :gap 30})
            :graph graph))))

;; ---------------------------------------------------------------------
;; Chapter 4: the coupled machine

(rf/reg-sub ::machine-z :<- [::chapter-4] (fn [c _] (:z c)))

(rf/reg-sub
 ::machine-history
 :<- [::chapter-4]
 (fn [chapter-4 _] (:history chapter-4)))

(rf/reg-sub
 ::machine-state
 :<- [::machine-history]
 (fn [history _] (peek history)))

(rf/reg-sub
 ::machine-kinematic-graph
 :<- [::machine-z]
 (fn [z _] (c4/whole-machine-graph z)))

;; Laid out again only when the coupling or the number of columns
;; changes: [::machine-graph 2] for two basins side by side, 1 for a phone.
(rf/reg-sub
 ::machine-graph
 :<- [::machine-kinematic-graph]
 (fn [graph [_ columns]]
   (assoc (layout/layout graph {:columns (or columns 2) :cycle-radius 62 :level-step 78 :margin 40 :gap 24})
          :graph graph)))

(rf/reg-sub
 ::machine-summary
 :<- [::machine-kinematic-graph]
 :<- [::machine-z]
 (fn [[graph z] _]
   {:basins            (core/basins graph)
    :longest-transient (c4/longest-transient graph)
    :ashby?            (= z c4/z-coupling)}))

(rf/reg-sub
 ::machine-path-edges
 :<- [::machine-history]
 (fn [history _]
   (set (map vector history (rest history)))))
