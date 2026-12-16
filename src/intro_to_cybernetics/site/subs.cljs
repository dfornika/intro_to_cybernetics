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
            [intro-to-cybernetics.chapter-03 :as c3]
            [intro-to-cybernetics.chapter-04 :as c4]))

;; ---------------------------------------------------------------------
;; Layer 2: straight out of app-db

(rf/reg-sub ::page (fn [db _] (:page db)))

(rf/reg-sub ::chapter-3 (fn [db _] (:chapter-3 db)))

(rf/reg-sub ::chapter-4 (fn [db _] (:chapter-4 db)))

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

;; ---------------------------------------------------------------------
;; Chapter 4

(rf/reg-sub
 ::machine-history
 :<- [::chapter-4]
 (fn [chapter-4 _] (:history chapter-4)))

(rf/reg-sub
 ::machine-state
 :<- [::machine-history]
 (fn [history _] (peek history)))

;; The drawing of the whole machine never changes, so it is worked out
;; once, the first time anyone asks for it.
(def ^:private machine-graph
  (delay
    (assoc (layout/layout c4/kinematic-graph
                          {:columns 2 :cycle-radius 38 :level-step 58 :margin 34 :gap 20})
           :graph c4/kinematic-graph)))

(rf/reg-sub
 ::machine-graph
 (fn [_ _] @machine-graph))

(rf/reg-sub
 ::machine-path-edges
 :<- [::machine-history]
 (fn [history _]
   (set (map vector history (rest history)))))
